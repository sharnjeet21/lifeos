package com.lifeos.feature.home.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.feature.home.engine.HomeEngine
import com.lifeos.domain.model.Device
import com.lifeos.domain.model.Room
import com.lifeos.domain.model.DeviceGroup
import com.lifeos.domain.model.Scene
import com.lifeos.domain.model.Automation
import com.lifeos.domain.model.HomeMode
import com.lifeos.domain.model.MatterNetwork
import com.lifeos.domain.model.DeviceCapability
import com.lifeos.domain.model.DeviceType
import com.lifeos.domain.model.EnergyPeriod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val engine: HomeEngine
) : ViewModel() {

    private val _selectedRoomId = MutableStateFlow<String?>(null)
    val selectedRoomId = _selectedRoomId.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab = _selectedTab.asStateFlow()

    private val _energyPeriod = MutableStateFlow(EnergyPeriod.DAILY)
    val energyPeriod = _energyPeriod.asStateFlow()

    val devices = engine.devices
    val rooms = engine.rooms
    val groups = engine.groups
    val scenes = engine.scenes
    val automations = engine.automations
    val energySummary = engine.energySummary
    val modes = engine.modes
    val matterNetworks = engine.matterNetworks

    sealed interface UiEvent {
        data class SelectRoom(val roomId: String?) : UiEvent
        data class SelectTab(val index: Int) : UiEvent
        data class SelectEnergyPeriod(val period: EnergyPeriod) : UiEvent
        data class AddDevice(val device: Device) : UiEvent
        data class UpdateDevice(val device: Device) : UiEvent
        data class DeleteDevice(val deviceId: String) : UiEvent
        data class TurnOn(val deviceId: String) : UiEvent
        data class TurnOff(val deviceId: String) : UiEvent
        data class SetBrightness(val deviceId: String, val brightness: Int) : UiEvent
        data class SetColorTemperature(val deviceId: String, val kelvin: Int) : UiEvent
        data class SetColor(val deviceId: String, val r: Int, val g: Int, val b: Int) : UiEvent
        data class SetTemperature(val deviceId: String, val celsius: Double) : UiEvent
        data class LockDevice(val deviceId: String) : UiEvent
        data class UnlockDevice(val deviceId: String) : UiEvent
        data class AddRoom(val room: Room) : UiEvent
        data class UpdateRoom(val room: Room) : UiEvent
        data class AddGroup(val group: DeviceGroup) : UiEvent
        data class UpdateGroup(val group: DeviceGroup) : UiEvent
        data class ActivateGroup(val groupId: String) : UiEvent
        data class AddScene(val scene: Scene) : UiEvent
        data class UpdateScene(val scene: Scene) : UiEvent
        data class ActivateScene(val sceneId: String) : UiEvent
        data class AddAutomation(val automation: Automation) : UiEvent
        data class UpdateAutomation(val automation: Automation) : UiEvent
        data class ToggleAutomation(val automationId: String, val enabled: Boolean) : UiEvent
        data class AddMode(val mode: HomeMode) : UiEvent
        data class ActivateMode(val modeId: String) : UiEvent
        data class AddMatterNetwork(val network: MatterNetwork) : UiEvent
        data class CommissionDevice(val networkId: String, val deviceId: String) : UiEvent
        object Refresh : UiEvent
    }

    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.SelectRoom -> {
                _selectedRoomId.value = event.roomId
            }
            is UiEvent.SelectTab -> {
                _selectedTab.value = event.index
            }
            is UiEvent.SelectEnergyPeriod -> {
                _energyPeriod.value = event.period
                viewModelScope.launch {
                    engine.getEnergySummary(event.period)
                }
            }
            is UiEvent.AddDevice -> {
                viewModelScope.launch {
                    engine.addDevice(event.device)
                }
            }
            is UiEvent.UpdateDevice -> {
                viewModelScope.launch {
                    engine.updateDevice(event.device)
                }
            }
            is UiEvent.DeleteDevice -> {
                viewModelScope.launch {
                    engine.deleteDevice(event.deviceId)
                }
            }
            is UiEvent.TurnOn -> {
                viewModelScope.launch {
                    engine.turnOn(event.deviceId)
                }
            }
            is UiEvent.TurnOff -> {
                viewModelScope.launch {
                    engine.turnOff(event.deviceId)
                }
            }
            is UiEvent.SetBrightness -> {
                viewModelScope.launch {
                    engine.setBrightness(event.deviceId, event.brightness)
                }
            }
            is UiEvent.SetColorTemperature -> {
                viewModelScope.launch {
                    engine.setColorTemperature(event.deviceId, event.kelvin)
                }
            }
            is UiEvent.SetColor -> {
                viewModelScope.launch {
                    engine.setColor(event.deviceId, event.r, event.g, event.b)
                }
            }
            is UiEvent.SetTemperature -> {
                viewModelScope.launch {
                    engine.setTemperature(event.deviceId, event.celsius)
                }
            }
            is UiEvent.LockDevice -> {
                viewModelScope.launch {
                    engine.lockDevice(event.deviceId)
                }
            }
            is UiEvent.UnlockDevice -> {
                viewModelScope.launch {
                    engine.unlockDevice(event.deviceId)
                }
            }
            is UiEvent.AddRoom -> {
                viewModelScope.launch {
                    engine.addRoom(event.room)
                }
            }
            is UiEvent.UpdateRoom -> {
                viewModelScope.launch {
                    engine.updateRoom(event.room)
                }
            }
            is UiEvent.AddGroup -> {
                viewModelScope.launch {
                    engine.addGroup(event.group)
                }
            }
            is UiEvent.UpdateGroup -> {
                viewModelScope.launch {
                    engine.updateGroup(event.group)
                }
            }
            is UiEvent.ActivateGroup -> {
                viewModelScope.launch {
                    engine.activateGroup(event.groupId)
                }
            }
            is UiEvent.AddScene -> {
                viewModelScope.launch {
                    engine.addScene(event.scene)
                }
            }
            is UiEvent.UpdateScene -> {
                viewModelScope.launch {
                    engine.updateScene(event.scene)
                }
            }
            is UiEvent.ActivateScene -> {
                viewModelScope.launch {
                    engine.activateScene(event.sceneId)
                }
            }
            is UiEvent.AddAutomation -> {
                viewModelScope.launch {
                    engine.addAutomation(event.automation)
                }
            }
            is UiEvent.UpdateAutomation -> {
                viewModelScope.launch {
                    engine.updateAutomation(event.automation)
                }
            }
            is UiEvent.ToggleAutomation -> {
                viewModelScope.launch {
                    engine.toggleAutomation(event.automationId, event.enabled)
                }
            }
            is UiEvent.AddMode -> {
                viewModelScope.launch {
                    engine.addMode(event.mode)
                }
            }
            is UiEvent.ActivateMode -> {
                viewModelScope.launch {
                    engine.activateMode(event.modeId)
                }
            }
            is UiEvent.AddMatterNetwork -> {
                viewModelScope.launch {
                    engine.addMatterNetwork(event.network)
                }
            }
            is UiEvent.CommissionDevice -> {
                viewModelScope.launch {
                    engine.commissionDevice(event.networkId, event.deviceId)
                }
            }
            is UiEvent.Refresh -> {
                // Trigger reload
            }
        }
    }

    fun getDevicesForSelectedRoom(): List<Device> {
        return _selectedRoomId.value?.let { roomId -> engine.devices.value.filter { it.roomId == roomId } } ?: engine.devices.value
    }

    fun getFavorites(): List<Device> {
        return engine.devices.value.filter { it.favorite }
    }

    fun getDevicesByType(type: DeviceType): List<Device> {
        return engine.devices.value.filter { it.type == type }
    }
}