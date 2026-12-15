package com.lifeos.data

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lifeos.data.converters.Converters
import com.lifeos.data.dao.*
import com.lifeos.domain.model.*

@TypeConverters(Converters::class)
@Database(
    entities = [
        ContextEvent::class,
        HealthVital::class,
        FinanceTransaction::class,
        CalendarEvent::class,
        AutomationRule::class,
        SafetyContact::class,
        SafetyEvent::class,
        SOSConfiguration::class,
        EmergencyInfo::class,
        FallDetectionConfig::class,
        FocusSession::class,
        FocusBlock::class,
        FocusSettings::class,
        AIVectorEntry::class,
        AIChatMessage::class,
        PromptTemplate::class,
        UserPreference::class,
        Budget::class,
        Investment::class,
        GeofenceRegion::class,
        SmartDevice::class,
        SleepSession::class,
        WorkoutSession::class,
        LocationShare::class,
        BreakReminder::class,
        FocusState::class,
        Memory::class,
        Reflection::class,
        TimelineEntry::class,
        AutomationExecution::class,
        VoiceCommand::class,
        VoiceNote::class,
        Habit::class,
        HabitEntry::class,
        HabitStack::class,
        ImplementationIntention::class,
        FoodItem::class,
        MealEntry::class,
        NutritionGoals::class,
        Recipe::class,
        WaterEntry::class,
        MeditationSession::class,
        MeditationEntry::class,
        MeditationProgram::class,
        MeditationStreak::class,
        MeditationReminder::class,
        HrvDataPoint::class,
        // Calendar
        CalendarAccount::class,
        Conflict::class,
        SchedulingSuggestion::class,
        CalendarViewSettings::class,
        TimeBlock::class,
        // Learning
        Flashcard::class,
        Deck::class,
        ReviewResult::class,
        FSRSState::class,
        SkillNode::class,
        SkillTree::class,
        SkillProgress::class,
        LearningSession::class,
        // Social
        Contact::class,
        Interaction::class,
        RelationshipScore::class,
        SpecialDate::class,
        SocialInsight::class,
        ContactGroup::class,
        // Travel
        Trip::class,
        ItineraryItem::class,
        PackingList::class,
        Expense::class,
        TravelDocument::class,
        MapRegion::class,
        TravelCompanion::class,
        // Home
        Device::class,
        Room::class,
        DeviceGroup::class,
        Scene::class,
        Automation::class,
        EnergyReading::class,
        HomeMode::class,
        MatterNetwork::class,
        // Backup
        BackupConfig::class,
        BackupRecord::class,
        BackupManifest::class,
        CloudSyncStatus::class,
        RestoreRecord::class,
        IntegrityCheck::class,
        LifeLogEntry::class,
        NotificationRecord::class
    ],
    version = 3,
    exportSchema = false
)
abstract class LifeOSDatabase : RoomDatabase() {
    
