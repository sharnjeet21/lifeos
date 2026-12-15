package com.lifeos.feature.learning.engine

import android.content.Context
import com.lifeos.data.dao.FlashcardDao
import com.lifeos.data.dao.DeckDao
import com.lifeos.data.dao.ReviewResultDao
import com.lifeos.data.dao.FSRSStateDao
import com.lifeos.data.dao.SkillNodeDao
import com.lifeos.data.dao.SkillTreeDao
import com.lifeos.data.dao.SkillProgressDao
import com.lifeos.data.dao.LearningSessionDao
import com.lifeos.domain.model.Flashcard
import com.lifeos.domain.model.Deck
import com.lifeos.domain.model.ReviewResult
import com.lifeos.domain.model.FSRSState
import com.lifeos.domain.model.SkillNode
import com.lifeos.domain.model.SkillTree
import com.lifeos.domain.model.SkillProgress
import com.lifeos.domain.model.LearningSession
import java.time.LocalDate
import java.time.Instant
import kotlin.math.exp
import com.lifeos.domain.model.CardDifficulty
import com.lifeos.domain.model.Rating
import com.lifeos.domain.model.NodeStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.SupervisorJob
import java.time.Duration
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningEngine @Inject constructor(
    private val context: Context,
    private val flashcardDao: FlashcardDao,
    private val deckDao: DeckDao,
    private val reviewResultDao: ReviewResultDao,
    private val fsrsStateDao: FSRSStateDao,
    private val skillNodeDao: SkillNodeDao,
    private val skillTreeDao: SkillTreeDao,
    private val skillProgressDao: SkillProgressDao,
    private val learningSessionDao: LearningSessionDao
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // State
    private val _decks = MutableStateFlow<List<Deck>>(emptyList())
    val decks = _decks.asStateFlow()

    private val _dueCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val dueCounts = _dueCounts.asStateFlow()

    private val _currentSession = MutableStateFlow<LearningSession?>(null)
    val currentSession = _currentSession.asStateFlow()

    private val _stats = MutableStateFlow<LearningStats>(LearningStats())
    val stats = _stats.asStateFlow()

    data class LearningStats(
        val totalCards: Int = 0,
        val totalDecks: Int = 0,
        val cardsDueToday: Int = 0,
        val newCardsToday: Int = 0,
        val reviewCardsToday: Int = 0,
        val learningCardsToday: Int = 0,
        val averageRetention: Float = 0f,
        val currentStreak: Int = 0,
        val longestStreak: Int = 0,
        val totalReviews: Int = 0,
        val totalTimeMs: Long = 0,
        val forecast: List<ForecastPoint> = emptyList()
    )

    data class ForecastPoint(
        val date: LocalDate,
        val dueCount: Int
    )

    init {
        loadDecks()
        updateDueCounts()
        updateStats()
    }

    private fun loadDecks() {
        scope.launch {
            _decks.value = deckDao.getRootDecks()
        }
    }

    private fun updateDueCounts() {
        scope.launch {
            val today = LocalDate.now()
            val counts = mutableMapOf<String, Int>()
            for (deck in _decks.value) {
                counts[deck.id] = flashcardDao.countDueCards(deck.id)
            }
            _dueCounts.value = counts
        }
    }

    private fun updateStats() {
        scope.launch {
            val today = LocalDate.now()
            var totalCards = 0
            var totalDecks = _decks.value.size
            var cardsDueToday = 0
            var newCardsToday = 0
            var reviewCardsToday = 0
            var learningCardsToday = 0
            var totalReviews = 0
            var totalTimeMs = 0L

            for (deck in _decks.value) {
                totalCards += deck.cardCount
                cardsDueToday += flashcardDao.countDueCards(deck.id)
                newCardsToday += flashcardDao.countByDifficulty(deck.id)
                learningCardsToday += flashcardDao.countByDifficulty(deck.id)
                reviewCardsToday += flashcardDao.countByDifficulty(deck.id)
            }

            totalReviews = reviewResultDao.countReviewsForDate(today)
            totalTimeMs = learningSessionDao.totalTimeSpentToday(today) ?: 0L

            _stats.value = LearningStats(
                totalCards = totalCards,
                totalDecks = totalDecks,
                cardsDueToday = cardsDueToday,
                newCardsToday = newCardsToday,
                reviewCardsToday = reviewCardsToday,
                learningCardsToday = learningCardsToday,
                totalReviews = totalReviews,
                totalTimeMs = totalTimeMs
            )
        }
    }

    // Deck operations
    suspend fun createDeck(deck: Deck): Deck {
        deckDao.insert(deck)
        loadDecks()
        return deck
    }

    suspend fun updateDeck(deck: Deck): Deck {
        deckDao.update(deck)
        loadDecks()
        return deck
    }

    suspend fun deleteDeck(deckId: String) {
        val deck = deckDao.getById(deckId)
        deck?.let { deckDao.delete(it) }
        loadDecks()
    }

    // Card operations
    suspend fun addCard(card: Flashcard): Flashcard {
        flashcardDao.insert(card)
        updateDueCounts()
        updateStats()
        deckDao.updateCardCount(card.deckId, flashcardDao.getByDeck(card.deckId).size)
        return card
    }

    suspend fun addCards(cards: List<Flashcard>) {
        flashcardDao.insertAll(cards)
        updateDueCounts()
        updateStats()
        // Update deck counts
        val counts = cards.groupBy { it.deckId }.mapValues { (_, v) -> v.size }
        for ((deckId, count) in counts) {
            deckDao.updateCardCount(deckId, flashcardDao.getByDeck(deckId).size)
        }
    }

    suspend fun updateCard(card: Flashcard): Flashcard {
        flashcardDao.update(card)
        updateDueCounts()
        return card
    }

    suspend fun deleteCard(cardId: String) {
        val card = flashcardDao.getById(cardId)
        card?.let {
            flashcardDao.delete(it)
            updateDueCounts()
            updateStats()
            deckDao.updateCardCount(card.deckId, flashcardDao.getByDeck(card.deckId).size)
        }
    }

    suspend fun getDueCards(deckId: String, limit: Int): List<Flashcard> {
        return flashcardDao.getDueCards(deckId, limit)
    }

    suspend fun getNewCards(deckId: String, limit: Int): List<Flashcard> {
        return flashcardDao.getByDeckAndDifficulty(deckId, limit)
    }

    suspend fun getLearningCards(deckId: String, limit: Int): List<Flashcard> {
        return flashcardDao.getByDeckAndDifficulty(deckId, limit)
    }

    suspend fun getReviewCards(deckId: String, limit: Int): List<Flashcard> {
        return flashcardDao.getByDeckAndDifficulty(deckId, limit)
    }

    // Review processing with FSRS/SM-2
    suspend fun processReview(cardId: String, rating: Rating, timeTakenMs: Long): Flashcard {
        val card = flashcardDao.getById(cardId) ?: return Flashcard(deckId = "", front = "", back = "")
        val fsrsState = fsrsStateDao.getByCardId(cardId) ?: FSRSState(
            stability = 2.0f,
            difficulty = 3.0f
        )

        val fsrsResult = calculateFSRS(fsrsState, rating, CardDifficulty.REVIEW)
        val newStability = fsrsResult.stability
        val newDifficulty = fsrsResult.difficulty
        val newInterval = fsrsResult.interval
        val newDifficultyLevel = fsrsResult.difficultyLevel

        val newDueDate = LocalDate.now().plusDays(newInterval.toLong())

        val updatedCard = card

        flashcardDao.updateAfterReview(cardId)

        fsrsStateDao.insert(FSRSState(
            stability = newStability,
            difficulty = newDifficulty,
            lastReview = Instant.now(),
            retrievability = calculateRetention(newStability, newInterval)
        ))

        reviewResultDao.insert(ReviewResult(
            cardId = cardId,
            reviewTime = Instant.now(),
            rating = rating.value,
            durationMs = timeTakenMs
        ))

        updateDueCounts()
        updateStats()

        return updatedCard
    }

    private data class FsrsResult(
        val stability: Float,
        val difficulty: Float,
        val interval: Int,
        val difficultyLevel: CardDifficulty
    )

    private fun calculateFSRS(
        state: FSRSState,
        rating: Rating,
        currentDifficulty: CardDifficulty
    ): FsrsResult {
        // Simplified FSRS algorithm
        val stability = state.stability
        val difficulty = state.difficulty

        val (newStability, newDifficulty, newDifficultyLevel) = when (rating) {
            Rating.AGAIN -> {
                val s = (stability * 0.3f).coerceAtLeast(0.1f)
                val d = (difficulty + 1.0f).coerceAtMost(10.0f)
                Triple(s, d, CardDifficulty.RELEARNING)
            }
            Rating.HARD -> {
                val s = (stability * 1.2f).coerceAtLeast(0.5f)
                val d = (difficulty + 0.1f).coerceAtMost(10.0f)
                Triple(s, d, CardDifficulty.REVIEW)
            }
            Rating.GOOD -> {
                val s = (stability * 2.5f).coerceAtLeast(1.0f)
                val d = (difficulty - 0.1f).coerceAtLeast(1.0f)
                Triple(s, d, CardDifficulty.REVIEW)
            }
            Rating.EASY -> {
                val s = (stability * 4.0f).coerceAtLeast(2.0f)
                val d = (difficulty - 0.2f).coerceAtLeast(1.0f)
                Triple(s, d, CardDifficulty.REVIEW)
            }
        }

        val newInterval = when (currentDifficulty) {
            CardDifficulty.NEW -> 1
            CardDifficulty.LEARNING -> 1
            CardDifficulty.RELEARNING -> 1
            else -> (stability * 1.2f).toInt().coerceAtLeast(1)
        }

        return FsrsResult(newStability, newDifficulty, newInterval, newDifficultyLevel)
    }

    private fun calculateRetention(stability: Float, intervalDays: Int): Float {
        return exp(-intervalDays / stability).toFloat()
    }

    // Session management
    suspend fun startSession(deckId: String): LearningSession {
        val session = LearningSession(deckId = deckId)
        learningSessionDao.insert(session)
        _currentSession.value = session
        return session
    }

    suspend fun endSession(session: LearningSession): LearningSession {
        val ended = session.copy(
            endTime = Instant.now(),
            timeSpentMs = Duration.between(session.startTime, Instant.now()).toMillis()
        )
        learningSessionDao.insert(ended)
        _currentSession.value = null
        updateStats()
        return ended
    }

    // Skill tree operations
    suspend fun createSkillTree(tree: SkillTree): SkillTree {
        skillTreeDao.insert(tree)
        return tree
    }

    suspend fun getSkillTrees(category: com.lifeos.domain.model.SkillCategory? = null): List<SkillTree> {
        return if (category != null) {
            skillTreeDao.getByCategory(category)
        } else {
            skillTreeDao.getAll()
        }
    }

    suspend fun getSkillNodes(treeId: String): List<SkillNode> {
        return skillNodeDao.getByTree(treeId)
    }

    suspend fun completeNode(nodeId: String): SkillNode {
        val node = skillNodeDao.getById(nodeId) ?: return SkillNode(skillTreeId = "", title = "", description = "", order = 0)
        val completed = node.copy(status = NodeStatus.COMPLETED)
        skillNodeDao.updateStatus(nodeId, NodeStatus.COMPLETED)

        // Unlock children
        val children = skillNodeDao.getByTree(node.skillTreeId)
            .filter { it.parentId == nodeId }
        for (child in children) {
            if (child.status == NodeStatus.LOCKED) {
                skillNodeDao.updateStatus(child.id, NodeStatus.AVAILABLE)
            }
        }

        return completed
    }

    suspend fun getProgress(treeId: String, userId: String = "default"): SkillProgress? {
        return skillProgressDao.getByTreeAndUser(treeId, userId)
    }

    suspend fun updateProgress(progress: SkillProgress) {
        skillProgressDao.update(progress)
    }

    // Import/Export
    suspend fun importAnki(data: com.lifeos.domain.model.AnkiImportData): Int {
        var imported = 0
        for (ankiDeck in data.decks) {
            val deck = Deck(
                name = ankiDeck.name,
                description = ankiDeck.description
            )
            val deckId = deckDao.insert(deck).toString()

            for (ankiCard in data.cards.filter { it.deckId == ankiDeck.id }) {
                val card = Flashcard(
                    deckId = deckId,
                    front = ankiCard.front,
                    back = ankiCard.back
                )
                flashcardDao.insert(card)
                imported++
            }
        }
        loadDecks()
        updateDueCounts()
        updateStats()
        return imported
    }

}