package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.util.UUID

/**
 * Trip
 */
@Entity(tableName = "Trip")
data class Trip(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val startDate: LocalDate,
    val endDate: LocalDate,
    val destination: String,
    val destinationLat: Double? = null,
    val destinationLng: Double? = null,
    val status: TripStatus = TripStatus.PLANNING,
    val budget: TripBudget = TripBudget(),
    val coverImagePath: String? = null,
    val tags: List<String> = emptyList(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    @Ignore
    val durationDays: Int = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate).toInt() + 1
}

enum class TripStatus(
    val displayName: String,
    val icon: String
) {
    PLANNING("Planning", "📝"),
    BOOKED("Booked", "✅"),
    IN_PROGRESS("In Progress", "✈️"),
    COMPLETED("Completed", "✅"),
    CANCELLED("Cancelled", "❌");
}

data class TripBudget(
    val totalBudget: Float = 0f,
    val spent: Float = 0f,
    val currency: String = "USD",
    val categories: Map<String, Float> = emptyMap()
) {
    val remaining: Float = totalBudget - spent
    val percentUsed: Float = if (totalBudget > 0) (spent / totalBudget * 100).coerceIn(0f, 100f) else 0f
}

/**
 * Itinerary item
 */
@Entity(tableName = "ItineraryItem")
data class ItineraryItem(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val tripId: String,
    val title: String,
    val description: String = "",
    val startDateTime: ZonedDateTime,
    val endDateTime: ZonedDateTime,
    val location: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val type: ItineraryType,
    val confirmationCode: String? = null,
    val bookingUrl: String? = null,
    val cost: Float = 0f,
    val currency: String = "USD",
    val paid: Boolean = false,
    val reminderMinutes: List<Int> = emptyList(),
    val notes: String? = null,
    val order: Int = 0
)

enum class ItineraryType(
    val displayName: String,
    val icon: String
) {
    FLIGHT("Flight", "✈️"),
    TRAIN("Train", "🚂"),
    BUS("Bus", "🚌"),
    CAR_RENTAL("Car Rental", "🚗"),
    ACCOMMODATION("Accommodation", "🏨"),
    ACTIVITY("Activity", "🎯"),
    RESTAURANT("Restaurant", "🍽️"),
    MEETING("Meeting", "🤝"),
    TRANSFER("Transfer", "🚕"),
    FREE_TIME("Free Time", "🆓"),
    CUSTOM("Custom", "📌");
}

/**
 * Packing list
 */
@Entity(tableName = "PackingList")
data class PackingList(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val tripId: String,
    val name: String = "Main List",
    val items: List<PackingItem> = emptyList(),
    val template: Boolean = false
)

data class PackingItem(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: PackingCategory,
    val quantity: Int = 1,
    val packed: Boolean = false,
    val essential: Boolean = false,
    val weightGrams: Int = 0,
    val notes: String? = null
)

enum class PackingCategory(
    val displayName: String,
    val icon: String
) {
    CLOTHING("Clothing", "👕"),
    TOILETRIES("Toiletries", "🧴"),
    ELECTRONICS("Electronics", "📱"),
    DOCUMENTS("Documents", "📄"),
    MEDICATIONS("Medications", "💊"),
    FOOD("Food", "🍎"),
    ACCESSORIES("Accessories", "🕶️"),
    SHOES("Shoes", "👟"),
    OUTDOOR("Outdoor", "🏕️"),
    KIDS("Kids", "🧸"),
    PETS("Pets", "🐕"),
    MISC("Miscellaneous", "📦");
}

/**
 * Expense
 */
@Entity(tableName = "Expense")
data class Expense(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val tripId: String,
    val title: String,
    val amount: Float,
    val category: ExpenseCategory = ExpenseCategory.MISC,
    val date: Instant = Instant.now(),
    val notes: String? = null,
    val receiptPath: String? = null
)

enum class ExpenseCategory(
    val displayName: String,
    val icon: String
) {
    TRANSPORTATION("Transportation", "🚌"),
    ACCOMMODATION("Accommodation", "🏨"),
    FOOD("Food", "🍽️"),
    ACTIVITIES("Activities", "🎯"),
    SHOPPING("Shopping", "🛍️"),
    MISC("Miscellaneous", "📦");
}

/**
 * Expense split result
 */
data class ExpenseSplit(
    val contactId: String,
    val contactName: String,
    val amountOwed: Float,
    val amountPaid: Float,
    val balance: Float                    // Positive = they owe you, negative = you owe them
)

enum class DocumentType(
    val displayName: String,
    val icon: String
) {
    PASSPORT("Passport", "📘"),
    VISA("Visa", "🛂"),
    ID_CARD("ID Card", "🪪"),
    DRIVERS_LICENSE("Driver's License", "🪪"),
    INSURANCE("Insurance", "📋"),
    VACCINATION("Vaccination Record", "💉"),
    TICKET("Ticket", "🎫"),
    RESERVATION("Reservation", "📄"),
    OTHER("Other", "📌");
}

/**
 * Offline map region
 */
@Entity(tableName = "MapRegion")
data class MapRegion(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double,
    val zoomLevels: IntRange = 10..16,
    val downloadSizeMb: Long = 0,
    val downloaded: Boolean = false,
    val downloadProgress: Float = 0f,
    val lastUpdated: Instant? = null
)

/**
 * Companion role
 */
enum class CompanionRole(
    val displayName: String,
    val icon: String
) {
    ORGANIZER("Organizer", "👑"),
    COMPANION("Companion", "👥"),
    CHILD("Child", "👶"),
    PET("Pet", "🐕");
}

/**
 * Trip statistics
 */
data class TripStats(
    val totalTrips: Int = 0,
    val completedTrips: Int = 0,
    val upcomingTrips: Int = 0,
    val countriesVisited: Int = 0,
    val citiesVisited: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalDaysTraveled: Int = 0,
    val favoriteDestination: String? = null
)