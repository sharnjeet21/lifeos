package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.DeckDao
import com.lifeos.data.dao.FlashcardDao
import com.lifeos.data.dao.LearningSessionDao
import com.lifeos.data.dao.SkillProgressDao
import com.lifeos.data.dao.SkillTreeDao
import com.lifeos.domain.model.Flashcard
import com.lifeos.domain.model.LearningSession
import com.lifeos.domain.model.SkillProgress
import com.lifeos.domain.model.SkillTree
import com.lifeos.domain.repository.LearningRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : LearningRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val deckDao: DeckDao = database.deckDao()
    private val flashcardDao: FlashcardDao = database.flashcardDao()
    private val skillTreeDao: SkillTreeDao = database.skillTreeDao()
    private val skillProgressDao: SkillProgressDao = database.skillProgressDao()
    private val learningSessionDao: LearningSessionDao = database.learningSessionDao()

    override suspend fun getActiveSkillTrees(): Result<List<SkillTree>> = withIO {
        val trees = skillTreeDao.getAll()
        val activeTrees = trees.filter { tree ->
            val progress = skillProgressDao.getByTreeAndUser(tree.id, "currentUser")
            progress?.let { it.totalXp > 0 } ?: false
        }
        Result.success(activeTrees)
    }

    override suspend fun getSkillProgress(skillTreeId: String): Result<List<SkillProgress>> = withIO {
        val progress = skillProgressDao.getAllForUser("currentUser")
        val treeProgress = progress.filter { it.skillTreeId == skillTreeId }
        Result.success(treeProgress)
    }

    override suspend fun getDueCards(deckId: String, limit: Int): Result<List<Flashcard>> = withIO {
        val cards = flashcardDao.getDueCards(deckId, limit)
        Result.success(cards)
    }

    override suspend fun getRecentLearningSessions(limit: Int): Result<List<LearningSession>> = withIO {
        // Get recent sessions from all decks
        val decks = deckDao.getRootDecks()
        val allSessions = mutableListOf<LearningSession>()
        for (deck in decks) {
            allSessions.addAll(learningSessionDao.getRecentSessions(deck.id, limit))
        }
        val sorted = allSessions.sortedByDescending { it.startTime }.take(limit)
        Result.success(sorted)
    }

    override suspend fun getReviewStats(deckId: String): Result<Pair<Int, Int>> = withIO {
        val dueCount = flashcardDao.countDueCards(deckId)
        val today = LocalDate.now()
        val reviewedCount = learningSessionDao.totalCardsReviewedToday(today) ?: 0
        Result.success(Pair(dueCount, reviewedCount))
    }
}