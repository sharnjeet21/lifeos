package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.lifeos.domain.model.MeditationSession
import com.lifeos.domain.model.MeditationEntry
import com.lifeos.domain.model.MeditationProgram
import com.lifeos.domain.model.MeditationStreak
import com.lifeos.domain.model.MeditationReminder
import com.lifeos.domain.model.HrvDataPoint
import com.lifeos.domain.model.MeditationType
import com.lifeos.domain.model.Difficulty
import java.time.LocalDate
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface MeditationSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: MeditationSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<MeditationSession>)

    @Query("SELECT * FROM MeditationSession WHERE id = :id")
    suspend fun getById(id: String): MeditationSession?

    @Query("SELECT * FROM MeditationSession WHERE type = :type ORDER BY title")
    suspend fun getByType(type: MeditationType): List<MeditationSession>

    @Query("SELECT * FROM MeditationSession ORDER BY durationMinutes")
    suspend fun getByDifficulty(): List<MeditationSession>

    @Query("SELECT * FROM MeditationSession ORDER BY title")
    suspend fun getFavorites(): List<MeditationSession>

    @Query("SELECT * FROM MeditationSession ORDER BY title")
    fun observeAll(): Flow<List<MeditationSession>>

    @Query("SELECT * FROM MeditationSession WHERE title LIKE '%' || :query || '%' ORDER BY title LIMIT :limit")
    suspend fun search(query: String, limit: Int): List<MeditationSession>

    @Update
    suspend fun update(session: MeditationSession): Int

    @Query("UPDATE MeditationSession SET title = title WHERE id = :id")
    suspend fun setFavorite(id: String): Int

    @Delete
    suspend fun delete(session: MeditationSession): Int
}

@Dao
interface MeditationEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MeditationEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<MeditationEntry>)

    @Query("SELECT * FROM MeditationEntry WHERE id = :id")
    suspend fun getById(id: String): MeditationEntry?

    @Query("SELECT * FROM MeditationEntry WHERE date = :date ORDER BY startTime")
    suspend fun getEntriesForDate(date: LocalDate): List<MeditationEntry>

    @Query("SELECT * FROM MeditationEntry WHERE date = :date ORDER BY startTime")
    fun observeEntriesForDate(date: LocalDate): Flow<List<MeditationEntry>>

    @Query("SELECT * FROM MeditationEntry WHERE sessionId = :sessionId ORDER BY date DESC")
    suspend fun getEntriesForSession(sessionId: String): List<MeditationEntry>

    @Query("SELECT * FROM MeditationEntry WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    suspend fun getEntriesInRange(start: LocalDate, end: LocalDate): List<MeditationEntry>

    @Query("SELECT COUNT(*) FROM MeditationEntry WHERE date = :date")
    suspend fun countForDate(date: LocalDate): Int

    @Query("SELECT SUM(durationMinutes) FROM MeditationEntry WHERE date = :date")
    suspend fun totalMinutesForDate(date: LocalDate): Int?

    @Update
    suspend fun update(entry: MeditationEntry): Int

    @Delete
    suspend fun delete(entry: MeditationEntry): Int
}

@Dao
interface MeditationProgramDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(program: MeditationProgram): Long

    @Query("SELECT * FROM MeditationProgram WHERE id = :id")
    suspend fun getById(id: String): MeditationProgram?

    @Query("SELECT * FROM MeditationProgram WHERE category = :category ORDER BY totalDays")
    suspend fun getByCategory(category: com.lifeos.domain.model.ProgramCategory): List<MeditationProgram>

    @Query("SELECT * FROM MeditationProgram ORDER BY createdAt DESC")
    suspend fun getAll(): List<MeditationProgram>

    @Query("SELECT * FROM MeditationProgram ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MeditationProgram>>

    @Update
    suspend fun update(program: MeditationProgram): Int

    @Delete
    suspend fun delete(program: MeditationProgram): Int
}

@Dao
interface MeditationStreakDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(streak: MeditationStreak): Long

    @Query("SELECT * FROM MeditationStreak WHERE id = 1")
    suspend fun getStreak(): MeditationStreak?

    @Query("SELECT * FROM MeditationStreak WHERE id = 1")
    fun observeStreak(): Flow<MeditationStreak?>

    @Update
    suspend fun update(streak: MeditationStreak): Int
}

@Dao
interface MeditationReminderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: MeditationReminder): Long

    @Query("SELECT * FROM MeditationReminder WHERE id = :id")
    suspend fun getById(id: String): MeditationReminder?

    @Query("SELECT * FROM MeditationReminder WHERE enabled = 1")
    suspend fun getEnabledReminders(): List<MeditationReminder>

    @Update
    suspend fun update(reminder: MeditationReminder): Int

    @Delete
    suspend fun delete(reminder: MeditationReminder): Int
}

@Dao
interface HrvDataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dataPoint: HrvDataPoint): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dataPoints: List<HrvDataPoint>)

    @Query("SELECT * FROM HrvDataPoint WHERE date(timestamp/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY timestamp")
    suspend fun getForDate(date: LocalDate): List<HrvDataPoint>

    @Query("SELECT * FROM HrvDataPoint WHERE date(timestamp/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY timestamp")
    fun observeForDate(date: LocalDate): Flow<List<HrvDataPoint>>

    @Query("SELECT * FROM HrvDataPoint WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp")
    suspend fun getInRange(start: Instant, end: Instant): List<HrvDataPoint>

    @Query("SELECT AVG(hrvMs) FROM HrvDataPoint WHERE date(timestamp/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun getAverageHrvForDate(date: LocalDate): Double?
}