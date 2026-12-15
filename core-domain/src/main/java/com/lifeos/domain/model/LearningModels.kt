package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Flashcard
 */
@Entity(tableName = "Flashcard")
data class Flashcard(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val deckId: String,
    val front: String,
    val back: String,
    val frontHtml: String? = null,
    val backHtml: String? = null
)

enum class CardDifficulty(
    val displayName: String,
    val icon: String
) {
    NEW("New", "🆕"),
    LEARNING("Learning", "📚"),
    REVIEW("Review", "🔄"),
    RELEARNING("Relearning", "🔁"),
    SUSPENDED("Suspended", "⏸️"),
    BURIED("Buried", "🪦");
}

/**
 * Deck of flashcards
 */
@Entity(tableName = "Deck")
data class Deck(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val parentId: String? = null,           // For subdecks
    val cardCount: Int = 0,
    val newCount: Int = 0,
    val learningCount: Int = 0,
    val reviewCount: Int = 0,
    val color: Int = 0xFF4285F4.toInt(),
    val icon: String = "📚",
    val options: DeckOptions = DeckOptions(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class DeckOptions(
    val newCardsPerDay: Int = 20,
    val maxReviewsPerDay: Int = 100,
    val learningSteps: List<Int> = listOf(1, 10),       // Minutes
    val relearningSteps: List<Int> = listOf(10),
    val graduatingInterval: Int = 1,                     // Days
    val easyInterval: Int = 4,                           // Days
    val startingEaseFactor: Float = 2.5f,
    val easyBonus: Float = 1.3f,
    val intervalModifier: Float = 1.0f,
    val maxInterval: Int = 36500,                        // Days
    val lapseNewInterval: Float = 0.0f,
    val lapseMinInterval: Int = 1,
    val leechThreshold: Int = 8,
    val leechAction: LeechAction = LeechAction.TAG
)

enum class LeechAction {
    TAG,
    SUSPEND
}

enum class Rating(
    val value: Int,
    val label: String,
    val icon: String
) {
    AGAIN(1, "Again", "❌"),
    HARD(2, "Hard", "😰"),
    GOOD(3, "Good", "👍"),
    EASY(4, "Easy", "😎");
}

/**
 * FSRS (Free Spaced Repetition Scheduler) state
 */
@Entity(tableName = "FSRSState")
data class FSRSState(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val stability: Float,                 // How well memory is retained
    val difficulty: Float,                // How hard the card is
    val lastReview: Instant? = null,
    val retrievability: Float = 1.0f      // Probability of recall
)

/**
 * Skill tree node
 */
@Entity(tableName = "SkillNode")
data class SkillNode(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val skillTreeId: String,
    val parentId: String? = null,
    val title: String,
    val description: String = "",
    val category: SkillCategory = SkillCategory.OTHER,
    val status: NodeStatus = NodeStatus.LOCKED,
    val order: Int = 0,
    val xpReward: Int = 0,
    val prerequisites: List<String> = emptyList(),
    val resources: List<String> = emptyList(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

enum class NodeStatus(
    val displayName: String,
    val icon: String
) {
    LOCKED("Locked", "🔒"),
    AVAILABLE("Available", "🔓"),
    IN_PROGRESS("In Progress", "🔄"),
    COMPLETED("Completed", "✅"),
    MASTERED("Mastered", "🏆");
}

enum class SkillCategory(
    val displayName: String,
    val icon: String
) {
    LANGUAGES("Languages", "🌍"),
    PROGRAMMING("Programming", "💻"),
    SCIENCE("Science", "🔬"),
    MATH("Mathematics", "🧮"),
    HISTORY("History", "📜"),
    ART("Art & Design", "🎨"),
    MUSIC("Music", "🎵"),
    BUSINESS("Business", "💼"),
    HEALTH("Health & Fitness", "💪"),
    PERSONAL("Personal Development", "🌱"),
    OTHER("Other", "📦");
}

/**
 * User progress in skill tree
 */
@Entity(tableName = "SkillProgress")
data class SkillProgress(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val skillTreeId: String,
    val userId: String = "default",
    val totalXp: Int = 0,
    val completedNodes: List<String> = emptyList(),
    val currentNodeId: String? = null,
    val level: Int = 1,
    val streakDays: Int = 0,
    val lastActivityDate: LocalDate? = null,
    val updatedAt: Instant = Instant.now()
)

/**
 * Learning session
 */
@Entity(tableName = "LearningSession")
data class LearningSession(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val deckId: String,
    val startTime: Instant = Instant.now(),
    val endTime: Instant? = null,
    val cardsReviewed: Int = 0,
    val newCardsLearned: Int = 0,
    val timeSpentMs: Long = 0,
    val averageEase: Float = 0f
)

/**
 * Learning statistics
 */
data class LearningStats(
    val totalCards: Int = 0,
    val totalDecks: Int = 0,
    val cardsDueToday: Int = 0,
    val newCardsToday: Int = 0,
    var reviewCardsToday: Int = 0,
    var learningCardsToday: Int = 0,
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

/**
 * Import format for Anki
 */
data class AnkiImportData(
    val decks: List<AnkiDeck> = emptyList(),
    val cards: List<AnkiCard> = emptyList(),
    val media: Map<String, ByteArray> = emptyMap()
)

data class AnkiDeck(

    @PrimaryKey

    val id: Long,
    val name: String,
    val description: String = ""
)

data class AnkiCard(

    @PrimaryKey

    val id: Long,
    val deckId: Long,
    val front: String,
    val back: String,
    val tags: String = "",
    val due: Long = 0,
    val interval: Int = 0,
    val ease: Float = 2.5f,
    val reps: Int = 0,
    val lapses: Int = 0
)