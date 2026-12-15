package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

@Entity(tableName = "UserPreference")
data class UserPreference(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val value: String,
    val type: PreferenceType,
    val updatedAt: Instant = Instant.now()
)

enum class PreferenceType {
    STRING, BOOLEAN, INT, LONG, FLOAT, DOUBLE, JSON
}

data class AppSettings(
    // General
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val language: String = "en",
    val firstRunCompleted: Boolean = false,
    val onboardingVersion: Int = 0,
    
    // Privacy & Security
    val biometricLockEnabled: Boolean = false,
    val autoLockTimeoutMinutes: Int = 5,
    val analyticsEnabled: Boolean = true,
    val crashReportingEnabled: Boolean = true,
    val localOnlyMode: Boolean = false,
    
    // Context Engine
    val contextEngineEnabled: Boolean = true,
    val activityRecognitionIntervalMs: Long = 30000,
    val geofenceRadiusDefault: Float = 100f,
    val minContextConfidence: Float = 0.6f,
    
    // Health
    val healthConnectEnabled: Boolean = false,
    val wearDeviceEnabled: Boolean = false,
    val fallDetectionEnabled: Boolean = true,
    val heartRateAlertThreshold: Int = 120,
    val stressAlertThreshold: Int = 80,
    val waterReminderEnabled: Boolean = true,
    val waterReminderIntervalMinutes: Int = 60,
    val dailyWaterGoalMl: Int = 2500,
    
    // Finance
    val financeAutoCategorize: Boolean = true,
    val financeNotificationListenerEnabled: Boolean = false,
    val financeSmsParserEnabled: Boolean = false,
    val budgetAlertThreshold: Float = 0.8f,
    
    // Scheduler
    val calendarSyncEnabled: Boolean = false,
    val focusModeEnabled: Boolean = true,
    val smartSchedulingEnabled: Boolean = true,
    val energyPredictionEnabled: Boolean = true,
    
    // Safety
    val sosConfiguration: SOSConfiguration = SOSConfiguration(
        triggerMethod = SOSTriggerMethod.POWER_BUTTON_5X,
        countdownSeconds = 5,
        autoCallEmergency = false,
        emergencyNumber = "112",
        sendLocationToContacts = true,
        sendAudioRecording = false,
        recordingDurationSeconds = 30,
        fakeCallEnabled = true,
        fakeCallDelaySeconds = 3,
        silentMode = false,
        requiredUnlock = false
    ),
    
    // AI
    val aiLocalOnly: Boolean = true,
    val aiModelPreference: AIModelPreference = AIModelPreference.GEMMA_2B,
    val aiTemperature: Float = 0.7f,
    val aiMaxTokens: Int = 2048,
    val aiRagEnabled: Boolean = true,
    
    // Focus
    val focusDefaultDurationMinutes: Int = 25,
    val focusBreakDurationMinutes: Int = 5,
    val focusLongBreakDurationMinutes: Int = 15,
    val focusAutoStartBreaks: Boolean = false,
    val focusSoundEnabled: Boolean = true,
    val focusVibrationEnabled: Boolean = true,
    
    // Notifications
    val notificationsEnabled: Boolean = true,
    val notificationChannels: Map<String, Boolean> = emptyMap(),
    val quietHoursEnabled: Boolean = true,
    val quietHoursStart: String = "22:00",
    val quietHoursEnd: String = "07:00"
)

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

enum class AIModelPreference {
    GEMMA_2B, PHI_3_MINI, CLOUD_API
}
