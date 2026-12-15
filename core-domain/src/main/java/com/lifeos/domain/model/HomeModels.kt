package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.Instant
import java.time.LocalTime

import java.util.UUID

enum class DeviceType(
    val displayName: String,
    val icon: String
) {
    LIGHT("Light", "💡"),
    SWITCH("Switch", "🔘"),
    OUTLET("Outlet", "🔌"),
    THERMOSTAT("Thermostat", "🌡️"),
    SENSOR_TEMPERATURE("Temperature Sensor", "🌡️"),
    SENSOR_HUMIDITY("Humidity Sensor", "💧"),
    SENSOR_MOTION("Motion Sensor", "🏃"),
    SENSOR_CONTACT("Contact Sensor", "🚪"),
    SENSOR_LEAK("Leak Sensor", "💧"),
    SENSOR_SMOKE("Smoke Detector", "🚨"),
    SENSOR_CO("CO Detector", "🚨"),
    LOCK("Lock", "🔒"),
    GARAGE_DOOR("Garage Door", "🚪"),
    BLINDS("Blinds", "🪟"),
    FAN("Fan", "💨"),
    AIR_PURIFIER("Air Purifier", "🌬️"),
    HUMIDIFIER("Humidifier", "💧"),
    DEHUMIDIFIER("Dehumidifier", "💧"),
    ROBOT_VACUUM("Robot Vacuum", "🤖"),
    CAMERA("Camera", "📹"),
    DOORBELL("Doorbell", "🔔"),
    SPEAKER("Speaker", "🔊"),
    TV("TV", "📺"),
    CUSTOM("Custom", "📦");
}

enum class DeviceCapability {
    ON_OFF,
    BRIGHTNESS,
    COLOR_TEMPERATURE,
    COLOR_RGB,
    TEMPERATURE_SETPOINT,
    TEMPERATURE_MEASUREMENT,
    HUMIDITY_MEASUREMENT,
    MOTION_DETECTION,
    CONTACT_DETECTION,
    LOCK_UNLOCK,
    OPEN_CLOSE,
    OPEN_CLOSE_TILT,
    FAN_SPEED,
    MODE_SELECT,
    VOLUME_CONTROL,
    MEDIA_PLAYBACK,
    ENERGY_METERING,
    POWER_METERING
}

enum class DeviceState {
    UNKNOWN,
    ONLINE,
    OFFLINE,
    UPDATING,
    ERROR,
    PAIRING
}

/**
 * Room
 */
@Entity(tableName = "Room")
data class Room(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val icon: String = "🏠",
    val floor: Int = 0,
    val order: Int = 0,
    val backgroundColor: Int = 0xFFE8EAF6.toInt(),
    val deviceIds: List<String> = emptyList()
)

/**
 * Device group
 */
@Entity(tableName = "DeviceGroup")
data class DeviceGroup(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val icon: String = "📦",
    val deviceIds: List<String> = emptyList(),
    val roomId: String? = null,
    val color: Int = 0xFF4285F4.toInt()
)

/**
 * Scene (preset device states)
 */
@Entity(tableName = "Scene")
data class Scene(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val icon: String = "✨",
    val deviceStates: List<SceneDeviceState> = emptyList(),
    val roomId: String? = null,
    val color: Int = 0xFF4285F4.toInt(),
    val favorite: Boolean = false
)

data class SceneDeviceState(
    val deviceId: String,
    val targetState: Map<String, Any> = emptyMap()  // e.g., "on" to true, "brightness" to 80
)

/**
 * Automation
 */
