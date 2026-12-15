package com.lifeos.feature.meditation.di

import android.app.Application
import com.lifeos.feature.meditation.engine.MeditationEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MeditationModule {

    @Provides
    @Singleton
    fun provideMeditationEngine(
        application: Application,
        sessionDao: com.lifeos.data.dao.MeditationSessionDao,
        entryDao: com.lifeos.data.dao.MeditationEntryDao,
        programDao: com.lifeos.data.dao.MeditationProgramDao,
        streakDao: com.lifeos.data.dao.MeditationStreakDao,
        reminderDao: com.lifeos.data.dao.MeditationReminderDao,
        hrvDao: com.lifeos.data.dao.HrvDataDao
    ): MeditationEngine {
        return MeditationEngine(
            application,
            sessionDao,
            entryDao,
            programDao,
            streakDao,
            reminderDao,
            hrvDao
        )
    }
}