    abstract fun contextEventDao(): ContextEventDao
    abstract fun healthVitalDao(): HealthVitalDao
    abstract fun financeTransactionDao(): FinanceTransactionDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun automationRuleDao(): AutomationRuleDao
    abstract fun automationExecutionDao(): AutomationExecutionDao
    abstract fun lifeLogEntryDao(): LifeLogEntryDao
    abstract fun safetyContactDao(): SafetyContactDao
    abstract fun safetyEventDao(): SafetyEventDao
    abstract fun sosConfigurationDao(): SOSConfigurationDao
    abstract fun emergencyInfoDao(): EmergencyInfoDao
    abstract fun fallDetectionConfigDao(): FallDetectionConfigDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun focusBlockDao(): FocusBlockDao
    abstract fun focusSettingsDao(): FocusSettingsDao
    abstract fun aiVectorEntryDao(): AIVectorEntryDao
    abstract fun aiChatMessageDao(): AIChatMessageDao
    abstract fun promptTemplateDao(): PromptTemplateDao
    abstract fun userPreferenceDao(): UserPreferenceDao
    abstract fun budgetDao(): BudgetDao
    abstract fun investmentDao(): InvestmentDao
    abstract fun geofenceRegionDao(): GeofenceRegionDao
    abstract fun smartDeviceDao(): SmartDeviceDao
    abstract fun sleepSessionDao(): SleepSessionDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun locationShareDao(): LocationShareDao
    abstract fun breakReminderDao(): BreakReminderDao
    abstract fun focusStateDao(): FocusStateDao
    abstract fun memoryDao(): MemoryDao
    abstract fun reflectionDao(): ReflectionDao
    abstract fun timelineEntryDao(): TimelineEntryDao
    abstract fun voiceCommandDao(): VoiceCommandDao
    abstract fun voiceNoteDao(): VoiceNoteDao
    abstract fun habitDao(): HabitDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun mealEntryDao(): MealEntryDao
    abstract fun nutritionGoalsDao(): NutritionGoalsDao
    abstract fun recipeDao(): RecipeDao
    abstract fun waterEntryDao(): WaterEntryDao
    abstract fun meditationSessionDao(): MeditationSessionDao
    abstract fun meditationEntryDao(): MeditationEntryDao
    abstract fun meditationProgramDao(): MeditationProgramDao
    abstract fun meditationStreakDao(): MeditationStreakDao
    abstract fun meditationReminderDao(): MeditationReminderDao
    abstract fun hrvDataDao(): HrvDataDao
    // Calendar
    abstract fun calendarAccountDao(): CalendarAccountDao
    abstract fun conflictDao(): ConflictDao
    abstract fun schedulingSuggestionDao(): SchedulingSuggestionDao
    abstract fun calendarViewSettingsDao(): CalendarViewSettingsDao
    abstract fun timeBlockDao(): TimeBlockDao
    // Learning
    abstract fun flashcardDao(): FlashcardDao
    abstract fun deckDao(): DeckDao
    abstract fun reviewResultDao(): ReviewResultDao
    abstract fun fsrsStateDao(): FSRSStateDao
    abstract fun skillNodeDao(): SkillNodeDao
    abstract fun skillTreeDao(): SkillTreeDao
    abstract fun skillProgressDao(): SkillProgressDao
    abstract fun learningSessionDao(): LearningSessionDao
    // Social
    abstract fun contactDao(): ContactDao
    abstract fun interactionDao(): InteractionDao
    abstract fun relationshipScoreDao(): RelationshipScoreDao
    abstract fun specialDateDao(): SpecialDateDao
    abstract fun socialInsightDao(): SocialInsightDao
    abstract fun contactGroupDao(): ContactGroupDao
    // Travel
    abstract fun tripDao(): TripDao
    abstract fun itineraryItemDao(): ItineraryItemDao
    abstract fun packingListDao(): PackingListDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun travelDocumentDao(): TravelDocumentDao
    abstract fun mapRegionDao(): MapRegionDao
    abstract fun travelCompanionDao(): TravelCompanionDao
    // Home
    abstract fun deviceDao(): DeviceDao
    abstract fun roomDao(): RoomDao
    abstract fun deviceGroupDao(): DeviceGroupDao
    abstract fun sceneDao(): SceneDao
    abstract fun automationDao(): AutomationDao
    abstract fun energyReadingDao(): EnergyReadingDao
    abstract fun homeModeDao(): HomeModeDao
    abstract fun matterNetworkDao(): MatterNetworkDao
    // Backup
    abstract fun backupConfigDao(): BackupConfigDao
    abstract fun backupRecordDao(): BackupRecordDao
    abstract fun backupManifestDao(): BackupManifestDao
    abstract fun cloudSyncStatusDao(): CloudSyncStatusDao
    abstract fun restoreRecordDao(): RestoreRecordDao
    abstract fun integrityCheckDao(): IntegrityCheckDao
    abstract fun notificationRecordDao(): NotificationRecordDao

    companion object {
        @Volatile
        private var INSTANCE: LifeOSDatabase? = null
        private val LOCK = Any()
        
        fun getInstance(context: Context, encryptionKey: ByteArray): LifeOSDatabase {
            return INSTANCE ?: synchronized(LOCK) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    LifeOSDatabase::class.java,
                    "lifeos.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
