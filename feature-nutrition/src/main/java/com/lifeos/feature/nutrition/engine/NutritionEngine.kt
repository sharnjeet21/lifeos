package com.lifeos.feature.nutrition.engine

import android.app.Application
import android.graphics.Bitmap
import com.lifeos.common.Result
import com.lifeos.data.dao.FoodItemDao
import com.lifeos.data.dao.MealEntryDao
import com.lifeos.data.dao.NutritionGoalsDao
import com.lifeos.data.dao.RecipeDao
import com.lifeos.data.dao.WaterEntryDao
import com.lifeos.domain.model.FoodItem
import com.lifeos.domain.model.FoodSource
import com.lifeos.domain.model.ImageRecognitionResult
import com.lifeos.domain.model.MealEntry
import com.lifeos.domain.model.MealType
import com.lifeos.domain.model.NutritionGoals
import com.lifeos.domain.model.Nutrients
import com.lifeos.domain.model.Recipe
import com.lifeos.domain.model.RecognizedFood
import com.lifeos.domain.model.WaterEntry
import java.time.LocalDate
import com.lifeos.ml.embedding.EmbeddingGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import java.time.Instant
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import javax.inject.Inject

/**
 * Nutrition Engine: Food logging, barcode scanning, image recognition, meal planning, macro tracking
 */
