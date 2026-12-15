package com.lifeos.feature.social.engine

import android.content.Context
import com.lifeos.common.Result as LifeOSResult
import com.lifeos.data.dao.ContactDao
import com.lifeos.data.dao.InteractionDao
import com.lifeos.data.dao.RelationshipScoreDao
import com.lifeos.data.dao.SpecialDateDao
import com.lifeos.data.dao.SocialInsightDao
import com.lifeos.data.dao.ContactGroupDao
import com.lifeos.data.repository.ContactsRepository
import com.lifeos.domain.model.Contact
import com.lifeos.domain.model.Interaction
import com.lifeos.domain.model.RelationshipScore
import com.lifeos.domain.model.SpecialDate
import com.lifeos.domain.model.SocialInsight
import com.lifeos.domain.model.ContactGroup
import com.lifeos.domain.model.RelationshipTier
import com.lifeos.domain.model.ScoreFactors
import com.lifeos.domain.model.ScoreTrend
import com.lifeos.domain.model.SocialInsightType
import com.lifeos.domain.model.InsightPriority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Instant
import java.time.Duration
import java.time.temporal.ChronoUnit
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocialEngine @Inject constructor(
    private val context: Context,
    private val contactDao: ContactDao,
    private val interactionDao: InteractionDao,
    private val scoreDao: RelationshipScoreDao,
    private val specialDateDao: SpecialDateDao,
    private val insightDao: SocialInsightDao,
    private val groupDao: ContactGroupDao,
    private val contactsRepository: ContactsRepository
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // State
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()

    private val _favorites = MutableStateFlow<List<Contact>>(emptyList())
    val favorites = _favorites.asStateFlow()

    private val _insights = MutableStateFlow<List<SocialInsight>>(emptyList())
    val insights = _insights.asStateFlow()

    private val _upcomingDates = MutableStateFlow<List<SpecialDate>>(emptyList())
    val upcomingDates = _upcomingDates.asStateFlow()

    init {
        loadContacts()
        loadFavorites()
        generateInsights()
        loadUpcomingDates()
    }

    private fun loadContacts() {
        scope.launch {
            _contacts.value = contactDao.observeAll().first()
        }
    }

    private fun loadFavorites() {
        scope.launch {
            _favorites.value = contactDao.getFavorites()
        }
    }

    private fun loadUpcomingDates() {
        scope.launch {
            val today = LocalDate.now()
            val nextMonth = today.plusMonths(1)
            _upcomingDates.value = specialDateDao.getInRange(today, nextMonth)
        }
    }

    /**
     * Fetches contacts from the device ContactsProvider and syncs them to the local database.
     * Returns the number of contacts synced, or a failure if permission is not granted.
     */
    suspend fun syncContactsFromDevice(): LifeOSResult<Int> {
        val result = contactsRepository.fetchDeviceContacts()
        return if (result is LifeOSResult.Success) {
            val deviceContacts = result.value
            var synced = 0
            for (deviceContact in deviceContacts) {
                val existing = contactDao.getBySystemId(deviceContact.systemContactId!!)
                if (existing == null) {
                    contactDao.insert(deviceContact)
                } else {
                    // Update with fresh data from device, preserving local fields like favorite, notes, etc.
                    contactDao.update(existing.copy(
                        displayName = deviceContact.displayName,
                        firstName = deviceContact.firstName,
                        lastName = deviceContact.lastName,
                        emails = deviceContact.emails,
                        phones = deviceContact.phones,
                        birthday = deviceContact.birthday,
                        photoUri = deviceContact.photoUri,
                        updatedAt = Instant.now()
                    ))
                }
                synced++
            }
            loadContacts()
            loadFavorites()
            LifeOSResult.success(synced)
        } else {
            result as LifeOSResult<Int>
        }
    }

    suspend fun createContact(contact: Contact): Contact {
        contactDao.insert(contact)
        loadContacts()
        return contact
    }

    suspend fun updateContact(contact: Contact): Contact {
        contactDao.update(contact.copy(updatedAt = Instant.now()))
        loadContacts()
        if (contact.favorite) loadFavorites()
        return contact
    }

    suspend fun deleteContact(contactId: String) {
        val contact = contactDao.getById(contactId)
        contact?.let { contactDao.delete(it) }
        loadContacts()
        loadFavorites()
    }

    suspend fun logInteraction(interaction: Interaction): Interaction {
        interactionDao.insert(interaction)

        val contact = contactDao.getById(interaction.contactId)
        contact?.let { c ->
            contactDao.updateStrength(c.id, c.strengthScore, interaction.date)
        }

        recalculateScore(interaction.contactId)
        generateInsights()
        return interaction
    }

    suspend fun recalculateScore(contactId: String) {
        val contact = contactDao.getById(contactId)
        val interactions = interactionDao.getRecentForContact(contactId, 100)

        val score = calculateRelationshipScore(contact, contactId, interactions)
        scoreDao.insert(score)

        checkInsights(contactId, score)
    }

    private suspend fun calculateRelationshipScore(
        contact: Contact?,
        contactId: String,
        interactions: List<Interaction>
    ): RelationshipScore {
        if (interactions.isEmpty()) {
            return RelationshipScore(
                contactId = contactId,
                score = 0,
                tier = RelationshipTier.LOST_TOUCH,
                factors = ScoreFactors()
            )
        }

        val now = Instant.now()
        val thirtyDaysAgo = now.minusSeconds(30 * 24 * 60 * 60)
        val ninetyDaysAgo = now.minusSeconds(90 * 24 * 60 * 60)

        val recentInteractions = interactions.filter { it.date >= thirtyDaysAgo }
        val quarterInteractions = interactions.filter { it.date >= ninetyDaysAgo }

        // Frequency score (0-1)
        val frequencyScore = (recentInteractions.size / 10f).coerceIn(0f, 1f)

        // Recency score (0-1)
        val lastInteraction = interactions.maxByOrNull { it.date.toEpochMilli() }
        val recencyScore = lastInteraction?.let {
            val daysSince = Duration.between(it.date, now).toDays()
            (1f - daysSince / 90f).coerceIn(0f, 1f)
        } ?: 0f

        // Duration score (0-1)
        val avgDuration = interactions.map { it.durationMinutes }.average()
        val durationScore = (avgDuration / 60.0).coerceIn(0.0, 1.0).toFloat()

        // Quality score (0-1)
        val avgQuality = interactions.map { it.quality.toFloat() / 5f }.average()
        val qualityScore = avgQuality.coerceIn(0.0, 1.0).toFloat()

        // Variety score (0-1)
        val uniqueTypes = interactions.map { it.type }.distinct().size
        val varietyScore = (uniqueTypes / 6f).coerceIn(0f, 1f)

        // Initiation balance (-1 to 1)
        val outgoing = interactions.count { it.initiatedByMe }
        val incoming = interactions.size - outgoing
        val initiationBalance = if (interactions.isNotEmpty()) {
            (outgoing - incoming) / interactions.size.toFloat()
        } else 0f

        // Emotional depth (0-1)
        val positiveInteractions = interactions.count { it.mood.value >= 4 }
        val emotionalDepth = (positiveInteractions / interactions.size.toFloat()).coerceIn(0f, 1f)

        val factors = ScoreFactors(
            frequencyScore = frequencyScore,
            recencyScore = recencyScore,
            durationScore = durationScore,
            qualityScore = qualityScore,
            varietyScore = varietyScore,
            initiationBalance = initiationBalance,
            emotionalDepth = emotionalDepth
        )

        // Weighted score
        val rawScore = (frequencyScore * 0.25 + recencyScore * 0.25 + durationScore * 0.1 +
            qualityScore * 0.2 + varietyScore * 0.1 + (initiationBalance + 1) / 2 * 0.05 + emotionalDepth * 0.05) * 100

        val score = rawScore.toInt().coerceIn(0, 100)

        val tier = when {
            score >= 90 -> RelationshipTier.INNER_CIRCLE
            score >= 70 -> RelationshipTier.CLOSE_FRIENDS
            score >= 50 -> RelationshipTier.FRIENDS
            score >= 30 -> RelationshipTier.ACQUAINTANCES
            score >= 10 -> RelationshipTier.DISTANT
            else -> RelationshipTier.LOST_TOUCH
        }

        // Trend
        val previousScore = scoreDao.getByContactId(contactId)?.score ?: score
        val trend = when {
            score > previousScore + 5 -> ScoreTrend.IMPROVING
            score < previousScore - 5 -> ScoreTrend.DECLINING
            score < 20 && previousScore < 20 -> ScoreTrend.CRITICAL
            else -> ScoreTrend.STABLE
        }

        return RelationshipScore(
            contactId = contactId,
            score = score,
            tier = tier,
            factors = factors,
            trend = trend
        )
    }

    private suspend fun checkInsights(contactId: String, score: RelationshipScore) {
        val contact = contactDao.getById(contactId)
        val insights = mutableListOf<SocialInsight>()

        // Haven't spoken in a while
        val lastInteraction = interactionDao.getRecentForContact(contactId, 1).firstOrNull()
        if (lastInteraction != null) {
            val daysSince = ChronoUnit.DAYS.between(lastInteraction.date, Instant.now())
            if (daysSince > 30 && score.tier.ordinal <= RelationshipTier.FRIENDS.ordinal) {
                insights.add(SocialInsight(
                    contactId = contactId,
                    type = SocialInsightType.HAVENT_SPOKEN_IN_WHILE,
                    title = "Haven't connected in $daysSince days",
                    description = "Consider reaching out to ${contact?.displayName}",
                    suggestedAction = "Send a message or schedule a call",
                    priority = if (daysSince > 90) InsightPriority.HIGH else InsightPriority.MEDIUM
                ))
            }
        }

        // Birthday coming up
        contact?.birthday?.let { birthday ->
            val today = LocalDate.now()
            val thisYear = birthday.withYear(today.year)
            val daysUntil = ChronoUnit.DAYS.between(today, thisYear)
            if (daysUntil in 0..7) {
                insights.add(SocialInsight(
                    contactId = contactId,
                    type = SocialInsightType.BIRTHDAY_COMING_UP,
                    title = "${contact.displayName}'s birthday in $daysUntil day(s)",
                    description = "Don't forget to wish them a happy birthday!",
                    suggestedAction = "Send a birthday message",
                    priority = InsightPriority.HIGH
                ))
            }
        }

        // Anniversary coming up
        contact?.anniversary?.let { anniversary ->
            val today = LocalDate.now()
            val thisYear = anniversary.withYear(today.year)
            val daysUntil = ChronoUnit.DAYS.between(today, thisYear)
            if (daysUntil in 0..7) {
                insights.add(SocialInsight(
                    contactId = contactId,
                    type = SocialInsightType.ANNIVERSARY_COMING_UP,
                    title = "${contact.displayName}'s anniversary in $daysUntil day(s)",
                    description = "Celebrate your ${calculateAnniversaryYears(anniversary, today)} year anniversary!",
                    suggestedAction = "Send a message or plan something",
                    priority = InsightPriority.HIGH
                ))
            }
        }

        // Interaction quality declining
        val recent = interactionDao.getForContactInRange(
            contactId,
            Instant.now().minusSeconds(90 * 24 * 60 * 60),
            Instant.now()
        )
        if (recent.size >= 5) {
            val avgQuality = recent.map { it.quality }.average()
            val olderQuality = interactionDao.getForContactInRange(
                contactId,
                Instant.now().minusSeconds(180 * 24 * 60 * 60),
                Instant.now().minusSeconds(90 * 24 * 60 * 60)
            ).map { it.quality }.average()
            if (avgQuality < olderQuality - 1) {
                insights.add(SocialInsight(
                    contactId = contactId,
                    type = SocialInsightType.INTERACTION_QUALITY_DECLINING,
                    title = "Interaction quality declining",
                    description = "Recent interactions with ${contact?.displayName} have been less positive",
                    suggestedAction = "Check in and see if everything is okay",
                    priority = InsightPriority.MEDIUM
                ))
            }
        }

        // Initiation imbalance
        val outgoing = recent.count { it.initiatedByMe }
        val incoming = recent.size - outgoing
        if (recent.size >= 5 && (outgoing.toFloat() / recent.size > 0.8)) {
            insights.add(SocialInsight(
                contactId = contactId,
                type = SocialInsightType.INITIATION_IMBALANCE,
                title = "You're always initiating",
                description = "You've initiated $outgoing of the last ${recent.size} interactions",
                suggestedAction = "Wait for them to reach out, or discuss",
                priority = InsightPriority.LOW
            ))
        }

        // Save insights
        for (insight in insights) {
            insightDao.insert(insight)
        }
    }

    fun generateInsights() {
        scope.launch {
            val allContacts = contactDao.getFavorites() // Start with favorites

            for (contact in allContacts) {
                val score = scoreDao.getByContactId(contact.id)
                score?.let { checkInsights(contact.id, it) }
            }

            _insights.value = insightDao.getByPriority(
                listOf(InsightPriority.URGENT, InsightPriority.HIGH, InsightPriority.MEDIUM),
                20
            )
        }
    }

    private fun calculateAnniversaryYears(anniversary: LocalDate, today: LocalDate): Int {
        return today.year - anniversary.year
    }

    // Special dates
    suspend fun addSpecialDate(date: SpecialDate): SpecialDate {
        specialDateDao.insert(date)
        loadUpcomingDates()
        return date
    }

    suspend fun getUpcomingSpecialDates(days: Int = 30): List<SpecialDate> {
        val today = LocalDate.now()
        return specialDateDao.getInRange(today, today.plusDays(days.toLong()))
    }

    // Groups
    suspend fun createGroup(group: ContactGroup): ContactGroup {
        groupDao.insert(group)
        return group
    }

    // Insights
    suspend fun deleteInsight(insight: SocialInsight) {
        insightDao.delete(insight)
    }

    suspend fun getRecentInteractions(contactId: String, limit: Int): List<Interaction> {
        return interactionDao.getRecentForContact(contactId, limit)
    }
}
