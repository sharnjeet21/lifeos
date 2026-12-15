package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.ContactDao
import com.lifeos.data.dao.InteractionDao
import com.lifeos.data.dao.RelationshipScoreDao
import com.lifeos.data.dao.SpecialDateDao
import com.lifeos.domain.model.Contact
import com.lifeos.domain.model.Interaction
import com.lifeos.domain.model.RelationshipScore
import com.lifeos.domain.model.SpecialDate
import com.lifeos.domain.repository.SocialRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocialRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : SocialRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val contactDao: ContactDao = database.contactDao()
    private val interactionDao: InteractionDao = database.interactionDao()
    private val scoreDao: RelationshipScoreDao = database.relationshipScoreDao()
    private val specialDateDao: SpecialDateDao = database.specialDateDao()

    override suspend fun getFavoriteContacts(): Result<List<Contact>> = withIO {
        Result.success(contactDao.getFavorites())
    }

    override suspend fun getRecentInteractions(limit: Int): Result<List<Interaction>> = withIO {
        val now = Instant.now()
        val monthAgo = now.minusSeconds(30 * 24 * 3600L)
        Result.success(interactionDao.getInRange(monthAgo, now).take(limit).toList())
    }

    override suspend fun getInteractionsInRange(start: Instant, end: Instant): Result<List<Interaction>> = withIO {
        Result.success(interactionDao.getInRange(start, end))
    }

    override suspend fun getUpcomingSpecialDates(days: Int): Result<List<SpecialDate>> = withIO {
        val today = LocalDate.now()
        val endDate = today.plusDays(days.toLong())
        val dates = specialDateDao.getInRange(today, endDate)
        Result.success(dates.sortedBy { it.date })
    }

    override suspend fun getRelationshipScores(): Result<List<RelationshipScore>> = withIO {
        val now = Instant.now()
        val weekAgo = now.minusSeconds(7 * 24 * 3600L)
        val interactions = interactionDao.getInRange(weekAgo, now)
        val contactIds = interactions.map { it.contactId }.distinct().take(10)
        val scores = contactIds.mapNotNull { scoreDao.getByContactId(it) }
        Result.success(scores.sortedByDescending { it.score })
    }
}