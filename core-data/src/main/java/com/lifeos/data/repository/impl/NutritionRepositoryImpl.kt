package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.MealEntryDao
import com.lifeos.data.dao.NutritionGoalsDao
import com.lifeos.data.dao.WaterEntryDao
import com.lifeos.domain.model.MealEntry
import com.lifeos.domain.model.NutritionGoals
import com.lifeos.domain.model.Nutrients
import com.lifeos.domain.model.WaterEntry
import com.lifeos.domain.repository.NutritionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NutritionRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : NutritionRepository {

    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val mealEntryDao: MealEntryDao = database.mealEntryDao()
    private val nutritionGoalsDao: NutritionGoalsDao = database.nutritionGoalsDao()
    private val waterEntryDao: WaterEntryDao = database.waterEntryDao()

    override suspend fun getMealsForDate(date: LocalDate): Result<List<MealEntry>> = withIO {
        Result.success(mealEntryDao.getMealsForDate(date))
    }

    override suspend fun getMealsInRange(start: LocalDate, end: LocalDate): Result<List<MealEntry>> = withIO {
        Result.success(mealEntryDao.getMealsInRange(start, end))
    }

    override suspend fun getNutritionGoals(): Result<NutritionGoals?> = withIO {
        Result.success(nutritionGoalsDao.getLatest())
    }

    override suspend fun getTodayWaterIntake(): Result<Int> = withIO {
        val today = LocalDate.now()
        val totalMl = waterEntryDao.getTotalWaterForDate(today) ?: 0
        Result.success(totalMl)
    }

    override suspend fun getDailyNutrientSummary(date: LocalDate): Result<Nutrients?> = withIO {
        val meals = mealEntryDao.getMealsForDate(date)
        if (meals.isEmpty()) {
            Result.success(null)
        } else {
            val totalNutrients = meals.fold(Nutrients.ZERO) { acc, meal ->
                acc.plus(meal.totalNutrients)
            }
            Result.success(totalNutrients)
        }
    }
}