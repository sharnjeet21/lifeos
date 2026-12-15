package com.lifeos.domain.repository

import com.lifeos.common.Result
import com.lifeos.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

// Context Repository
interface ContextRepository {
    suspend fun insertContextEvent(event: ContextEvent): Result<Long>
    suspend fun getRecentContextEvents(limit: Int): Result<List<ContextEvent>>
    fun observeContextHistory(): Flow<List<ContextEvent>>
    fun observeCurrentContext(): Flow<ContextEvent>
    suspend fun insertGeofence(region: GeofenceRegion): Result<Long>
    suspend fun getActiveGeofences(): Result<List<GeofenceRegion>>
    suspend fun deleteGeofence(id: Long): Result<Unit>
}

// Health Repository
interface HealthRepository {
    suspend fun insertHealthVital(vital: HealthVital): Result<Long>
    suspend fun getVitalsByType(type: HealthMetricType, start: Instant, end: Instant): Result<List<HealthVital>>
    suspend fun getLatestVital(type: HealthMetricType): Result<HealthVital?>
    fun observeVitals(type: HealthMetricType): Flow<List<HealthVital>>
    suspend fun insertSleepSession(session: SleepSession): Result<Long>
    suspend fun getSleepSessions(start: Instant, end: Instant): Result<List<SleepSession>>
    suspend fun insertWorkoutSession(session: WorkoutSession): Result<Long>
    suspend fun getWorkoutSessions(start: Instant, end: Instant): Result<List<WorkoutSession>>
}

// Finance Repository
interface FinanceRepository {
    suspend fun insertTransaction(transaction: FinanceTransaction): Result<Long>
    suspend fun getTransactions(start: Instant, end: Instant): Result<List<FinanceTransaction>>
    suspend fun getTransactionsByCategory(category: TransactionCategory, start: Instant, end: Instant): Result<List<FinanceTransaction>>
    fun observeTransactions(): Flow<List<FinanceTransaction>>
    suspend fun insertBudget(budget: Budget): Result<Long>
    suspend fun getActiveBudgets(): Result<List<Budget>>
    suspend fun insertInvestment(investment: Investment): Result<Long>
    suspend fun getInvestments(): Result<List<Investment>>
    suspend fun updateInvestmentPrice(id: Long, price: Double): Result<Unit>
}

// Calendar Repository
interface CalendarRepository {
    suspend fun insertEvent(event: CalendarEvent): Result<Long>
    suspend fun getEvents(start: Instant, end: Instant): Result<List<CalendarEvent>>
    suspend fun getEventById(id: String): Result<CalendarEvent?>
    suspend fun updateEvent(event: CalendarEvent): Result<Unit>
    suspend fun deleteEvent(id: String): Result<Unit>
    fun observeEvents(start: Instant, end: Instant): Flow<List<CalendarEvent>>
    suspend fun insertLocationShare(share: LocationShare): Result<Long>
    suspend fun getActiveLocationShares(): Result<List<LocationShare>>
}

// Automation Repository
interface AutomationRepository {
    suspend fun insertDevice(device: SmartDevice): Result<Long>
    suspend fun getDevices(): Result<List<SmartDevice>>
    suspend fun updateDevice(device: SmartDevice): Result<Unit>
    suspend fun deleteDevice(id: Long): Result<Unit>
    fun observeDevices(): Flow<List<SmartDevice>>
    suspend fun insertRule(rule: AutomationRule): Result<Long>
    suspend fun getRules(): Result<List<AutomationRule>>
    suspend fun updateRule(rule: AutomationRule): Result<Unit>
    suspend fun deleteRule(id: Long): Result<Unit>
    fun observeRules(): Flow<List<AutomationRule>>
    suspend fun insertExecution(execution: AutomationExecution): Result<Long>
    suspend fun getExecutionsForRule(ruleId: Long, limit: Int): Result<List<AutomationExecution>>
}

