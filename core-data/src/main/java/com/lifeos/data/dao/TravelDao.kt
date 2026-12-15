package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.Trip
import com.lifeos.domain.model.ItineraryItem
import com.lifeos.domain.model.PackingList
import com.lifeos.domain.model.Expense
import com.lifeos.domain.model.TravelDocument
import com.lifeos.domain.model.MapRegion
import com.lifeos.domain.model.TravelCompanion
import java.time.LocalDate
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trip: Trip): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trips: List<Trip>)

    @Query("SELECT * FROM Trip WHERE id = :id")
    suspend fun getById(id: String): Trip?

    @Query("SELECT * FROM Trip WHERE status IN (:statuses) ORDER BY startDate")
    suspend fun getByStatuses(statuses: List<com.lifeos.domain.model.TripStatus>): List<Trip>

    @Query("SELECT * FROM Trip WHERE startDate >= :date ORDER BY startDate")
    suspend fun getUpcoming(date: LocalDate): List<Trip>

    @Query("SELECT * FROM Trip ORDER BY startDate DESC")
    fun observeAll(): Flow<List<Trip>>

    @Update
    suspend fun update(trip: Trip): Int

    @Delete
    suspend fun delete(trip: Trip): Int
}

@Dao
interface ItineraryItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItineraryItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ItineraryItem>)

    @Query("SELECT * FROM ItineraryItem WHERE tripId = :tripId ORDER BY startDateTime")
    suspend fun getByTrip(tripId: String): List<ItineraryItem>

    @Query("SELECT * FROM ItineraryItem WHERE tripId = :tripId AND date(startDateTime) = :date ORDER BY startDateTime")
    suspend fun getForDate(tripId: String, date: LocalDate): List<ItineraryItem>

    @Query("SELECT * FROM ItineraryItem WHERE tripId = :tripId ORDER BY startDateTime")
    fun observeByTrip(tripId: String): Flow<List<ItineraryItem>>

    @Update
    suspend fun update(item: ItineraryItem): Int

    @Delete
    suspend fun delete(item: ItineraryItem): Int
}

@Dao
interface PackingListDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(list: PackingList): Long

    @Query("SELECT * FROM PackingList WHERE tripId = :tripId")
    suspend fun getByTrip(tripId: String): List<PackingList>

    @Update
    suspend fun update(list: PackingList): Int

    @Delete
    suspend fun delete(list: PackingList): Int
}

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<Expense>)

    @Query("SELECT * FROM Expense WHERE tripId = :tripId ORDER BY date DESC")
    suspend fun getByTrip(tripId: String): List<Expense>

    @Query("SELECT * FROM Expense WHERE tripId = :tripId ORDER BY date DESC")
    suspend fun getByTripAndPayer(tripId: String): List<Expense>

    @Query("SELECT SUM(amount) FROM Expense WHERE tripId = :tripId")
    suspend fun getTotalForTrip(tripId: String): Double?

    @Query("SELECT SUM(amount) FROM Expense WHERE tripId = :tripId AND category = :category")
    suspend fun getTotalByCategory(tripId: String, category: com.lifeos.domain.model.ExpenseCategory): Double?

    @Update
    suspend fun update(expense: Expense): Int

    @Delete
    suspend fun delete(expense: Expense): Int
}

@Dao
interface TravelDocumentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doc: TravelDocument): Long

    @Query("SELECT * FROM TravelDocument WHERE tripId = :tripId ORDER BY type")
    suspend fun getByTrip(tripId: String): List<TravelDocument>

    @Query("SELECT * FROM TravelDocument WHERE tripId = :tripId AND expiryDate IS NOT NULL AND expiryDate < :date")
    suspend fun getExpiringBefore(tripId: String, date: LocalDate): List<TravelDocument>

    @Update
    suspend fun update(doc: TravelDocument): Int

    @Delete
    suspend fun delete(doc: TravelDocument): Int
}

@Dao
interface MapRegionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(region: MapRegion): Long

    @Query("SELECT * FROM MapRegion WHERE id = :id")
    suspend fun getById(id: String): MapRegion?

    @Query("SELECT * FROM MapRegion WHERE downloaded = 1 ORDER BY name")
    suspend fun getDownloaded(): List<MapRegion>

    @Update
    suspend fun update(region: MapRegion): Int

    @Delete
    suspend fun delete(region: MapRegion): Int
}

@Dao
interface TravelCompanionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(companion: TravelCompanion): Long

    @Query("SELECT * FROM TravelCompanion WHERE tripId = :tripId")
    suspend fun getByTrip(tripId: String): List<TravelCompanion>

    @Update
    suspend fun update(companion: TravelCompanion): Int

    @Delete
    suspend fun delete(companion: TravelCompanion): Int
}