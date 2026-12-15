package com.lifeos.app.di

import android.content.Context
import androidx.room.Room
import com.lifeos.common.Result
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.converters.Converters
import com.lifeos.data.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideLifeOSDatabase(@ApplicationContext context: Context): LifeOSDatabase {
        val encryptionKey = getOrCreateEncryptionKey(context)
        val database = LifeOSDatabase.getInstance(context, encryptionKey)
        LifeOSDatabaseSeeder.seedIfEmpty(database)
        return database
    }
    
    @Provides
    @Singleton
    fun provideContextEventDao(database: LifeOSDatabase): ContextEventDao = database.contextEventDao()

    @Provides
    @Singleton
    fun provideHealthVitalDao(database: LifeOSDatabase): HealthVitalDao = database.healthVitalDao()

    @Provides
    @Singleton
    fun provideFinanceTransactionDao(database: LifeOSDatabase): FinanceTransactionDao = database.financeTransactionDao()

    @Provides
    @Singleton
    fun provideCalendarEventDao(database: LifeOSDatabase): CalendarEventDao = database.calendarEventDao()

    @Provides
    @Singleton
    fun provideAutomationRuleDao(database: LifeOSDatabase): AutomationRuleDao = database.automationRuleDao()

    @Provides
    @Singleton
    fun provideAutomationExecutionDao(database: LifeOSDatabase): AutomationExecutionDao = database.automationExecutionDao()

    @Provides
    @Singleton
    fun provideLifeLogEntryDao(database: LifeOSDatabase): LifeLogEntryDao = database.lifeLogEntryDao()

    @Provides
    @Singleton
    fun provideSafetyContactDao(database: LifeOSDatabase): SafetyContactDao = database.safetyContactDao()

    @Provides
    @Singleton
    fun provideSafetyEventDao(database: LifeOSDatabase): SafetyEventDao = database.safetyEventDao()

    @Provides
    @Singleton
    fun provideSOSConfigurationDao(database: LifeOSDatabase): SOSConfigurationDao = database.sosConfigurationDao()

    @Provides
    @Singleton
    fun provideEmergencyInfoDao(database: LifeOSDatabase): EmergencyInfoDao = database.emergencyInfoDao()

    @Provides
    @Singleton
    fun provideFallDetectionConfigDao(database: LifeOSDatabase): FallDetectionConfigDao = database.fallDetectionConfigDao()

    @Provides
    @Singleton
    fun provideFocusSessionDao(database: LifeOSDatabase): FocusSessionDao = database.focusSessionDao()

    @Provides
    @Singleton
    fun provideFocusBlockDao(database: LifeOSDatabase): FocusBlockDao = database.focusBlockDao()

    @Provides
    @Singleton
    fun provideFocusSettingsDao(database: LifeOSDatabase): FocusSettingsDao = database.focusSettingsDao()

    @Provides
    @Singleton
    fun provideAIVectorEntryDao(database: LifeOSDatabase): AIVectorEntryDao = database.aiVectorEntryDao()

    @Provides
    @Singleton
    fun provideAIChatMessageDao(database: LifeOSDatabase): AIChatMessageDao = database.aiChatMessageDao()

    @Provides
    @Singleton
    fun providePromptTemplateDao(database: LifeOSDatabase): PromptTemplateDao = database.promptTemplateDao()

    @Provides
    @Singleton
    fun provideUserPreferenceDao(database: LifeOSDatabase): UserPreferenceDao = database.userPreferenceDao()

    @Provides
    @Singleton
    fun provideBudgetDao(database: LifeOSDatabase): BudgetDao = database.budgetDao()

    @Provides
    @Singleton
    fun provideInvestmentDao(database: LifeOSDatabase): InvestmentDao = database.investmentDao()

    @Provides
    @Singleton
    fun provideGeofenceRegionDao(database: LifeOSDatabase): GeofenceRegionDao = database.geofenceRegionDao()

    @Provides
    @Singleton
    fun provideSmartDeviceDao(database: LifeOSDatabase): SmartDeviceDao = database.smartDeviceDao()

    @Provides
    @Singleton
    fun provideSleepSessionDao(database: LifeOSDatabase): SleepSessionDao = database.sleepSessionDao()

    @Provides
    @Singleton
    fun provideWorkoutSessionDao(database: LifeOSDatabase): WorkoutSessionDao = database.workoutSessionDao()

    @Provides
    @Singleton
    fun provideLocationShareDao(database: LifeOSDatabase): LocationShareDao = database.locationShareDao()

    @Provides
    @Singleton
    fun provideBreakReminderDao(database: LifeOSDatabase): BreakReminderDao = database.breakReminderDao()

    @Provides
    @Singleton
    fun provideFocusStateDao(database: LifeOSDatabase): FocusStateDao = database.focusStateDao()

    @Provides
    @Singleton
    fun provideMemoryDao(database: LifeOSDatabase): MemoryDao = database.memoryDao()

    @Provides
    @Singleton
    fun provideReflectionDao(database: LifeOSDatabase): ReflectionDao = database.reflectionDao()

    @Provides
    @Singleton
    fun provideTimelineEntryDao(database: LifeOSDatabase): TimelineEntryDao = database.timelineEntryDao()

    @Provides
    @Singleton
    fun provideVoiceCommandDao(database: LifeOSDatabase): VoiceCommandDao = database.voiceCommandDao()

    @Provides
    @Singleton
    fun provideVoiceNoteDao(database: LifeOSDatabase): VoiceNoteDao = database.voiceNoteDao()

    @Provides
    @Singleton
    fun provideHabitDao(database: LifeOSDatabase): HabitDao = database.habitDao()

    @Provides
    @Singleton
    fun provideFoodItemDao(database: LifeOSDatabase): FoodItemDao = database.foodItemDao()

    @Provides
    @Singleton
    fun provideMealEntryDao(database: LifeOSDatabase): MealEntryDao = database.mealEntryDao()

    @Provides
    @Singleton
    fun provideNutritionGoalsDao(database: LifeOSDatabase): NutritionGoalsDao = database.nutritionGoalsDao()

    @Provides
    @Singleton
    fun provideRecipeDao(database: LifeOSDatabase): RecipeDao = database.recipeDao()

    @Provides
    @Singleton
    fun provideWaterEntryDao(database: LifeOSDatabase): WaterEntryDao = database.waterEntryDao()

    @Provides
    @Singleton
    fun provideMeditationSessionDao(database: LifeOSDatabase): MeditationSessionDao = database.meditationSessionDao()

    @Provides
    @Singleton
    fun provideMeditationEntryDao(database: LifeOSDatabase): MeditationEntryDao = database.meditationEntryDao()

    @Provides
    @Singleton
    fun provideMeditationProgramDao(database: LifeOSDatabase): MeditationProgramDao = database.meditationProgramDao()

    @Provides
    @Singleton
    fun provideMeditationStreakDao(database: LifeOSDatabase): MeditationStreakDao = database.meditationStreakDao()

    @Provides
    @Singleton
    fun provideMeditationReminderDao(database: LifeOSDatabase): MeditationReminderDao = database.meditationReminderDao()

    @Provides
    @Singleton
    fun provideHrvDataDao(database: LifeOSDatabase): HrvDataDao = database.hrvDataDao()

    // Calendar
    @Provides
    @Singleton
    fun provideCalendarAccountDao(database: LifeOSDatabase): CalendarAccountDao = database.calendarAccountDao()

    @Provides
    @Singleton
    fun provideConflictDao(database: LifeOSDatabase): ConflictDao = database.conflictDao()

    @Provides
    @Singleton
    fun provideSchedulingSuggestionDao(database: LifeOSDatabase): SchedulingSuggestionDao = database.schedulingSuggestionDao()

    @Provides
    @Singleton
    fun provideCalendarViewSettingsDao(database: LifeOSDatabase): CalendarViewSettingsDao = database.calendarViewSettingsDao()

    @Provides
    @Singleton
    fun provideTimeBlockDao(database: LifeOSDatabase): TimeBlockDao = database.timeBlockDao()

    // Learning
    @Provides
    @Singleton
    fun provideFlashcardDao(database: LifeOSDatabase): FlashcardDao = database.flashcardDao()

    @Provides
    @Singleton
    fun provideDeckDao(database: LifeOSDatabase): DeckDao = database.deckDao()

    @Provides
    @Singleton
    fun provideReviewResultDao(database: LifeOSDatabase): ReviewResultDao = database.reviewResultDao()

    @Provides
    @Singleton
    fun provideFSRSStateDao(database: LifeOSDatabase): FSRSStateDao = database.fsrsStateDao()

    @Provides
    @Singleton
    fun provideSkillNodeDao(database: LifeOSDatabase): SkillNodeDao = database.skillNodeDao()

    @Provides
    @Singleton
    fun provideSkillTreeDao(database: LifeOSDatabase): SkillTreeDao = database.skillTreeDao()

    @Provides
    @Singleton
    fun provideSkillProgressDao(database: LifeOSDatabase): SkillProgressDao = database.skillProgressDao()

    @Provides
    @Singleton
    fun provideLearningSessionDao(database: LifeOSDatabase): LearningSessionDao = database.learningSessionDao()

    // Social
    @Provides
    @Singleton
    fun provideContactDao(database: LifeOSDatabase): ContactDao = database.contactDao()

    @Provides
    @Singleton
    fun provideInteractionDao(database: LifeOSDatabase): InteractionDao = database.interactionDao()

    @Provides
    @Singleton
    fun provideRelationshipScoreDao(database: LifeOSDatabase): RelationshipScoreDao = database.relationshipScoreDao()

    @Provides
    @Singleton
    fun provideSpecialDateDao(database: LifeOSDatabase): SpecialDateDao = database.specialDateDao()

    @Provides
    @Singleton
    fun provideSocialInsightDao(database: LifeOSDatabase): SocialInsightDao = database.socialInsightDao()

    @Provides
    @Singleton
    fun provideContactGroupDao(database: LifeOSDatabase): ContactGroupDao = database.contactGroupDao()

    // Travel
    @Provides
    @Singleton
    fun provideTripDao(database: LifeOSDatabase): TripDao = database.tripDao()

    @Provides
    @Singleton
    fun provideItineraryItemDao(database: LifeOSDatabase): ItineraryItemDao = database.itineraryItemDao()

    @Provides
    @Singleton
    fun providePackingListDao(database: LifeOSDatabase): PackingListDao = database.packingListDao()

    @Provides
    @Singleton
    fun provideExpenseDao(database: LifeOSDatabase): ExpenseDao = database.expenseDao()

    @Provides
    @Singleton
    fun provideTravelDocumentDao(database: LifeOSDatabase): TravelDocumentDao = database.travelDocumentDao()

    @Provides
    @Singleton
    fun provideMapRegionDao(database: LifeOSDatabase): MapRegionDao = database.mapRegionDao()

    @Provides
    @Singleton
    fun provideTravelCompanionDao(database: LifeOSDatabase): TravelCompanionDao = database.travelCompanionDao()

    // Home
    @Provides
    @Singleton
    fun provideDeviceDao(database: LifeOSDatabase): DeviceDao = database.deviceDao()

    @Provides
    @Singleton
    fun provideRoomDao(database: LifeOSDatabase): RoomDao = database.roomDao()

    @Provides
    @Singleton
    fun provideDeviceGroupDao(database: LifeOSDatabase): DeviceGroupDao = database.deviceGroupDao()

    @Provides
    @Singleton
    fun provideSceneDao(database: LifeOSDatabase): SceneDao = database.sceneDao()

    @Provides
    @Singleton
    fun provideAutomationDao(database: LifeOSDatabase): AutomationDao = database.automationDao()

    @Provides
    @Singleton
    fun provideEnergyReadingDao(database: LifeOSDatabase): EnergyReadingDao = database.energyReadingDao()

    @Provides
    @Singleton
    fun provideHomeModeDao(database: LifeOSDatabase): HomeModeDao = database.homeModeDao()

    @Provides
    @Singleton
    fun provideMatterNetworkDao(database: LifeOSDatabase): MatterNetworkDao = database.matterNetworkDao()

    // Backup
    @Provides
    @Singleton
    fun provideBackupConfigDao(database: LifeOSDatabase): BackupConfigDao = database.backupConfigDao()

    @Provides
    @Singleton
    fun provideBackupRecordDao(database: LifeOSDatabase): BackupRecordDao = database.backupRecordDao()

    @Provides
    @Singleton
    fun provideBackupManifestDao(database: LifeOSDatabase): BackupManifestDao = database.backupManifestDao()

    @Provides
    @Singleton
    fun provideCloudSyncStatusDao(database: LifeOSDatabase): CloudSyncStatusDao = database.cloudSyncStatusDao()

    @Provides
    @Singleton
    fun provideRestoreRecordDao(database: LifeOSDatabase): RestoreRecordDao = database.restoreRecordDao()

    @Provides
    @Singleton
    fun provideIntegrityCheckDao(database: LifeOSDatabase): IntegrityCheckDao = database.integrityCheckDao()

    @Provides
    @Singleton
    fun provideNotificationRecordDao(database: LifeOSDatabase): NotificationRecordDao = database.notificationRecordDao()

    @Provides
    @Singleton
    fun provideApplicationContext(@ApplicationContext context: Context): Context = context

    private fun getOrCreateEncryptionKey(context: Context): ByteArray {
        return ByteArray(32) { 0 }
    }
}
