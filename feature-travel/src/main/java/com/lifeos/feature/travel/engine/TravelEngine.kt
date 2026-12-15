package com.lifeos.feature.travel.engine

import android.content.Context
import com.lifeos.data.dao.TripDao
import com.lifeos.data.dao.ItineraryItemDao
import com.lifeos.data.dao.PackingListDao
import com.lifeos.data.dao.ExpenseDao
import com.lifeos.data.dao.TravelDocumentDao
import com.lifeos.data.dao.MapRegionDao
import com.lifeos.data.dao.TravelCompanionDao
import com.lifeos.domain.model.Trip
import com.lifeos.domain.model.ItineraryItem
import com.lifeos.domain.model.PackingList
import com.lifeos.domain.model.Expense
import com.lifeos.domain.model.TravelDocument
import com.lifeos.domain.model.MapRegion
import com.lifeos.domain.model.TravelCompanion
import java.time.LocalDate
import java.time.Instant
import com.lifeos.domain.model.ExpenseCategory
import com.lifeos.domain.model.ExpenseSplit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.SupervisorJob

@Singleton
class TravelEngine @Inject constructor(
    private val context: Context,
    private val tripDao: TripDao,
    private val itineraryDao: ItineraryItemDao,
    private val packingDao: PackingListDao,
    private val expenseDao: ExpenseDao,
    private val documentDao: TravelDocumentDao,
    private val mapRegionDao: MapRegionDao,
    private val companionDao: TravelCompanionDao
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // State
    private val _trips = MutableStateFlow<List<Trip>>(emptyList())
    val trips = _trips.asStateFlow()

    private val _currentTrip = MutableStateFlow<Trip?>(null)
    val currentTrip = _currentTrip.asStateFlow()

    private val _itinerary = MutableStateFlow<List<ItineraryItem>>(emptyList())
    val itinerary = _itinerary.asStateFlow()

    private val _packingLists = MutableStateFlow<List<PackingList>>(emptyList())
    val packingLists = _packingLists.asStateFlow()

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses = _expenses.asStateFlow()

    private val _documents = MutableStateFlow<List<TravelDocument>>(emptyList())
    val documents = _documents.asStateFlow()

    private val _companions = MutableStateFlow<List<TravelCompanion>>(emptyList())
    val companions = _companions.asStateFlow()

    init {
        loadTrips()
    }

    private fun loadTrips() {
        scope.launch {
            _trips.value = tripDao.getByStatuses(
                listOf(
                    com.lifeos.domain.model.TripStatus.PLANNING,
                    com.lifeos.domain.model.TripStatus.BOOKED,
                    com.lifeos.domain.model.TripStatus.IN_PROGRESS
                )
            )
        }
    }

    suspend fun createTrip(trip: Trip): Trip {
        tripDao.insert(trip)
        loadTrips()
        return trip
    }

    suspend fun updateTrip(trip: Trip): Trip {
        tripDao.update(trip)
        loadTrips()
        if (_currentTrip.value?.id == trip.id) {
            _currentTrip.value = trip
        }
        return trip
    }

    suspend fun deleteTrip(tripId: String) {
        val trip = tripDao.getById(tripId)
        trip?.let { tripDao.delete(it) }
        loadTrips()
    }

    suspend fun setCurrentTrip(tripId: String?) {
        _currentTrip.value = tripId?.let { tripDao.getById(it) }
        if (tripId != null) {
            loadItinerary(tripId)
            loadPackingLists(tripId)
            loadExpenses(tripId)
            loadDocuments(tripId)
            loadCompanions(tripId)
        }
    }

    private fun loadItinerary(tripId: String) {
        scope.launch {
            _itinerary.value = itineraryDao.getByTrip(tripId)
        }
    }

    private fun loadPackingLists(tripId: String) {
        scope.launch {
            _packingLists.value = packingDao.getByTrip(tripId)
        }
    }

    private fun loadExpenses(tripId: String) {
        scope.launch {
            _expenses.value = expenseDao.getByTrip(tripId)
        }
    }

    private fun loadDocuments(tripId: String) {
        scope.launch {
            _documents.value = documentDao.getByTrip(tripId)
        }
    }

    private fun loadCompanions(tripId: String) {
        scope.launch {
            _companions.value = companionDao.getByTrip(tripId)
        }
    }

    // Itinerary
    suspend fun addItineraryItem(item: ItineraryItem): ItineraryItem {
        itineraryDao.insert(item)
        loadItinerary(item.tripId)
        return item
    }

    suspend fun updateItineraryItem(item: ItineraryItem): ItineraryItem {
        itineraryDao.update(item)
        loadItinerary(item.tripId)
        return item
    }

    suspend fun deleteItineraryItem(itemId: String) {
        val trip = _currentTrip.value
        trip?.let { current ->
            val item = _itinerary.value.find { it.id == itemId }
            item?.let { itineraryDao.delete(it) }
            loadItinerary(current.id)
        }
    }

    // Packing
    suspend fun createPackingList(list: PackingList): PackingList {
        packingDao.insert(list)
        loadPackingLists(list.tripId)
        return list
    }

    suspend fun addPackingItem(listId: String, item: com.lifeos.domain.model.PackingItem): PackingList {
        val list = packingDao.getByTrip(_currentTrip.value?.id ?: "").find { it.id == listId }
        list?.let {
            val updated = it.copy(items = it.items + item)
            packingDao.update(updated)
            loadPackingLists(it.tripId)
        }
        return list!!
    }

    suspend fun togglePackingItem(listId: String, itemId: String, packed: Boolean) {
        val list = _packingLists.value.find { it.id == listId }
        list?.let {
            val updatedItems = it.items.map {
                if (it.id == itemId) it.copy(packed = packed) else it
            }
            val updated = it.copy(items = updatedItems)
            packingDao.update(updated)
            loadPackingLists(it.tripId)
        }
    }

    suspend fun getPackingProgress(listId: String): Pair<Int, Int> {
        val list = _packingLists.value.find { it.id == listId }
        return list?.let {
            val packed = it.items.count { it.packed }
            val total = it.items.size
            packed to total
        } ?: 0 to 0
    }

    // Expenses
    suspend fun addExpense(expense: Expense): Expense {
        expenseDao.insert(expense)
        loadExpenses(expense.tripId)
        return expense
    }

    suspend fun updateExpense(expense: Expense): Expense {
        expenseDao.update(expense)
        loadExpenses(expense.tripId)
        return expense
    }

    suspend fun deleteExpense(expenseId: String) {
        val trip = _currentTrip.value
        trip?.let { current ->
            val expense = _expenses.value.find { it.id == expenseId }
            expense?.let { expenseDao.delete(it) }
            loadExpenses(current.id)
        }
    }

    suspend fun calculateSplits(tripId: String): List<ExpenseSplit> {
        val expenses = expenseDao.getByTrip(tripId)
        val companions = companionDao.getByTrip(tripId)

        val totals = mutableMapOf<String, Float>()
        val paidBy = mutableMapOf<String, Float>()

        // Participants who share/settle expenses: "me" plus every companion with a resolved contact id
        val participantIds: List<String> =
            companions.map { it.contactId ?: it.id } + "me"

        for (expense in expenses) {
            // Expense has no per-expense split list in the domain model, so split equally
            // across the trip's participants (falling back to "me" for a solo trip).
            val splitBetween: List<String> =
                if (participantIds.isEmpty()) listOf("me") else participantIds

            val perPerson = expense.amount / splitBetween.size

            for (person in splitBetween) {
                totals[person] = totals.getOrDefault(person, 0f) + perPerson
            }
            paidBy["me"] = paidBy.getOrDefault("me", 0f) + expense.amount
        }

        return companions.map { companion ->
            val companionId = companion.contactId ?: companion.id
            val totalOwed = totals.getOrDefault(companionId, 0f)
            val totalPaid = paidBy.getOrDefault(companionId, 0f)
            ExpenseSplit(
                contactId = companionId,
                contactName = companion.name,
                amountOwed = totalOwed,
                amountPaid = totalPaid,
                balance = totalPaid - totalOwed
            )
        } + listOf(ExpenseSplit(
            contactId = "me",
            contactName = "Me",
            amountOwed = totals.getOrDefault("me", 0f),
            amountPaid = paidBy.getOrDefault("me", 0f),
            balance = paidBy.getOrDefault("me", 0f) - totals.getOrDefault("me", 0f)
        ))
    }

    // Documents
    suspend fun addDocument(doc: TravelDocument): TravelDocument {
        documentDao.insert(doc)
        loadDocuments(doc.tripId)
        return doc
    }

    suspend fun getExpiringDocuments(tripId: String, before: LocalDate): List<TravelDocument> {
        return documentDao.getExpiringBefore(tripId, before)
    }

    // Maps
    suspend fun downloadMapRegion(region: MapRegion): MapRegion {
        mapRegionDao.insert(region.copy(downloaded = true))
        return region
    }

    suspend fun getDownloadedRegions(): List<MapRegion> {
        return mapRegionDao.getDownloaded()
    }

    // Stats
    suspend fun getTripStats(): com.lifeos.domain.model.TripStats {
        val allTrips = tripDao.observeAll().first()
        val completed = allTrips.filter { it.status == com.lifeos.domain.model.TripStatus.COMPLETED }

        val countries = completed.flatMap {
            listOf(it.destination.split(",").first().trim())
        }.distinct()

        return com.lifeos.domain.model.TripStats(
            totalTrips = allTrips.size,
            completedTrips = completed.size,
            upcomingTrips = allTrips.count { it.status != com.lifeos.domain.model.TripStatus.COMPLETED && it.status != com.lifeos.domain.model.TripStatus.CANCELLED },
            countriesVisited = countries.size,
            totalDaysTraveled = completed.sumOf { it.durationDays }
        )
    }
}