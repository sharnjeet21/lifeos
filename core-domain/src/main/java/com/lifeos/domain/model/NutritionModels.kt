package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class MealType(
    val displayName: String,
    val icon: String,
    val sortOrder: Int
) {
    BREAKFAST("Breakfast", "🍳", 1),
    LUNCH("Lunch", "🍽️", 2),
    DINNER("Dinner", "🍲", 3),
    SNACK("Snack", "🍎", 4),
    DRINK("Drink", "🥤", 5),
    SUPPLEMENT("Supplement", "💊", 6);
}

/**
 * Nutrient information
 */
data class Nutrients(
    val calories: Float = 0f,           // kcal
    val protein: Float = 0f,            // g
    val carbohydrates: Float = 0f,      // g
    val fat: Float = 0f,                // g
    val fiber: Float = 0f,              // g
    val sugar: Float = 0f,              // g
    val sodium: Float = 0f,             // mg
    val cholesterol: Float = 0f,        // mg
    val saturatedFat: Float = 0f,       // g
    val transFat: Float = 0f,           // g
    val potassium: Float = 0f,          // mg
    val calcium: Float = 0f,            // mg
    val iron: Float = 0f,               // mg
    val vitaminC: Float = 0f,           // mg
    val vitaminD: Float = 0f,           // µg
    val vitaminB12: Float = 0f,         // µg
    val magnesium: Float = 0f,          // mg
    val zinc: Float = 0f                // mg
) {
    operator fun plus(other: Nutrients): Nutrients = Nutrients(
        calories = calories + other.calories,
        protein = protein + other.protein,
        carbohydrates = carbohydrates + other.carbohydrates,
        fat = fat + other.fat,
        fiber = fiber + other.fiber,
        sugar = sugar + other.sugar,
        sodium = sodium + other.sodium,
        cholesterol = cholesterol + other.cholesterol,
        saturatedFat = saturatedFat + other.saturatedFat,
        transFat = transFat + other.transFat,
        potassium = potassium + other.potassium,
        calcium = calcium + other.calcium,
        iron = iron + other.iron,
        vitaminC = vitaminC + other.vitaminC,
        vitaminD = vitaminD + other.vitaminD,
        vitaminB12 = vitaminB12 + other.vitaminB12,
        magnesium = magnesium + other.magnesium,
        zinc = zinc + other.zinc
    )

    operator fun times(multiplier: Float): Nutrients = Nutrients(
        calories = calories * multiplier,
        protein = protein * multiplier,
        carbohydrates = carbohydrates * multiplier,
        fat = fat * multiplier,
        fiber = fiber * multiplier,
        sugar = sugar * multiplier,
        sodium = sodium * multiplier,
        cholesterol = cholesterol * multiplier,
        saturatedFat = saturatedFat * multiplier,
        transFat = transFat * multiplier,
        potassium = potassium * multiplier,
        calcium = calcium * multiplier,
        iron = iron * multiplier,
        vitaminC = vitaminC * multiplier,
        vitaminD = vitaminD * multiplier,
        vitaminB12 = vitaminB12 * multiplier,
        magnesium = magnesium * multiplier,
        zinc = zinc * multiplier
    )

    companion object {
        val ZERO = Nutrients()
    }
}

/**
 * Food item in database
 */
