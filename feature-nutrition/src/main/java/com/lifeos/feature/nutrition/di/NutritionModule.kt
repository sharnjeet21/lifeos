package com.lifeos.feature.nutrition.di

import android.app.Application
import com.lifeos.feature.nutrition.engine.NutritionEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NutritionModule {

    @Provides
    @Singleton
    fun provideNutritionEngine(
        application: Application,
        foodItemDao: com.lifeos.data.dao.FoodItemDao,
        mealEntryDao: com.lifeos.data.dao.MealEntryDao,
        nutritionGoalsDao: com.lifeos.data.dao.NutritionGoalsDao,
        recipeDao: com.lifeos.data.dao.RecipeDao,
        waterEntryDao: com.lifeos.data.dao.WaterEntryDao,
        embeddingGenerator: com.lifeos.ml.embedding.EmbeddingGenerator
    ): NutritionEngine {
        return NutritionEngine(
            application,
            foodItemDao,
            mealEntryDao,
            nutritionGoalsDao,
            recipeDao,
            waterEntryDao,
            embeddingGenerator
        )
    }
}