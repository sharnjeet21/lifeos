package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

enum class AutomationTrigger {
    CONTEXT_CHANGED, GEOFENCE_ENTER, GEOFENCE_EXIT, GEOFENCE_DWELL,
    TIME_OF_DAY, SUNRISE, SUNSET, CALENDAR_EVENT_START, CALENDAR_EVENT_END,
    BATTERY_LEVEL, CHARGING_STARTED, CHARGING_STOPPED, WIFI_CONNECTED,
    WIFI_DISCONNECTED, BLUETOOTH_DEVICE_CONNECTED, BLUETOOTH_DEVICE_DISCONNECTED,
    NOTIFICATION_RECEIVED, SMS_RECEIVED, CALL_RECEIVED, APP_OPENED, APP_CLOSED,
    HEALTH_METRIC_THRESHOLD, FALL_DETECTED, HEART_RATE_HIGH, STRESS_HIGH,
    CUSTOM
}

enum class AutomationAction {
    SHOW_NOTIFICATION, SEND_SMS, MAKE_CALL, OPEN_APP, CLOSE_APP,
    SET_VOLUME, SET_BRIGHTNESS, TOGGLE_WIFI, TOGGLE_BLUETOOTH, TOGGLE_DND,
    START_FOCUS_SESSION, END_FOCUS_SESSION, START_WORKOUT, LOG_WATER,
    TAKE_MEDICATION, CONTROL_IOT_DEVICE, RUN_SCRIPT, SEND_WEBHOOK,
    PLAY_AUDIO, SPEAK_TEXT, VIBRATE, TAKE_PHOTO, START_RECORDING,
    SHARE_LOCATION, CALL_EMERGENCY, FAKE_CALL, SILENCE_NOTIFICATIONS,
    AUTO_REPLY, BACKUP_DATA, SYNC_CALENDAR
}

@Entity(tableName = "AutomationRule")
data class AutomationRule(

 @PrimaryKey

 val id: Long = 0,
    val name: String,
    val description: String,
    val trigger: AutomationTrigger,
    val triggerConfig: Map<String, String> = emptyMap(),
    val actions: List<AutomationAction>,
    val actionConfigs: List<Map<String, String>> = emptyList(),
    val isEnabled: Boolean = true,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

@Entity(tableName = "AutomationExecution")
data class AutomationExecution(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val ruleId: Long,
    val ruleName: String,
    val trigger: AutomationTrigger,
    val actionsExecuted: List<AutomationAction>,
    val success: Boolean,
    val errorMessage: String? = null,
    val timestamp: Instant = Instant.now()
)

@Entity(tableName = "SmartDevice")
data class SmartDevice(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String,
    val deviceType: SmartDeviceType,
    val address: String, // MAC address or IP
    val isConnected: Boolean = false,
    val lastConnected: Instant? = null,
    val capabilities: List<String> = emptyList(),
    val metadata: Map<String, String> = emptyMap()
)

enum class SmartDeviceType {
    SMART_LIGHT, SMART_PLUG, SMART_THERMOSTAT, SMART_LOCK, SMART_CAMERA,
    SMART_SPEAKER, SMART_TV, WEARABLE, PHONE, TABLET, LAPTOP, IOT_HUB, OTHER
}
