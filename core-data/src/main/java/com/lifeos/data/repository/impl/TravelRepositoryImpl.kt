package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.TripDao
import com.lifeos.data.dao.ItineraryItemDao
import com.lifeos.data.dao.PackingListDao
import com.lifeos.data.dao.ExpenseDao
import com.lifeos.data.dao.TravelDocumentDao
import com.lifeos.domain.model.Trip
import com.lifeos.domain.model.ItineraryItem
import com.lifeos.domain.model.PackingList
import com.lifeos.domain.model.Expense
import com.lifeos.domain.model.TravelDocument
import com.lifeos.domain.model.TripStatus
import com.lifeos.domain.repository.TravelRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TravelRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : TravelRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val tripDao: TripDao = database.tripDao()
    private val itineraryDao: ItineraryItemDao = database.itineraryItemDao()
    private val packingDao: PackingListDao = database.packingListDao()
    private val expenseDao: ExpenseDao = database.expenseDao()
    private val documentDao: TravelDocumentDao = database.travelDocumentDao()

    override suspend fun getUpcomingTrips(): Result<List<Trip>> = withIO {
        val today = LocalDate.now()
        val upcoming = tripDao.getUpcoming(today)
        Result.success(upcoming)
    }

    override suspend fun getTripsInRange(start: LocalDate, end: LocalDate): Result<List<Trip>> = withIO {
        val allTrips = tripDao.observeAll().first()
        val inRange = allTrips.filter { trip ->
            // Trip model has startDate/endDate as LocalDate already
            !(trip.endDate.isBefore(start) || trip.startDate.isAfter(end))
        }
        Result.success(inRange)
    }

    override suspend fun getTripDocuments(tripId: String): Result<List<TravelDocument>> = withIO {
        Result.success(documentDao.getByTrip(tripId))
    }

    override suspend fun getPackingList(tripId: String): Result<PackingList?> = withIO {
        val lists = packingDao.getByTrip(tripId)
        Result.success(lists.firstOrNull())
    }

    override suspend fun getTripExpenses(tripId: String): Result<List<Expense>> = withIO {
        Result.success(expenseDao.getByTrip(tripId))
    }
}