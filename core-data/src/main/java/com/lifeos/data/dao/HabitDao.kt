package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction
import com.lifeos.domain.model.Habit
import com.lifeos.domain.model.HabitEntry
import com.lifeos.domain.model.HabitStack
import com.lifeos.domain.model.HabitStreak
import com.lifeos.domain.model.ImplementationIntention
import com.lifeos.domain.model.HabitCategory
import com.lifeos.domain.model.HabitStatus
import com.lifeos.domain.model.HabitFrequency
import com.lifeos.domain.model.HabitDifficulty
import com.lifeos.domain.model.HabitReminder
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.Instant

@Dao
interface HabitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: Habit): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habits: List<Habit>)

    @Query("SELECT * FROM Habit WHERE id = :id")
    suspend fun getById(id: String): Habit?

    @Query("SELECT * FROM Habit WHERE status = :status ORDER BY createdAt")
    suspend fun getByStatus(status: HabitStatus): List<Habit>

    @Query("SELECT * FROM Habit WHERE status = :status ORDER BY createdAt")
    fun observeByStatus(status: HabitStatus): Flow<List<Habit>>

    @Query("SELECT * FROM Habit ORDER BY createdAt")
    fun observeAll(): Flow<List<Habit>>

    @Query("SELECT * FROM Habit WHERE category = :category AND status = :status ORDER BY createdAt")
    suspend fun getByCategory(category: HabitCategory, status: HabitStatus): List<Habit>

    @Query("SELECT * FROM Habit WHERE status = :status AND (frequency = 'DAILY' OR frequency = 'CUSTOM' OR frequency = 'INTERVAL') ORDER BY createdAt")
    suspend fun getDueHabits(status: HabitStatus = HabitStatus.ACTIVE): List<Habit>

    @Update
    suspend fun update(habit: Habit): Int

    @Query("UPDATE Habit SET status = :status, updatedAt = :now WHERE id = :id")
    suspend fun updateStatus(id: String, status: HabitStatus, now: Instant): Int

    @Query("UPDATE Habit SET streak = :streak, updatedAt = :now WHERE id = :id")
    suspend fun updateStreak(id: String, streak: HabitStreak, now: Instant): Int

    @Query("UPDATE Habit SET updatedAt = :order WHERE id = :id")
    suspend fun updateSortOrder(id: String, order: Int): Int

    @Delete
    suspend fun delete(habit: Habit): Int

    @Query("DELETE FROM Habit WHERE id = :id")
    suspend fun deleteById(id: String): Int

    // Habit Entries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: HabitEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<HabitEntry>)

    @Query("SELECT * FROM HabitEntry WHERE habitId = :habitId AND date = :date")
    suspend fun getEntry(habitId: String, date: LocalDate): HabitEntry?

    @Query("SELECT * FROM HabitEntry WHERE habitId = :habitId ORDER BY date DESC LIMIT :limit")
    suspend fun getEntriesForHabit(habitId: String, limit: Int): List<HabitEntry>

    @Query("SELECT * FROM HabitEntry WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    suspend fun getEntriesInRange(start: LocalDate, end: LocalDate): List<HabitEntry>

    @Query("SELECT * FROM HabitEntry WHERE date = :date ORDER BY habitId")
    suspend fun getEntriesForDate(date: LocalDate): List<HabitEntry>

    @Query("SELECT * FROM HabitEntry WHERE date = :date")
    fun observeEntriesForDate(date: LocalDate): Flow<List<HabitEntry>>

    @Query("SELECT COUNT(*) FROM HabitEntry WHERE habitId = :habitId AND date BETWEEN :start AND :end AND completed = 1")
    suspend fun getCompletionCount(habitId: String, start: LocalDate, end: LocalDate): Int

    @Delete
    suspend fun deleteEntry(entry: HabitEntry): Int

    // Habit Stacks
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStack(stack: HabitStack): Long

    @Query("SELECT * FROM HabitStack WHERE anchorHabitId = :anchorId AND enabled = 1 ORDER BY `order`")
    suspend fun getStacksForAnchor(anchorId: String): List<HabitStack>

    @Query("SELECT * FROM HabitStack WHERE enabled = 1 ORDER BY `order`")
    fun observeEnabledStacks(): Flow<List<HabitStack>>

    @Update
    suspend fun updateStack(stack: HabitStack): Int

    @Delete
    suspend fun deleteStack(stack: HabitStack): Int

    // Implementation Intentions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntention(intention: ImplementationIntention): Long

    @Query("SELECT * FROM ImplementationIntention WHERE habitId = :habitId AND enabled = 1")
    suspend fun getIntentionsForHabit(habitId: String): List<ImplementationIntention>

    @Query("SELECT * FROM ImplementationIntention WHERE enabled = 1")
    fun observeEnabledIntentions(): Flow<List<ImplementationIntention>>

    @Update
    suspend fun updateIntention(intention: ImplementationIntention): Int

    @Delete
    suspend fun deleteIntention(intention: ImplementationIntention): Int

    // Analytics
    @Query("SELECT COUNT(*) FROM Habit WHERE status = :status")
    suspend fun countByStatus(status: HabitStatus): Int

    @Query("SELECT COUNT(*) FROM HabitEntry WHERE habitId = :habitId AND completed = 1")
    suspend fun getTotalCompletions(habitId: String): Int
}