class NutritionEngine @Inject constructor(
    private val application: Application,
    private val foodItemDao: FoodItemDao,
    private val mealEntryDao: MealEntryDao,
    private val nutritionGoalsDao: NutritionGoalsDao,
    private val recipeDao: RecipeDao,
    private val waterEntryDao: WaterEntryDao,
    private val embeddingGenerator: EmbeddingGenerator
) {

    private val TAG = "NutritionEngine"
    private val scope = CoroutineScope(Dispatchers.IO)
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized = _isInitialized.asStateFlow()

    private val _dailySummary = MutableStateFlow<com.lifeos.domain.model.DailyNutritionSummary?>(null)
    val dailySummary = _dailySummary.asStateFlow()

    suspend fun initialize(): Result<Unit> {
        return try {
            val embedResult = embeddingGenerator.initialize()
            if (embedResult is Result.Failure) {
                return Result.failure(embedResult.exception ?: Exception("EmbeddingGenerator init failed"))
            }

            loadDailySummary(LocalDate.now())
            _isInitialized.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========================================================================
    // Food Database
    // ========================================================================

    suspend fun searchFoods(query: String, limit: Int = 20): Result<List<FoodItem>> = try {
        val results = foodItemDao.searchByName(query, limit)
        Result.success(results)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getFoodByBarcode(barcode: String): Result<FoodItem?> = try {
        val food = foodItemDao.getByBarcode(barcode)
        Result.success(food)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addCustomFood(food: FoodItem): Result<FoodItem> = try {
        val saved = food.copy(isVerified = false, source = FoodSource.USER, createdAt = Instant.now())
        foodItemDao.insert(saved)
        Result.success(saved)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Image Recognition (Food Detection)
    // ========================================================================

    suspend fun recognizeFood(bitmap: Bitmap): Result<ImageRecognitionResult> = try {
        // In production: use ML Kit Image Labeling Custom or TensorFlow Lite model
        // For now, return mock results
        val mockFoods = listOf(
            RecognizedFood("Apple", 0.92f),
            RecognizedFood("Chicken Breast", 0.87f),
            RecognizedFood("Rice", 0.81f)
        )

        Result.success(ImageRecognitionResult(
            foodItems = mockFoods,
            confidence = mockFoods.maxByOrNull { it.confidence }?.confidence ?: 0f
        ))
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Meal Logging
    // ========================================================================

    suspend fun logMeal(
        date: LocalDate,
        mealType: MealType,
        foodItems: List<com.lifeos.domain.model.MealFoodItem>,
        notes: String? = null,
        photoPath: String? = null
    ): Result<MealEntry> = try {
        val meal = MealEntry(
            date = date,
            mealType = mealType,
            foodItems = foodItems,
            notes = notes,
            photoPath = photoPath
        )

        mealEntryDao.insert(meal)
        loadDailySummary(date)
        Result.success(meal)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteMeal(mealId: String): Result<Unit> = try {
        val meal = mealEntryDao.getById(mealId)
        if (meal != null) {
            mealEntryDao.delete(meal)
            loadDailySummary(meal.date)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getMealsForDate(date: LocalDate): Result<List<MealEntry>> = try {
        val meals = mealEntryDao.getMealsForDate(date)
        Result.success(meals)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun observeMealsForDate(date: LocalDate) = mealEntryDao.observeMealsForDate(date)

    // ========================================================================
    // Daily Summary
    // ========================================================================

    private fun loadDailySummary(date: LocalDate) {
        scope.launch {
            val meals = mealEntryDao.getMealsForDate(date)
            val goals = nutritionGoalsDao.getLatest() ?: NutritionGoals()
            val waterResult = waterEntryDao.getTotalWaterForDate(date)
            val waterMl = waterResult ?: 0

            val summary = com.lifeos.domain.model.DailyNutritionSummary(
                date = date,
                meals = meals,
                goals = goals,
                waterIntakeMl = waterMl
            )

            _dailySummary.value = summary
        }
    }

    fun observeDailySummary(date: LocalDate) = dailySummary

    // ========================================================================
    // Nutrition Goals
    // ========================================================================

    suspend fun getGoals(): Result<NutritionGoals> = try {
        val goals = nutritionGoalsDao.getLatest() ?: NutritionGoals()
        Result.success(goals)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateGoals(goals: NutritionGoals): Result<Unit> = try {
        nutritionGoalsDao.insert(goals)
        loadDailySummary(LocalDate.now())
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeGoals() = nutritionGoalsDao.observeLatest()

    // ========================================================================
    // Water Tracking
    // ========================================================================

    suspend fun addWater(amountMl: Int, type: com.lifeos.domain.model.WaterType = com.lifeos.domain.model.WaterType.WATER): Result<WaterEntry> = try {
        val entry = WaterEntry(date = LocalDate.now().toString(), amountMl = amountMl)
        waterEntryDao.insert(entry)
        loadDailySummary(LocalDate.now())
        Result.success(entry)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getWaterForDate(date: LocalDate): Result<Int> = try {
        val total = waterEntryDao.getTotalWaterForDate(date) ?: 0
        Result.success(total)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeWaterForDate(date: LocalDate) = waterEntryDao.observeEntriesForDate(date)

    // ========================================================================
    // Recipes
    // ========================================================================

    suspend fun getRecipes(mealType: MealType? = null, limit: Int = 20): Result<List<Recipe>> = try {
        val recipes = recipeDao.getByMealType(limit)
        Result.success(recipes)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun searchRecipes(query: String, limit: Int = 20): Result<List<Recipe>> = try {
        val recipes = recipeDao.searchByName(query, limit)
        Result.success(recipes)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addRecipe(recipe: Recipe): Result<Recipe> = try {
        val saved = recipe.copy(createdAt = Instant.now(), updatedAt = Instant.now())
        recipeDao.insert(saved)
        Result.success(saved)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ========================================================================
    // Insights
    // ========================================================================

    suspend fun generateInsights(date: LocalDate): Result<List<com.lifeos.domain.model.NutritionInsight>> = try {
        val summary = _dailySummary.value ?: return Result.success(emptyList())
        val insights = mutableListOf<com.lifeos.domain.model.NutritionInsight>()

        // Calorie insights
        if (summary.calorieProgress > 1.2f) {
            insights.add(com.lifeos.domain.model.NutritionInsight(
                date = date,
                type = com.lifeos.domain.model.NutritionInsightType.CALORIE_SURPLUS,
                title = "Calorie Surplus",
                description = "You've exceeded your daily calorie goal by ${((summary.calorieProgress - 1) * 100).toInt()}%",
                severity = com.lifeos.domain.model.InsightSeverity.WARNING
            ))
        } else if (summary.calorieProgress < 0.7f && summary.totalCalories > 0) {
            insights.add(com.lifeos.domain.model.NutritionInsight(
                date = date,
                type = com.lifeos.domain.model.NutritionInsightType.CALORIE_DEFICIT,
                title = "Calorie Deficit",
                description = "You're at ${(summary.calorieProgress * 100).toInt()}% of your calorie goal",
                severity = com.lifeos.domain.model.InsightSeverity.INFO
            ))
        }

        // Protein insights
        if (summary.proteinProgress < 0.7f && summary.totalCalories > 0) {
            insights.add(com.lifeos.domain.model.NutritionInsight(
                date = date,
                type = com.lifeos.domain.model.NutritionInsightType.PROTEIN_LOW,
                title = "Low Protein",
                description = "Only ${(summary.proteinProgress * 100).toInt()}% of protein goal reached",
                severity = com.lifeos.domain.model.InsightSeverity.WARNING
            ))
        }

        // Water insights
        if (summary.waterProgress < 0.6f) {
            insights.add(com.lifeos.domain.model.NutritionInsight(
                date = date,
                type = com.lifeos.domain.model.NutritionInsightType.WATER_LOW,
                title = "Low Water Intake",
                description = "You've had ${summary.waterIntakeMl}ml of ${summary.goals.dailyWaterMl}ml",
                severity = com.lifeos.domain.model.InsightSeverity.INFO
            ))
        }

        // Good balance
        if (summary.calorieProgress > 0.8f && summary.calorieProgress < 1.1f &&
            summary.proteinProgress > 0.8f &&
            summary.carbsProgress > 0.5f && summary.carbsProgress < 1.2f &&
            summary.fatProgress > 0.5f && summary.fatProgress < 1.2f) {
            insights.add(com.lifeos.domain.model.NutritionInsight(
                date = date,
                type = com.lifeos.domain.model.NutritionInsightType.GOOD_MACRO_BALANCE,
                title = "Great Macro Balance!",
                description = "Your macros are well balanced today",
                severity = com.lifeos.domain.model.InsightSeverity.INFO
            ))
        }

        Result.success(insights)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun shutdown() {
        scope.coroutineContext[Job]?.cancel()
        executor.shutdown()
    }
}