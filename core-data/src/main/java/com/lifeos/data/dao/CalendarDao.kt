package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.CalendarEvent
import com.lifeos.domain.model.CalendarAccount
import com.lifeos.domain.model.Conflict
import com.lifeos.domain.model.SchedulingSuggestion
import com.lifeos.domain.model.CalendarViewSettings
import com.lifeos.domain.model.TimeBlock
import java.time.LocalDate
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarAccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: CalendarAccount): Long

    @Query("SELECT * FROM CalendarAccount WHERE id = :id")
    suspend fun getById(id: String): CalendarAccount?

    @Query("SELECT * FROM CalendarAccount WHERE isSyncEnabled = 1 ORDER BY name")
    suspend fun getEnabledAccounts(): List<CalendarAccount>

    @Query("SELECT * FROM CalendarAccount ORDER BY name")
    fun observeAll(): Flow<List<CalendarAccount>>

    @Update
    suspend fun update(account: CalendarAccount): Int

    @Delete
    suspend fun delete(account: CalendarAccount): Int
}

@Dao
interface ConflictDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conflict: Conflict): Long

    @Query("SELECT * FROM Conflict WHERE eventId1 = :eventId OR eventId2 = :eventId")
    suspend fun getConflictsForEvent(eventId: String): List<Conflict>

    @Query("SELECT * FROM Conflict WHERE severity IN (:severities) ORDER BY overlapMinutes DESC")
    suspend fun getConflictsBySeverity(severities: List<com.lifeos.domain.model.ConflictSeverity>): List<Conflict>

    @Update
    suspend fun update(conflict: Conflict): Int

    @Delete
    suspend fun delete(conflict: Conflict): Int
}

@Dao
interface SchedulingSuggestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(suggestion: SchedulingSuggestion): Long

    @Query("SELECT * FROM SchedulingSuggestion WHERE confidence > :minConfidence ORDER BY confidence DESC LIMIT :limit")
    suspend fun getHighConfidenceSuggestions(minConfidence: Float, limit: Int): List<SchedulingSuggestion>

    @Update
    suspend fun update(suggestion: SchedulingSuggestion): Int

    @Delete
    suspend fun delete(suggestion: SchedulingSuggestion): Int
}

@Dao
interface CalendarViewSettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(settings: CalendarViewSettings): Long

    @Query("SELECT * FROM CalendarViewSettings WHERE id = 1")
    suspend fun getSettings(): CalendarViewSettings?

    @Update
    suspend fun update(settings: CalendarViewSettings): Int
}

@Dao
interface TimeBlockDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(block: TimeBlock): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(blocks: List<TimeBlock>)

    @Query("SELECT * FROM TimeBlock WHERE recurring = 1 ORDER BY startTime")
    suspend fun getRecurringBlocks(): List<TimeBlock>

    @Query("SELECT * FROM TimeBlock WHERE category = :category ORDER BY startTime")
    suspend fun getByCategory(category: com.lifeos.domain.model.BlockCategory): List<TimeBlock>

    @Update
    suspend fun update(block: TimeBlock): Int

    @Delete
    suspend fun delete(block: TimeBlock): Int
}