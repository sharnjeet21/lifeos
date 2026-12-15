package com.lifeos.feature.home.engine

import android.content.Context
import com.lifeos.data.dao.DeviceDao
import com.lifeos.data.dao.RoomDao
import com.lifeos.data.dao.DeviceGroupDao
import com.lifeos.data.dao.SceneDao
import com.lifeos.data.dao.AutomationDao
import com.lifeos.data.dao.EnergyReadingDao
import com.lifeos.data.dao.HomeModeDao
import com.lifeos.data.dao.MatterNetworkDao
import com.lifeos.domain.model.Device
import com.lifeos.domain.model.Room
import com.lifeos.domain.model.DeviceGroup
import com.lifeos.domain.model.Scene
import com.lifeos.domain.model.Automation
import com.lifeos.domain.model.EnergyReading
import com.lifeos.domain.model.HomeMode
import com.lifeos.domain.model.MatterNetwork
import java.time.Instant
import com.lifeos.domain.model.DeviceCapability
import com.lifeos.domain.model.DeviceState
import com.lifeos.domain.model.EnergyPeriod
import com.lifeos.domain.model.EnergySummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.SupervisorJob
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeEngine @Inject constructor(
    private val context: Context,
    private val deviceDao: DeviceDao,
    private val roomDao: RoomDao,
    private val groupDao: DeviceGroupDao,
    private val sceneDao: SceneDao,
    private val automationDao: AutomationDao,
    private val energyDao: EnergyReadingDao,
    private val modeDao: HomeModeDao,
    private val matterDao: MatterNetworkDao
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // State
    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices = _devices.asStateFlow()

    private val _rooms = MutableStateFlow<List<Room>>(emptyList())
    val rooms = _rooms.asStateFlow()

    private val _groups = MutableStateFlow<List<DeviceGroup>>(emptyList())
    val groups = _groups.asStateFlow()

    private val _scenes = MutableStateFlow<List<Scene>>(emptyList())
    val scenes = _scenes.asStateFlow()

    private val _automations = MutableStateFlow<List<Automation>>(emptyList())
    val automations = _automations.asStateFlow()

    private val _energySummary = MutableStateFlow<EnergySummary?>(null)
    val energySummary = _energySummary.asStateFlow()

    private val _modes = MutableStateFlow<List<HomeMode>>(emptyList())
    val modes = _modes.asStateFlow()

    private val _matterNetworks = MutableStateFlow<List<MatterNetwork>>(emptyList())
    val matterNetworks = _matterNetworks.asStateFlow()

    init {
        loadAll()
    }

    private fun loadAll() {
        scope.launch {
            _devices.value = deviceDao.observeAll().first()
            _rooms.value = roomDao.observeAll().first()
            _groups.value = groupDao.observeAll().first()
            _scenes.value = sceneDao.observeAll().first()
            _automations.value = automationDao.observeAll().first()
            _modes.value = modeDao.observeAll().first()
            _matterNetworks.value = matterDao.observeAll().first()
        }
    }

    // Device operations
    suspend fun addDevice(device: Device): Device {
        deviceDao.insert(device)
        _devices.value = deviceDao.observeAll().first()
        return device
    }

    suspend fun updateDevice(device: Device): Device {
        deviceDao.update(device)
        _devices.value = deviceDao.observeAll().first()
        return device
    }

    suspend fun deleteDevice(deviceId: String) {
        val device = deviceDao.getById(deviceId)
        device?.let { deviceDao.delete(it) }
        _devices.value = deviceDao.observeAll().first()
    }

    suspend fun setDeviceState(deviceId: String, capability: DeviceCapability, value: Any) {
        val device = deviceDao.getById(deviceId)
        device?.let {
            val newAttributes = it.attributes.mapValues { (_, v) -> v.toString() }.toMutableMap()
            newAttributes[capability.name] = value.toString()
            deviceDao.updateAttributes(deviceId, newAttributes)
            _devices.value = deviceDao.observeAll().first()
        }
    }

    suspend fun turnOn(deviceId: String) {
        setDeviceState(deviceId, DeviceCapability.ON_OFF, true)
    }

    suspend fun turnOff(deviceId: String) {
        setDeviceState(deviceId, DeviceCapability.ON_OFF, false)
    }

    suspend fun setBrightness(deviceId: String, brightness: Int) {
        setDeviceState(deviceId, DeviceCapability.BRIGHTNESS, brightness.coerceIn(0, 100))
    }

    suspend fun setColorTemperature(deviceId: String, kelvin: Int) {
        setDeviceState(deviceId, DeviceCapability.COLOR_TEMPERATURE, kelvin.coerceIn(2000, 6500))
    }

    suspend fun setColor(deviceId: String, r: Int, g: Int, b: Int) {
        setDeviceState(deviceId, DeviceCapability.COLOR_RGB, mapOf("r" to r, "g" to g, "b" to b))
    }

    suspend fun setTemperature(deviceId: String, celsius: Double) {
        setDeviceState(deviceId, DeviceCapability.TEMPERATURE_SETPOINT, celsius)
    }

    suspend fun lockDevice(deviceId: String) {
        setDeviceState(deviceId, DeviceCapability.LOCK_UNLOCK, true)
    }

    suspend fun unlockDevice(deviceId: String) {
        setDeviceState(deviceId, DeviceCapability.LOCK_UNLOCK, false)
    }

    // Room operations
    suspend fun addRoom(room: Room): Room {
        roomDao.insert(room)
        _rooms.value = roomDao.observeAll().first()
        return room
    }

    suspend fun updateRoom(room: Room): Room {
        roomDao.update(room)
        _rooms.value = roomDao.observeAll().first()
        return room
    }

    // Group operations
    suspend fun addGroup(group: DeviceGroup): DeviceGroup {
        groupDao.insert(group)
        _groups.value = groupDao.observeAll().first()
        return group
    }

    suspend fun updateGroup(group: DeviceGroup): DeviceGroup {
        groupDao.update(group)
        _groups.value = groupDao.observeAll().first()
        return group
    }

    suspend fun activateGroup(groupId: String) {
        val group = groupDao.getById(groupId)
        group?.let {
            for (deviceId in it.deviceIds) {
                turnOn(deviceId)
            }
        }
    }

    // Scene operations
    suspend fun addScene(scene: Scene): Scene {
        sceneDao.insert(scene)
        _scenes.value = sceneDao.observeAll().first()
        return scene
    }

    suspend fun updateScene(scene: Scene): Scene {
        sceneDao.update(scene)
        _scenes.value = sceneDao.observeAll().first()
        return scene
    }

    suspend fun activateScene(sceneId: String) {
        val scene = sceneDao.getById(sceneId)
        scene?.let {
            for (deviceState in it.deviceStates) {
                for ((capability, value) in deviceState.targetState) {
                    try {
                        val cap = DeviceCapability.valueOf(capability)
                        setDeviceState(deviceState.deviceId, cap, value)
                    } catch (e: Exception) {
                        // Invalid capability
                    }
                }
            }
        }
    }

    // Automation operations
    suspend fun addAutomation(automation: Automation): Automation {
        automationDao.insert(automation)
        _automations.value = automationDao.observeAll().first()
        return automation
    }

    suspend fun updateAutomation(automation: Automation): Automation {
        automationDao.update(automation)
        _automations.value = automationDao.observeAll().first()
        return automation
    }

    suspend fun toggleAutomation(automationId: String, enabled: Boolean) {
        val automation = automationDao.getById(automationId)
        automation?.let {
            automationDao.update(it.copy(enabled = enabled))
            _automations.value = automationDao.observeAll().first()
        }
    }

    suspend fun recordAutomationTrigger(automationId: String) {
        automationDao.recordTrigger(automationId, Instant.now())
        _automations.value = automationDao.observeAll().first()
    }

    // Energy monitoring
    suspend fun recordEnergyReading(reading: EnergyReading) {
        energyDao.insert(reading)
    }

    suspend fun getEnergySummary(period: EnergyPeriod): EnergySummary {
        val now = Instant.now()
        val (start, end) = when (period) {
            EnergyPeriod.HOURLY -> now.minusSeconds(3600) to now
            EnergyPeriod.DAILY -> now.minusSeconds(24 * 3600) to now
            EnergyPeriod.WEEKLY -> now.minusSeconds(7 * 24 * 3600) to now
            EnergyPeriod.MONTHLY -> now.minusSeconds(30 * 24 * 3600) to now
            EnergyPeriod.YEARLY -> now.minusSeconds(365 * 24 * 3600) to now
        }

        val totalEnergy = energyDao.getTotalEnergyInRange(start, end) ?: 0.0
        val byDevice = energyDao.getEnergyByDeviceInRange(start, end).associate { it.deviceId to it.total }
        val byRoom = calculateEnergyByRoom(byDevice)

        val readings = energyDao.getInRange(start, end)
        val peakPower = readings.maxByOrNull { it.powerWatts }?.powerWatts ?: 0.0
        val avgPower = if (readings.isNotEmpty()) readings.map { it.powerWatts }.average() else 0.0

        val summary = EnergySummary(
            period = period,
            totalEnergyKwh = totalEnergy,
            totalCost = totalEnergy * 0.15, // $0.15/kWh default
            byDevice = byDevice,
            byRoom = byRoom,
            peakPowerWatts = peakPower,
            averagePowerWatts = avgPower
        )

        _energySummary.value = summary
        return summary
    }

    private fun calculateEnergyByRoom(byDevice: Map<String, Double>): Map<String, Double> {
        val result = mutableMapOf<String, Double>()
        for (device in _devices.value) {
            byDevice[device.id]?.let { energy ->
                val roomName = _rooms.value.find { it.id == device.roomId }?.name ?: "Unknown"
                result[roomName] = result.getOrDefault(roomName, 0.0) + energy
            }
        }
        return result
    }

    // Home modes
    suspend fun addMode(mode: HomeMode): HomeMode {
        modeDao.insert(mode)
        _modes.value = modeDao.observeAll().first()
        return mode
    }

    suspend fun activateMode(modeId: String) {
        val mode = modeDao.getById(modeId)
        mode?.let {
            for (deviceState in it.deviceStates) {
                for ((capability, value) in deviceState.targetState) {
                    try {
                        val cap = DeviceCapability.valueOf(capability)
                        setDeviceState(deviceState.deviceId, cap, value)
                    } catch (e: Exception) {
                        // Invalid capability
                    }
                }
            }
            // Enable/disable automations
            for (autoId in it.automationsEnabled) {
                toggleAutomation(autoId, true)
            }
            for (autoId in it.automationsDisabled) {
                toggleAutomation(autoId, false)
            }
        }
    }

    // Matter
    suspend fun addMatterNetwork(network: MatterNetwork): MatterNetwork {
        matterDao.insert(network)
        _matterNetworks.value = matterDao.observeAll().first()
        return network
    }

    suspend fun commissionDevice(networkId: String, deviceId: String) {
        val network = matterDao.getByFabricId(networkId)
        network?.let {
            val updated = it.copy(
                devices = it.devices + deviceId,
                commissioned = true
            )
            matterDao.update(updated)
            _matterNetworks.value = matterDao.observeAll().first()
        }
    }

}