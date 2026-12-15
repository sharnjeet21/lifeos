package com.lifeos.app.di

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.lifeos.data.LifeOSDatabase
import com.lifeos.ml.classifier.ContextClassifier
import com.lifeos.ml.embedding.EmbeddingGenerator
import com.lifeos.ml.llm.LocalLLM
import com.lifeos.ml.vector.VectorDatabase
import com.lifeos.domain.repository.*
import com.lifeos.data.repository.ContactsRepository
import com.lifeos.data.repository.impl.*
import com.lifeos.feature.context.engine.ContextEngine
import com.lifeos.feature.context.geofence.GeofenceManager
import com.lifeos.feature.focus.timer.FocusTimerEngine
import com.lifeos.feature.home.dashboard.HomeDashboardViewModel
import com.lifeos.feature.lifelog.timeline.LifeLogManager
import com.lifeos.feature.safety.sos.SosManager
import com.lifeos.feature.safety.falldetection.FallDetectionManager
import com.lifeos.feature.scheduler.SmartScheduler
import com.lifeos.feature.health.healthconnect.HealthConnectManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Inject
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideCoroutineScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.Main)
    }
    
    @Provides
    @Singleton
    fun provideContextRepository(@ApplicationContext context: Context, scope: CoroutineScope): ContextRepository {
        return ContextRepositoryImpl(context, scope)
    }
    
    @Provides
    @Singleton
    fun provideHealthRepository(@ApplicationContext context: Context, scope: CoroutineScope): HealthRepository {
        return HealthRepositoryImpl(context, scope)
    }
    
    @Provides
    @Singleton
    fun provideFinanceRepository(@ApplicationContext context: Context, scope: CoroutineScope): FinanceRepository {
        return FinanceRepositoryImpl(context, scope)
    }
    
    @Provides
    @Singleton
    fun provideCalendarRepository(@ApplicationContext context: Context, scope: CoroutineScope): CalendarRepository {
        return CalendarRepositoryImpl(context, scope)
    }
    
    @Provides
    @Singleton
    fun provideFocusRepository(@ApplicationContext context: Context, scope: CoroutineScope): FocusRepository {
        return FocusRepositoryImpl(context, scope)
    }
    
    @Provides
    @Singleton
    fun provideSafetyRepository(@ApplicationContext context: Context, scope: CoroutineScope): SafetyRepository {
        return SafetyRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideContactsRepository(@ApplicationContext context: Context): ContactsRepository {
        return ContactsRepository(context)
    }

    @Provides
    @Singleton
    fun provideLifeLogRepository(@ApplicationContext context: Context, scope: CoroutineScope): LifeLogRepository {
        return LifeLogRepositoryImpl(context, scope)
    }
    
    @Provides
    @Singleton
    fun provideAutomationRepository(@ApplicationContext context: Context, scope: CoroutineScope): AutomationRepository {
        return AutomationRepositoryImpl(context, scope)
    }
    
    @Provides
    @Singleton
    fun provideAIRepository(@ApplicationContext context: Context, scope: CoroutineScope): AIRepository {
        return AiRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideNotificationRepository(@ApplicationContext context: Context, scope: CoroutineScope): NotificationRepository {
        return NotificationRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideHabitRepository(@ApplicationContext context: Context, scope: CoroutineScope): HabitRepository {
        return HabitRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideNutritionRepository(@ApplicationContext context: Context, scope: CoroutineScope): NutritionRepository {
        return NutritionRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideMeditationRepository(@ApplicationContext context: Context, scope: CoroutineScope): MeditationRepository {
        return MeditationRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideSocialRepository(@ApplicationContext context: Context, scope: CoroutineScope): SocialRepository {
        return SocialRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideTravelRepository(@ApplicationContext context: Context, scope: CoroutineScope): TravelRepository {
        return TravelRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideLearningRepository(@ApplicationContext context: Context, scope: CoroutineScope): LearningRepository {
        return LearningRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideHomeRepository(@ApplicationContext context: Context, scope: CoroutineScope): HomeRepository {
        return HomeRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideSchedulerRepository(@ApplicationContext context: Context, scope: CoroutineScope): SchedulerRepository {
        return SchedulerRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideBackupRepository(@ApplicationContext context: Context, scope: CoroutineScope): BackupRepository {
        return BackupRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideVoiceRepository(@ApplicationContext context: Context, scope: CoroutineScope): VoiceRepository {
        return VoiceRepositoryImpl(context, scope)
    }

    @Provides
    @Singleton
    fun provideContextClassifier(@ApplicationContext context: Context): ContextClassifier {
        return ContextClassifier(context)
    }
    
    @Provides
    @Singleton
    fun provideEmbeddingGenerator(@ApplicationContext context: Context): EmbeddingGenerator {
        return EmbeddingGenerator(context)
    }
    
    @Provides
    @Singleton
    fun provideLocalLLM(@ApplicationContext context: Context): LocalLLM {
        return LocalLLM(context)
    }
    
    @Provides
    @Singleton
    fun provideVectorDatabase(@ApplicationContext context: Context): VectorDatabase {
        return VectorDatabase(context)
    }
    
    @Provides
    @Singleton
    fun provideGeofenceManager(
        application: Application,
        contextRepository: ContextRepository,
        scope: CoroutineScope
    ): GeofenceManager {
        return GeofenceManager(application, contextRepository, scope)
    }
    
    @Provides
    @Singleton
    fun provideContextEngine(
        application: Application,
        contextRepository: ContextRepository,
        geofenceManager: GeofenceManager,
        contextClassifier: ContextClassifier,
        scope: CoroutineScope
    ): ContextEngine {
        return ContextEngine(application, contextRepository, geofenceManager, contextClassifier, scope)
    }
    
    @Provides
    @Singleton
    fun provideSosManager(
        application: Application,
        safetyRepository: SafetyRepository,
        scope: CoroutineScope
    ): SosManager {
        return SosManager(application, safetyRepository, scope)
    }
    
    @Provides
    @Singleton
    fun provideFallDetectionManager(
        application: Application,
        safetyRepository: SafetyRepository,
        scope: CoroutineScope
    ): FallDetectionManager {
        return FallDetectionManager(application, safetyRepository, scope)
    }
    
    @Provides
    @Singleton
    fun provideFocusTimerEngine(
        application: Application,
        focusRepository: FocusRepository,
        scope: CoroutineScope
    ): FocusTimerEngine {
        return FocusTimerEngine(application, focusRepository, scope)
    }
    
    @Provides
    @Singleton
    fun provideLifeLogManager(
        application: Application,
        lifeLogRepository: LifeLogRepository,
        scope: CoroutineScope
    ): LifeLogManager {
        return LifeLogManager(application, lifeLogRepository, scope)
    }
    
    @Provides
    @Singleton
    fun provideSmartScheduler(
        application: Application,
        calendarRepository: CalendarRepository,
        focusRepository: FocusRepository
    ): SmartScheduler {
        return SmartScheduler(application, calendarRepository, focusRepository)
    }
    
    @Provides
    @Singleton
    fun provideHealthConnectManager(
        application: Application,
        healthRepository: HealthRepository,
        scope: CoroutineScope
    ): HealthConnectManager {
        return HealthConnectManager(application, healthRepository, scope)
    }
    
    @Provides
    @Singleton
    fun provideRagEngine(
        application: Application,
        embeddingGenerator: EmbeddingGenerator,
        localLLM: LocalLLM,
        vectorDatabase: VectorDatabase,
        aiRepository: AIRepository,
        lifeLogRepository: LifeLogRepository,
        calendarRepository: CalendarRepository,
        financeRepository: FinanceRepository,
        healthRepository: HealthRepository,
        notificationRepository: com.lifeos.domain.repository.NotificationRepository,
        habitRepository: HabitRepository,
        nutritionRepository: NutritionRepository,
        meditationRepository: MeditationRepository,
        socialRepository: SocialRepository,
        travelRepository: TravelRepository,
        learningRepository: LearningRepository,
        homeRepository: HomeRepository,
        schedulerRepository: SchedulerRepository,
        backupRepository: BackupRepository,
        voiceRepository: VoiceRepository,
        safetyRepository: SafetyRepository,
        focusRepository: FocusRepository,
        contextRepository: ContextRepository,
        scope: CoroutineScope
    ): com.lifeos.feature.ai.rag.RagEngine {
        return com.lifeos.feature.ai.rag.RagEngine(
            application, embeddingGenerator, localLLM, vectorDatabase,
            aiRepository, lifeLogRepository, calendarRepository,
            financeRepository, healthRepository, notificationRepository,
            habitRepository, nutritionRepository, meditationRepository,
            socialRepository, travelRepository, learningRepository,
            homeRepository, schedulerRepository, backupRepository,
            voiceRepository, safetyRepository, focusRepository,
            contextRepository, scope
        )
    }
}
