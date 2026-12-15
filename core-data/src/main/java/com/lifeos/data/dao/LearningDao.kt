package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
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
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: Flashcard): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<Flashcard>)

    @Query("SELECT * FROM Flashcard WHERE id = :id")
    suspend fun getById(id: String): Flashcard?

    @Query("SELECT * FROM Flashcard WHERE deckId = :deckId ORDER BY id")
    suspend fun getByDeck(deckId: String): List<Flashcard>

    @Query("SELECT * FROM Flashcard WHERE deckId = :deckId ORDER BY id LIMIT :limit")
    suspend fun getByDeckAndDifficulty(deckId: String, limit: Int): List<Flashcard>

    @Query("SELECT * FROM Flashcard WHERE deckId = :deckId ORDER BY id LIMIT :limit")
    suspend fun getDueCards(deckId: String, limit: Int): List<Flashcard>

    @Query("SELECT * FROM Flashcard WHERE deckId = :deckId ORDER BY id")
    fun observeDueCards(deckId: String): Flow<List<Flashcard>>

    @Query("SELECT COUNT(*) FROM Flashcard WHERE deckId = :deckId ")
    suspend fun countDueCards(deckId: String): Int

    @Query("SELECT COUNT(*) FROM Flashcard WHERE deckId = :deckId ")
    suspend fun countByDifficulty(deckId: String): Int

    @Update
    suspend fun update(card: Flashcard): Int

    @Query("UPDATE Flashcard SET front = front WHERE id = :id")
    suspend fun updateAfterReview(id: String): Int

    @Delete
    suspend fun delete(card: Flashcard): Int
}

@Dao
interface DeckDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deck: Deck): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(decks: List<Deck>)

    @Query("SELECT * FROM Deck WHERE id = :id")
    suspend fun getById(id: String): Deck?

    @Query("SELECT * FROM Deck WHERE parentId IS NULL ORDER BY name")
    suspend fun getRootDecks(): List<Deck>

    @Query("SELECT * FROM Deck WHERE parentId = :parentId ORDER BY name")
    suspend fun getSubDecks(parentId: String): List<Deck>

    @Query("SELECT * FROM Deck ORDER BY name")
    fun observeAll(): Flow<List<Deck>>

    @Update
    suspend fun update(deck: Deck): Int

    @Query("UPDATE Deck SET cardCount = :count WHERE id = :id")
    suspend fun updateCardCount(id: String, count: Int): Int

    @Delete
    suspend fun delete(deck: Deck): Int
}

@Dao
interface ReviewResultDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: ReviewResult): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(results: List<ReviewResult>)

    @Query("SELECT * FROM ReviewResult WHERE cardId = :cardId ORDER BY reviewTime DESC LIMIT :limit")
    suspend fun getHistoryForCard(cardId: String, limit: Int): List<ReviewResult>

    @Query("SELECT * FROM ReviewResult WHERE date(reviewTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY reviewTime")
    suspend fun getReviewsForDate(date: LocalDate): List<ReviewResult>

    @Query("SELECT COUNT(*) FROM ReviewResult WHERE date(reviewTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun countReviewsForDate(date: LocalDate): Int

    @Query("SELECT AVG(CASE rating WHEN 1 THEN 1 WHEN 2 THEN 2 WHEN 3 THEN 3 WHEN 4 THEN 4 END) FROM ReviewResult WHERE date(reviewTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun getAverageRatingForDate(date: LocalDate): Double?
}

@Dao
interface FSRSStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(state: FSRSState): Long

    @Query("SELECT * FROM FSRSState WHERE id = :cardId")
    suspend fun getByCardId(cardId: String): FSRSState?

    @Update
    suspend fun update(state: FSRSState): Int
}

@Dao
interface SkillNodeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(node: SkillNode): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(nodes: List<SkillNode>)

    @Query("SELECT * FROM SkillNode WHERE id = :id")
    suspend fun getById(id: String): SkillNode?

    @Query("SELECT * FROM SkillNode WHERE skillTreeId = :treeId ORDER BY `order`")
    suspend fun getByTree(treeId: String): List<SkillNode>

    @Query("SELECT * FROM SkillNode WHERE skillTreeId = :treeId AND status = :status ORDER BY `order`")
    suspend fun getByTreeAndStatus(treeId: String, status: com.lifeos.domain.model.NodeStatus): List<SkillNode>

    @Update
    suspend fun update(node: SkillNode): Int

    @Query("UPDATE SkillNode SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: com.lifeos.domain.model.NodeStatus): Int

    @Delete
    suspend fun delete(node: SkillNode): Int
}

@Dao
interface SkillTreeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tree: SkillTree): Long

    @Query("SELECT * FROM SkillTree WHERE id = :id")
    suspend fun getById(id: String): SkillTree?

    @Query("SELECT * FROM SkillTree WHERE category = :category ORDER BY title")
    suspend fun getByCategory(category: com.lifeos.domain.model.SkillCategory): List<SkillTree>

    @Query("SELECT * FROM SkillTree ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SkillTree>>

    @Query("SELECT * FROM SkillTree ORDER BY createdAt DESC")
    suspend fun getAll(): List<SkillTree>

    @Update
    suspend fun update(tree: SkillTree): Int

    @Delete
    suspend fun delete(tree: SkillTree): Int
}

@Dao
interface SkillProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: SkillProgress): Long

    @Query("SELECT * FROM SkillProgress WHERE skillTreeId = :treeId AND userId = :userId")
    suspend fun getByTreeAndUser(treeId: String, userId: String): SkillProgress?

    @Query("SELECT * FROM SkillProgress WHERE userId = :userId ORDER BY totalXp DESC")
    suspend fun getAllForUser(userId: String): List<SkillProgress>

    @Update
    suspend fun update(progress: SkillProgress): Int
}

@Dao
interface LearningSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: LearningSession): Long

    @Query("SELECT * FROM LearningSession WHERE deckId = :deckId ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecentSessions(deckId: String, limit: Int): List<LearningSession>

    @Query("SELECT SUM(cardsReviewed) FROM LearningSession WHERE date(startTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun totalCardsReviewedToday(date: LocalDate): Int?

    @Query("SELECT SUM(timeSpentMs) FROM LearningSession WHERE date(startTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun totalTimeSpentToday(date: LocalDate): Long?
}