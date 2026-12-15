package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/**
 * Contact (enriched from device contacts)
 */
enum class AddressType {
    HOME, WORK, OTHER
}

data class ContactAddress(
    val street: String,
    val city: String,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val type: AddressType = AddressType.OTHER,
    val primary: Boolean = false
)

@Entity(tableName = "Contact")
data class Contact(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val systemContactId: String? = null,    // Android ContactsContract ID
    val displayName: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val nickname: String? = null,
    val company: String? = null,
    val jobTitle: String? = null,
    val emails: List<ContactEmail> = emptyList(),
    val phones: List<ContactPhone> = emptyList(),
    val addresses: List<ContactAddress> = emptyList(),
    val birthday: LocalDate? = null,
    val anniversary: LocalDate? = null,
    val notes: String? = null,
    val photoUri: String? = null,
    val relationship: Relationship? = null,
    val tags: List<String> = emptyList(),
    val favorite: Boolean = false,
    val hidden: Boolean = false,
    val strengthScore: Int = 0,             // 0-100 relationship strength
    val lastInteraction: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class ContactEmail(
    val address: String,
    val type: EmailType = EmailType.OTHER,
    val primary: Boolean = false
)

enum class EmailType {
    HOME, WORK, OTHER, MOBILE
}

enum class PhoneType {
    MOBILE, HOME, WORK, OTHER
}

data class ContactPhone(
    val number: String,
    val type: PhoneType = PhoneType.MOBILE,
    val primary: Boolean = false
)
enum class Relationship(
    val displayName: String,
    val icon: String
) {
    SELF("Self", "👤"),
    PARTNER("Partner", "💑"),
    PARENT("Parent", "👨‍👩‍👧"),
    CHILD("Child", "👶"),
    SIBLING("Sibling", "👫"),
    FRIEND("Friend", "👯"),
    CLOSE_FRIEND("Close Friend", "🤝"),
    COLLEAGUE("Colleague", "💼"),
    MANAGER("Manager", "👔"),
    MENTOR("Mentor", "🎓"),
    ACQUAINTANCE("Acquaintance", "🤝"),
    FAMILY("Family", "👨‍👩‍👧‍👦"),
    RELATIVE("Relative", "👴"),
    CUSTOM("Custom", "📌");
}

enum class InteractionType(
    val displayName: String,
    val icon: String
) {
    CALL("Call", "📞"),
    VIDEO_CALL("Video Call", "📹"),
    MESSAGE("Message", "💬"),
    EMAIL("Email", "📧"),
    IN_PERSON("In Person", "🤝"),
    SOCIAL_MEDIA("Social Media", "📱"),
    LETTER("Letter", "📮"),
    GIFT("Gift", "🎁"),
    FAVOR("Favor", "🤲");
}

enum class InteractionMood(
    val value: Int,
    val label: String,
    val icon: String
) {
    VERY_NEGATIVE(1, "Very Negative", "😞"),
    NEGATIVE(2, "Negative", "😕"),
    NEUTRAL(3, "Neutral", "😐"),
    POSITIVE(4, "Positive", "😊"),
    VERY_POSITIVE(5, "Very Positive", "😍");
}

enum class RelationshipTier(
    val minScore: Int,
    val label: String,
    val icon: String
) {
    INNER_CIRCLE(90, "Inner Circle", "💎"),
    CLOSE_FRIENDS(70, "Close Friends", "💚"),
    FRIENDS(50, "Friends", "👯"),
    ACQUAINTANCES(30, "Acquaintances", "🤝"),
    DISTANT(10, "Distant", "👋"),
    LOST_TOUCH(0, "Lost Touch", "🌑");
}

enum class ScoreTrend(
    val label: String,
    val icon: String
) {
    IMPROVING("Improving", "📈"),
    STABLE("Stable", "➡️"),
    DECLINING("Declining", "📉"),
    CRITICAL("Critical", "🚨");
}
enum class SpecialDateType(
    val displayName: String,
    val icon: String
) {
    BIRTHDAY("Birthday", "🎂"),
    ANNIVERSARY("Anniversary", "💍"),
    MET_ANNIVERSARY("Met Anniversary", "🤝"),
    GRADUATION("Graduation", "🎓"),
    PROMOTION("Promotion", "📈"),
    RETIREMENT("Retirement", "🏖️"),
    BABY_SHOWER("Baby Shower", "👶"),
    WEDDING("Wedding", "💍"),
    HOUSEWARMING("Housewarming", "🏠"),
    CUSTOM("Custom", "📌");
}

/**
 * Social insight
 */
@Entity(tableName = "SocialInsight")
data class SocialInsight(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val contactId: String? = null,
    val type: SocialInsightType,
    val title: String,
    val description: String,
    val actionable: Boolean = true,
    val suggestedAction: String? = null,
    val priority: InsightPriority = InsightPriority.MEDIUM,
    val createdAt: Instant = Instant.now()
)

enum class SocialInsightType {
    HAVENT_SPOKEN_IN_WHILE,
    BIRTHDAY_COMING_UP,
    ANNIVERSARY_COMING_UP,
    INTERACTION_QUALITY_DECLINING,
    INITIATION_IMBALANCE,
    NEW_CLOSE_CONNECTION,
    STREAK_MILESTONE,
    RECONNECT_SUGGESTION,
    NETWORK_GROWTH,
    NETWORK_SHRINKING
}

enum class InsightPriority(
    val label: String,
    val icon: String
) {
    LOW("Low", "🔵"),
    MEDIUM("Medium", "🟡"),
    HIGH("High", "🟠"),
    URGENT("Urgent", "🔴");
}

/**
 * Contact group / circle
 */
@Entity(tableName = "ContactGroup")
data class ContactGroup(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val memberIds: List<String> = emptyList(),
    val color: Int = 0xFF4285F4.toInt(),
    val icon: String = "👥",
    val createdAt: Instant = Instant.now()
)

/**
 * Direction of an interaction
 */
enum class InteractionDirection {
    INCOMING,
    OUTGOING,
    MUTUAL
}