// Safety Repository
interface SafetyRepository {
    suspend fun insertEmergencyContact(contact: SafetyContact): Result<Long>
    suspend fun getEmergencyContacts(): Result<List<SafetyContact>>
    suspend fun updateEmergencyContact(contact: SafetyContact): Result<Unit>
    suspend fun deleteEmergencyContact(id: Long): Result<Unit>
    suspend fun insertSafetyEvent(event: SafetyEvent): Result<Long>
    suspend fun getSafetyEvents(start: Instant, end: Instant): Result<List<SafetyEvent>>
    suspend fun insertBreakReminder(reminder: BreakReminder): Result<Long>
    suspend fun getActiveBreakReminders(): Result<List<BreakReminder>>
    suspend fun updateBreakReminder(reminder: BreakReminder): Result<Unit>
    suspend fun deleteBreakReminder(id: Long): Result<Unit>
    suspend fun insertSOSConfiguration(config: SOSConfiguration): Result<Unit>
    suspend fun getSOSConfiguration(): Result<SOSConfiguration>
    suspend fun insertFallDetectionConfig(config: FallDetectionConfig): Result<Unit>
    suspend fun getFallDetectionConfig(): Result<FallDetectionConfig>
    fun observeFocusState(): Flow<FocusState>
    suspend fun updateFocusState(state: FocusState): Result<Unit>
}

// Focus Repository
interface FocusRepository {
    suspend fun insertSession(session: FocusSession): Result<Long>
    suspend fun getSessions(start: Instant, end: Instant): Result<List<FocusSession>>
    suspend fun getActiveSession(): Result<FocusSession?>
    fun observeSessions(): Flow<List<FocusSession>>
    suspend fun getFocusSettings(): Result<FocusSettings>
    suspend fun insertBreakReminder(reminder: BreakReminder): Result<Long>
    suspend fun getActiveBreakReminders(): Result<List<BreakReminder>>
    suspend fun updateBreakReminder(reminder: BreakReminder): Result<Unit>
    suspend fun deleteBreakReminder(id: Long): Result<Unit>
    fun observeFocusState(): Flow<FocusState>
    suspend fun updateFocusState(state: FocusState): Result<Unit>
    
    // Focus Timer methods
    suspend fun startSession(type: FocusType, taskName: String?, durationMinutes: Int?): Result<Unit>
    suspend fun startBreak(isLongBreak: Boolean): Result<Unit>
    fun pauseSession(): Result<Unit>
    suspend fun stopSession(wasInterrupted: Boolean, interruptionReason: String?): Result<Unit>
    suspend fun skipPhase(): Result<Unit>
    
    // Focus Blocks
    suspend fun getBlocksInRange(start: Long, end: Long): Result<List<FocusBlock>>
}

// AI Repository
interface AIRepository {
    suspend fun insertVectorEntry(entry: AIVectorEntry): Result<Long>
    suspend fun searchSimilarVectors(embedding: FloatArray, topK: Int, sourceType: VectorSourceType?): Result<List<AIVectorEntry>>
    suspend fun deleteVectorsBySource(sourceType: VectorSourceType, sourceId: String): Result<Int>
    suspend fun insertChatMessage(message: AIChatMessage): Result<Long>
    suspend fun getChatHistory(sessionId: String, limit: Int): Result<List<AIChatMessage>>
    suspend fun deleteChatSession(sessionId: String): Result<Int>
    suspend fun insertPromptTemplate(template: PromptTemplate): Result<Long>
    suspend fun getPromptTemplates(category: PromptCategory?): Result<List<PromptTemplate>>
}

// Habit Repository
interface HabitRepository {
    suspend fun getActiveHabits(): Result<List<Habit>>
    suspend fun getHabitEntries(date: LocalDate): Result<List<HabitEntry>>
    suspend fun getHabitEntriesInRange(start: LocalDate, end: LocalDate): Result<List<HabitEntry>>
    suspend fun getHabitStreak(habitId: String): Result<HabitStreak?>
    suspend fun getTodaysCompletionStatus(): Result<Map<String, Boolean>>
    suspend fun getHabitTrends(habitId: String, days: Int): Result<HabitTrend?>
}

// Nutrition Repository
interface NutritionRepository {
    suspend fun getMealsForDate(date: LocalDate): Result<List<MealEntry>>
    suspend fun getMealsInRange(start: LocalDate, end: LocalDate): Result<List<MealEntry>>
    suspend fun getNutritionGoals(): Result<NutritionGoals?>
    suspend fun getTodayWaterIntake(): Result<Int>
    suspend fun getDailyNutrientSummary(date: LocalDate): Result<Nutrients?>
}

