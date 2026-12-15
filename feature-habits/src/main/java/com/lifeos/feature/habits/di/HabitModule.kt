package com.lifeos.feature.habits.di

import android.content.Context
import com.lifeos.feature.habits.engine.HabitEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HabitModule {

    @Provides
    @Singleton
    fun provideHabitEngine(
        @ApplicationContext context: Context,
        habitDao: com.lifeos.data.dao.HabitDao,
        embeddingGenerator: com.lifeos.ml.embedding.EmbeddingGenerator
    ): HabitEngine {
        return HabitEngine(context.applicationContext as android.app.Application, habitDao, embeddingGenerator)
    }
}
