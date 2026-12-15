package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

@Entity(tableName = "SafetyContact")
data class SafetyContact(

 @PrimaryKey

 val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val email: String?,
    val relationship: String,
    val isPrimary: Boolean = false,
    val canReceiveSOS: Boolean = true,
    val canReceiveLocation: Boolean = true,
    val notifyOnLowBattery: Boolean = false,
    val notifyOnFall: Boolean = true,
    val notifyOnHeartRateAlert: Boolean = false
)

@Entity(tableName = "EmergencyInfo")
data class EmergencyInfo(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val bloodType: String?,
    val allergies: List<String> = emptyList(),
    val medications: List<String> = emptyList(),
    val conditions: List<String> = emptyList(),
    val emergencyContacts: List<SafetyContact> = emptyList(),
    val doctorName: String?,
    val doctorPhone: String?,
    val insuranceProvider: String?,
    val insurancePolicyNumber: String?,
    val organDonor: Boolean = false
)

@Entity(tableName = "FallDetectionConfig")
data class FallDetectionConfig(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val isEnabled: Boolean = true,
    val sensitivity: FallSensitivity = FallSensitivity.MEDIUM,
    val requireConfirmation: Boolean = true,
    val confirmationTimeoutSeconds: Int = 60,
    val autoSOSAfterTimeout: Boolean = true,
    val minImpactThreshold: Float = 2.5f, // g-force
    val minPostImpactStillnessMs: Int = 1000
)

enum class FallSensitivity {
    LOW, MEDIUM, HIGH
}

@Entity(tableName = "SafetyEvent")
data class SafetyEvent(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val type: SafetyEventType,
    val timestamp: Instant = Instant.now(),
    val locationLatitude: Double?,
    val locationLongitude: Double?,
    val message: String?,
    val contactsNotified: List<String> = emptyList(),
    val emergencyServicesCalled: Boolean = false,
    val audioRecordingUri: String? = null,
    val resolved: Boolean = false,
    val resolvedAt: Instant? = null
)

enum class SafetyEventType {
    SOS_TRIGGERED, FALL_DETECTED, LOW_BATTERY_ALERT, HEART_RATE_ALERT,
    STRESS_ALERT, MANUAL_CHECK_IN, FAKE_CALL_TRIGGERED
}

@Entity(tableName = "SOSConfiguration")
data class SOSConfiguration(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val triggerMethod: SOSTriggerMethod,
    val countdownSeconds: Int = 5,
    val autoCallEmergency: Boolean = false,
    val emergencyNumber: String = "112",
    val sendLocationToContacts: Boolean = true,
    val sendAudioRecording: Boolean = false,
    val recordingDurationSeconds: Int = 30,
    val fakeCallEnabled: Boolean = true,
    val fakeCallDelaySeconds: Int = 3,
    val silentMode: Boolean = false,
    val requiredUnlock: Boolean = false
)

enum class SOSTriggerMethod {
    POWER_BUTTON_5X, VOLUME_BUTTONS, SHAKE, VOICE_COMMAND, WIDGET, TILE, AUTOMATIC_FALL
}