@Entity(tableName = "FoodItem")
data class FoodItem(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val brand: String? = null,
    val barcode: String? = null,
    val category: FoodCategory = FoodCategory.OTHER,
    val nutrientsPer100g: Nutrients = Nutrients.ZERO,
    val servingSizeGrams: Float = 100f,
    val servingDescription: String = "100g",
    val caloriesPerServing: Float = 0f,
    val isVerified: Boolean = false,
    val source: FoodSource = FoodSource.USER,
    val tags: List<String> = emptyList(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

enum class FoodCategory(
    val displayName: String,
    val icon: String
) {
    FRUITS("Fruits", "🍎"),
    VEGETABLES("Vegetables", "🥦"),
    GRAINS("Grains", "🌾"),
    PROTEINS("Proteins", "🥩"),
    DAIRY("Dairy", "🥛"),
    FATS_OILS("Fats & Oils", "🫒"),
    SNACKS("Snacks", "🍿"),
    BEVERAGES("Beverages", "🥤"),
    CONDIMENTS("Condiments", "🧂"),
    SUPPLEMENTS("Supplements", "💊"),
    MEALS("Prepared Meals", "🍱"),
    FAST_FOOD("Fast Food", "🍔"),
    OTHER("Other", "📦");
}

enum class FoodSource {
    USER,
    OPEN_FOOD_FACTS,
    USDA,
    CUSTOM_DB,
    BARCODE_SCAN,
    IMAGE_RECOGNITION,
    RECIPE_IMPORT
}

/**
 * Meal entry (logged food)
 */
@Entity(tableName = "MealEntry")
data class MealEntry(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val mealType: MealType,
    val timestamp: Instant = Instant.now(),
    val foodItems: List<MealFoodItem> = emptyList(),
    val notes: String? = null,
    val photoPath: String? = null,
    val location: String? = null
) {
    val totalNutrients: Nutrients
        get() = foodItems.fold(Nutrients.ZERO) { acc, item -> acc + item.nutrients }

    val totalCalories: Float
        get() = totalNutrients.calories
}

data class MealFoodItem(
    val foodItemId: String,
    val foodName: String,
    val amount: Float,                  // grams or count
    val unit: String = "g",
    val nutrients: Nutrients
)

/**
 * Daily nutrition summary
 */
data class DailyNutritionSummary(
    val date: LocalDate,
    val meals: List<MealEntry> = emptyList(),
    val goals: NutritionGoals = NutritionGoals(),
    val waterIntakeMl: Int = 0
) {
    val totalNutrients: Nutrients
        get() = meals.fold(Nutrients.ZERO) { acc, meal -> acc + meal.totalNutrients }

    val totalCalories: Float
        get() = totalNutrients.calories

    val macroBreakdown: MacroBreakdown
        get() = MacroBreakdown.fromNutrients(totalNutrients)

    val calorieProgress: Float
        get() = if (goals.dailyCalories > 0) (totalCalories / goals.dailyCalories).coerceIn(0f, 2f) else 0f

    val proteinProgress: Float
        get() = if (goals.dailyProtein > 0) (totalNutrients.protein / goals.dailyProtein).coerceIn(0f, 2f) else 0f

    val carbsProgress: Float
        get() = if (goals.dailyCarbs > 0) (totalNutrients.carbohydrates / goals.dailyCarbs).coerceIn(0f, 2f) else 0f

    val fatProgress: Float
        get() = if (goals.dailyFat > 0) (totalNutrients.fat / goals.dailyFat).coerceIn(0f, 2f) else 0f

    val waterProgress: Float
        get() = if (goals.dailyWaterMl > 0) (waterIntakeMl.toFloat() / goals.dailyWaterMl).coerceIn(0f, 2f) else 0f
}

data class MacroBreakdown(
    val proteinPercent: Float,
    val carbsPercent: Float,
    val fatPercent: Float,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val fatGrams: Float
) {
    companion object {
        fun fromNutrients(n: Nutrients): MacroBreakdown {
            val totalCalories = n.protein * 4 + n.carbohydrates * 4 + n.fat * 9
            if (totalCalories == 0f) return MacroBreakdown(0f, 0f, 0f, 0f, 0f, 0f)
            return MacroBreakdown(
                proteinPercent = (n.protein * 4 / totalCalories * 100).coerceIn(0f, 100f),
                carbsPercent = (n.carbohydrates * 4 / totalCalories * 100).coerceIn(0f, 100f),
                fatPercent = (n.fat * 9 / totalCalories * 100).coerceIn(0f, 100f),
                proteinGrams = n.protein,
                carbsGrams = n.carbohydrates,
                fatGrams = n.fat
            )
        }
    }
}

/**
 * Nutrition goals
 */
@Entity(tableName = "NutritionGoals")
data class NutritionGoals(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val dailyCalories: Float = 2000f,
    val dailyProtein: Float = 150f,         // g
    val dailyCarbs: Float = 250f,           // g
    val dailyFat: Float = 65f,              // g
    val dailyFiber: Float = 25f,            // g
    val dailySugar: Float = 50f,            // g
    val dailySodium: Float = 2300f,         // mg
    val dailyWaterMl: Int = 2500,           // ml
    val mealDistribution: MealDistribution = MealDistribution()
)

data class MealDistribution(
    val breakfastPercent: Float = 0.25f,
    val lunchPercent: Float = 0.35f,
    val dinnerPercent: Float = 0.30f,
    val snackPercent: Float = 0.10f
) {
    fun caloriesForMeal(type: MealType, totalCalories: Float): Float = when (type) {
        MealType.BREAKFAST -> totalCalories * breakfastPercent
        MealType.LUNCH -> totalCalories * lunchPercent
        MealType.DINNER -> totalCalories * dinnerPercent
        MealType.SNACK -> totalCalories * snackPercent
        else -> totalCalories * 0.1f
    }
}

/**
 * Recipe
 */
@Entity(tableName = "Recipe")
data class Recipe(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val ingredients: List<RecipeIngredient> = emptyList(),
    val instructions: List<String> = emptyList(),
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val servings: Int = 1,
    val nutrientsPerServing: Nutrients = Nutrients.ZERO,
    val mealTypes: Set<MealType> = setOf(MealType.LUNCH, MealType.DINNER),
    val tags: List<String> = emptyList(),
    val imagePath: String? = null,
    val source: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    @Ignore
    val totalTimeMinutes: Int = prepTimeMinutes + cookTimeMinutes
}

data class RecipeIngredient(
    val foodItemId: String,
    val foodName: String,
    val amount: Float,
    val unit: String,
    val optional: Boolean = false
)

/**
 * Barcode scan result
 */
data class BarcodeScanResult(
    val barcode: String,
    val foodItem: FoodItem? = null,
    val found: Boolean = false,
    val source: FoodSource = FoodSource.BARCODE_SCAN
)

/**
 * Image recognition result
 */
data class ImageRecognitionResult(
    val foodItems: List<RecognizedFood> = emptyList(),
    val confidence: Float = 0f
)

data class RecognizedFood(
    val name: String,
    val confidence: Float,
    val boundingBox: android.graphics.Rect? = null
)

enum class WaterType(
    val displayName: String,
    val icon: String
) {
    WATER("Water", "💧"),
    COFFEE("Coffee", "☕"),
    TEA("Tea", "🍵"),
    JUICE("Juice", "🧃"),
    SODA("Soda", "🥤"),
    ALCOHOL("Alcohol", "🍺"),
    OTHER("Other", "🥛");
}

/**
 * Nutrition insight
 */
data class NutritionInsight(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val type: NutritionInsightType,
    val title: String,
    val description: String,
    val severity: InsightSeverity,
    val actionable: Boolean = true,
    val relatedMealIds: List<String> = emptyList()
)

enum class NutritionInsightType {
    CALORIE_SURPLUS,
    CALORIE_DEFICIT,
    PROTEIN_LOW,
    PROTEIN_HIGH,
    FIBER_LOW,
    SUGAR_HIGH,
    SODIUM_HIGH,
    WATER_LOW,
    MEAL_SKIPPED,
    GOOD_MACRO_BALANCE,
    CONSISTENT_LOGGING
}

enum class InsightSeverity {
    INFO,
    WARNING,
    CRITICAL
}