// Meditation Repository
interface MeditationRepository {
    suspend fun getRecentSessions(limit: Int): Result<List<MeditationEntry>>
    suspend fun getSessionsInRange(start: Instant, end: Instant): Result<List<MeditationEntry>>
    suspend fun getCurrentStreak(): Result<MeditationStreak?>
    suspend fun getTotalMinutesThisWeek(): Result<Int>
    suspend fun getFavoriteSessions(): Result<List<MeditationSession>>
}

// Social Repository
interface SocialRepository {
    suspend fun getFavoriteContacts(): Result<List<Contact>>
    suspend fun getRecentInteractions(limit: Int): Result<List<Interaction>>
    suspend fun getInteractionsInRange(start: Instant, end: Instant): Result<List<Interaction>>
    suspend fun getUpcomingSpecialDates(days: Int): Result<List<SpecialDate>>
    suspend fun getRelationshipScores(): Result<List<RelationshipScore>>
}

// Travel Repository
interface TravelRepository {
    suspend fun getUpcomingTrips(): Result<List<Trip>>
    suspend fun getTripsInRange(start: LocalDate, end: LocalDate): Result<List<Trip>>
    suspend fun getTripDocuments(tripId: String): Result<List<TravelDocument>>
    suspend fun getPackingList(tripId: String): Result<PackingList?>
    suspend fun getTripExpenses(tripId: String): Result<List<Expense>>
}

// Learning Repository
interface LearningRepository {
    suspend fun getActiveSkillTrees(): Result<List<SkillTree>>
    suspend fun getSkillProgress(skillTreeId: String): Result<List<SkillProgress>>
    suspend fun getDueCards(deckId: String, limit: Int): Result<List<Flashcard>>
    suspend fun getRecentLearningSessions(limit: Int): Result<List<LearningSession>>
    suspend fun getReviewStats(deckId: String): Result<Pair<Int, Int>> // (due, reviewed)
}

// Home Repository
interface HomeRepository {
    suspend fun getOnlineDevices(): Result<List<Device>>
    suspend fun getDevicesByRoom(roomId: String): Result<List<Device>>
    suspend fun getAllRooms(): Result<List<Room>>
    suspend fun getActiveScenes(): Result<List<Scene>>
    suspend fun getEnergySummary(period: EnergyPeriod): Result<EnergySummary?>
    suspend fun getCurrentHomeMode(): Result<HomeMode?>
}

// Scheduler Repository
interface SchedulerRepository {
    suspend fun getTodaysSchedule(): Result<DailySchedule?>
    suspend fun getScheduleForDate(date: LocalDate): Result<DailySchedule?>
    suspend fun getTodaysTimeBlocks(): Result<List<TimeBlock>>
    suspend fun getScheduledTasks(date: LocalDate): Result<List<ScheduledTask>>
    suspend fun getHourlyEnergyProfile(): Result<List<HourlyEnergy>>
}

// Backup Repository
interface BackupRepository {
    suspend fun getBackupConfigs(): Result<List<BackupConfig>>
    suspend fun getRecentBackupRecords(limit: Int): Result<List<BackupRecord>>
    suspend fun getLastSuccessfulBackup(): Result<BackupRecord?>
    suspend fun getBackupManifest(configId: String): Result<BackupManifest?>
    suspend fun getIntegrityChecks(limit: Int): Result<List<IntegrityCheck>>
}

// Voice Repository
interface VoiceRepository {
    suspend fun getRecentCommands(limit: Int): Result<List<VoiceCommand>>
    suspend fun getCommandsInRange(start: Instant, end: Instant): Result<List<VoiceCommand>>
    suspend fun getPendingCommands(): Result<List<VoiceCommand>>
    suspend fun getCommandsByType(type: VoiceCommandType, limit: Int): Result<List<VoiceCommand>>
}

// Life Log Repository
interface LifeLogRepository {
    suspend fun insertEntry(entry: LifeLogEntry): Result<Long>
    suspend fun getEntries(start: Instant, end: Instant): Result<List<LifeLogEntry>>
    suspend fun getEntriesByType(type: LifeLogType, start: Instant, end: Instant): Result<List<LifeLogEntry>>
    fun observeEntries(): Flow<List<LifeLogEntry>>
    suspend fun insertMemory(memory: Memory): Result<Long>
    suspend fun getMemories(start: Instant, end: Instant): Result<List<Memory>>
    suspend fun insertReflection(reflection: Reflection): Result<Long>
    suspend fun getReflections(start: Instant, end: Instant): Result<List<Reflection>>
}