@Entity(tableName = "Automation")
data class Automation(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val enabled: Boolean = true,
    val triggers: List<HomeAutomationTrigger> = emptyList(),
    val conditions: List<AutomationCondition> = emptyList(),
    val actions: List<HomeAutomationAction> = emptyList(),
    val executionMode: ExecutionMode = ExecutionMode.SEQUENTIAL,
    val lastTriggered: Instant? = null,
    val triggerCount: Int = 0,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

sealed interface HomeAutomationTrigger {
    data class DeviceStateChange(
        val deviceId: String,
        val capability: DeviceCapability,
        val operator: StateOperator,
        val value: Any
    ) : HomeAutomationTrigger

    data class TimeOfDay(
        val time: LocalTime,
        val daysOfWeek: Set<java.time.DayOfWeek>,
        val timezone: String = java.time.ZoneId.systemDefault().id
    ) : HomeAutomationTrigger

    data class SunEvent(
        val event: SunEventType,
        val offsetMinutes: Int = 0
    ) : HomeAutomationTrigger

    data class Location(
        val type: LocationTriggerType,
        val latitude: Double,
        val longitude: Double,
        val radiusMeters: Int
    ) : HomeAutomationTrigger

    data class SensorThreshold(
        val deviceId: String,
        val capability: DeviceCapability,
        val operator: StateOperator,
        val threshold: Double
    ) : HomeAutomationTrigger
}

enum class StateOperator {
    EQUALS,
    NOT_EQUALS,
    GREATER_THAN,
    LESS_THAN,
    GREATER_THAN_OR_EQUAL,
    LESS_THAN_OR_EQUAL,
    CHANGED_TO,
    CHANGED_FROM
}

enum class SunEventType {
    SUNRISE,
    SUNSET,
    CIVIL_DAWN,
    CIVIL_DUSK,
    NAUTICAL_DAWN,
    NAUTICAL_DUSK,
    ASTRONOMICAL_DAWN,
    ASTRONOMICAL_DUSK
}

enum class LocationTriggerType {
    ENTER,
    EXIT
}

sealed interface AutomationCondition {
    data class DeviceState(
        val deviceId: String,
        val capability: DeviceCapability,
        val operator: StateOperator,
        val value: Any
    ) : AutomationCondition

    data class TimeWindow(
        val startTime: LocalTime,
        val endTime: LocalTime,
        val daysOfWeek: Set<java.time.DayOfWeek>
    ) : AutomationCondition

    data class Mode(
        val modeId: String
    ) : AutomationCondition

    data class And(val conditions: List<AutomationCondition>) : AutomationCondition
    data class Or(val conditions: List<AutomationCondition>) : AutomationCondition
    data class Not(val condition: AutomationCondition) : AutomationCondition
}

sealed interface HomeAutomationAction {
    data class DeviceCommand(
        val deviceId: String,
        val capability: DeviceCapability,
        val value: Any,
        val delayMs: Long = 0
    ) : HomeAutomationAction

    data class SceneActivation(
        val sceneId: String
    ) : HomeAutomationAction

    data class Notification(
        val title: String,
        val message: String,
        val priority: NotificationPriority = NotificationPriority.DEFAULT
    ) : HomeAutomationAction

    data class Delay(
        val durationMs: Long
    ) : HomeAutomationAction

    data class SetMode(
        val modeId: String
    ) : HomeAutomationAction
}

enum class ExecutionMode {
    SEQUENTIAL,
    PARALLEL
}

enum class NotificationPriority {
    LOW,
    DEFAULT,
    HIGH,
    URGENT
}

/**
 * Energy monitoring
 */
@Entity(tableName = "EnergyReading")
data class EnergyReading(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val deviceId: String,
    val timestamp: Instant,
    val powerWatts: Double,
    val energyKwh: Double,
    val voltageVolts: Double? = null,
    val currentAmps: Double? = null
)

data class EnergySummary(
    val period: EnergyPeriod,
    val totalEnergyKwh: Double,
    val totalCost: Double,
    val byDevice: Map<String, Double>,
    val byRoom: Map<String, Double>,
    val peakPowerWatts: Double,
    val averagePowerWatts: Double
)

enum class EnergyPeriod {
    HOURLY,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

/**
 * Home mode (e.g., Home, Away, Night, Vacation)
 */
@Entity(tableName = "HomeMode")
data class HomeMode(

    @PrimaryKey

    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val icon: String = "🏠",
    val color: Int = 0xFF4285F4.toInt(),
    val deviceStates: List<SceneDeviceState> = emptyList(),
    val automationsEnabled: List<String> = emptyList(),
    val automationsDisabled: List<String> = emptyList()
)

/**
 * Matter/Thread network info
 */
@Entity(tableName = "MatterNetwork")
data class MatterNetwork(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val fabricId: String,
    val vendorId: Int,
    val productId: Int,
    val nodeId: String,
    val commissioned: Boolean = false,
    val devices: List<String> = emptyList()
)
/**
 * Daily schedule combining calendar events, focus blocks, and tasks
 */
data class DailySchedule(
    val date: java.time.Instant,
    val events: List<CalendarEvent> = emptyList(),
    val focusBlocks: List<FocusBlock> = emptyList(),
    val tasks: List<ScheduledTask> = emptyList(),
    val energyProfile: List<HourlyEnergy> = emptyList()
)

/**
 * A task/todo item
 */
data class Task(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val completed: Boolean = false,
    val dueDate: java.time.Instant? = null,
    val priority: Int = 0,
    val createdAt: java.time.Instant = java.time.Instant.now()
)
