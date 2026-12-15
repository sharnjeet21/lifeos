package com.lifeos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction
import com.lifeos.domain.model.FoodItem
import com.lifeos.domain.model.MealEntry
import com.lifeos.domain.model.MealType
import com.lifeos.domain.model.NutritionGoals
import com.lifeos.domain.model.Recipe
import com.lifeos.domain.model.WaterEntry
import com.lifeos.domain.model.FoodCategory
import com.lifeos.domain.model.FoodSource
import java.time.LocalDate
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: FoodItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<FoodItem>)

    @Query("SELECT * FROM FoodItem WHERE id = :id")
    suspend fun getById(id: String): FoodItem?

    @Query("SELECT * FROM FoodItem WHERE barcode = :barcode")
    suspend fun getByBarcode(barcode: String): FoodItem?

    @Query("SELECT * FROM FoodItem WHERE name LIKE '%' || :query || '%' ORDER BY name LIMIT :limit")
    suspend fun searchByName(query: String, limit: Int): List<FoodItem>

    @Query("SELECT * FROM FoodItem WHERE category = :category ORDER BY name LIMIT :limit")
    suspend fun getByCategory(category: FoodCategory, limit: Int): List<FoodItem>

    @Query("SELECT * FROM FoodItem WHERE source = :source ORDER BY name LIMIT :limit")
    suspend fun getBySource(source: FoodSource, limit: Int): List<FoodItem>

    @Query("SELECT * FROM FoodItem ORDER BY name")
    fun observeAll(): Flow<List<FoodItem>>

    @Update
    suspend fun update(food: FoodItem): Int

    @Delete
    suspend fun delete(food: FoodItem): Int
}

@Dao
interface MealEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: MealEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(meals: List<MealEntry>)

    @Query("SELECT * FROM MealEntry WHERE id = :id")
    suspend fun getById(id: String): MealEntry?

    @Query("SELECT * FROM MealEntry WHERE date = :date ORDER BY mealType, timestamp")
    suspend fun getMealsForDate(date: LocalDate): List<MealEntry>

    @Query("SELECT * FROM MealEntry WHERE date = :date ORDER BY mealType, timestamp")
    fun observeMealsForDate(date: LocalDate): Flow<List<MealEntry>>

    @Query("SELECT * FROM MealEntry WHERE date BETWEEN :start AND :end ORDER BY date DESC, mealType")
    suspend fun getMealsInRange(start: LocalDate, end: LocalDate): List<MealEntry>

    @Query("SELECT * FROM MealEntry WHERE date = :date AND mealType = :mealType ORDER BY timestamp")
    suspend fun getMealsForDateAndType(date: LocalDate, mealType: MealType): List<MealEntry>

    @Update
    suspend fun update(meal: MealEntry): Int

    @Delete
    suspend fun delete(meal: MealEntry): Int

    @Query("DELETE FROM MealEntry WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface NutritionGoalsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goals: NutritionGoals): Long

    @Query("SELECT * FROM NutritionGoals WHERE id = :id")
    suspend fun getById(id: String): NutritionGoals?

    @Query("SELECT * FROM NutritionGoals ORDER BY id DESC LIMIT 1")
    suspend fun getLatest(): NutritionGoals?

    @Query("SELECT * FROM NutritionGoals ORDER BY id DESC LIMIT 1")
    fun observeLatest(): Flow<NutritionGoals?>

    @Update
    suspend fun update(goals: NutritionGoals): Int
}

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: Recipe): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(recipes: List<Recipe>)

    @Query("SELECT * FROM Recipe WHERE id = :id")
    suspend fun getById(id: String): Recipe?

    @Query("SELECT * FROM Recipe WHERE name LIKE '%' || :query || '%' ORDER BY name LIMIT :limit")
    suspend fun searchByName(query: String, limit: Int): List<Recipe>

    @Query("SELECT * FROM Recipe  ORDER BY name LIMIT :limit")
    suspend fun getByMealType(limit: Int): List<Recipe>

    @Query("SELECT * FROM Recipe ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Recipe>>

    @Update
    suspend fun update(recipe: Recipe): Int

    @Delete
    suspend fun delete(recipe: Recipe): Int
}

@Dao
interface WaterEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WaterEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<WaterEntry>)

    @Query("SELECT * FROM WaterEntry WHERE date(timestamp/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY timestamp")
    suspend fun getEntriesForDate(date: LocalDate): List<WaterEntry>

    @Query("SELECT * FROM WaterEntry WHERE date(timestamp/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY timestamp")
    fun observeEntriesForDate(date: LocalDate): Flow<List<WaterEntry>>

    @Query("SELECT SUM(amountMl) FROM WaterEntry WHERE date(timestamp/1000, 'unixepoch') = date(:date/1000, 'unixepoch')")
    suspend fun getTotalWaterForDate(date: LocalDate): Int?

    @Delete
    suspend fun delete(entry: WaterEntry): Int
}