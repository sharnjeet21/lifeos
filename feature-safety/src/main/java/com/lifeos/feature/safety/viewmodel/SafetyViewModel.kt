package com.lifeos.feature.safety.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.data.repository.ContactsRepository
import com.lifeos.domain.model.EmergencyInfo
import com.lifeos.domain.model.SafetyContact
import com.lifeos.domain.model.SOSConfiguration
import com.lifeos.domain.model.SOSTriggerMethod
import com.lifeos.domain.model.SafetyEvent
import com.lifeos.domain.model.SafetyEventType
import com.lifeos.domain.repository.SafetyRepository
import com.lifeos.feature.safety.sos.SosManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.Instant

@HiltViewModel
class SafetyViewModel @Inject constructor(
    private val manager: SosManager,
    private val repository: SafetyRepository,
    private val contactsRepository: ContactsRepository
) : ViewModel() {

    val sosState: StateFlow<SosManager.SosState> = manager.sosState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SosManager.SosState.IDLE)

    val countdownSeconds: StateFlow<Int> = manager.countdownSeconds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _contacts = MutableStateFlow<List<SafetyContact>>(emptyList())
    val contacts: StateFlow<List<SafetyContact>> = _contacts

    private val _events = MutableStateFlow<List<SafetyEvent>>(emptyList())
    val safetyEvents: StateFlow<List<SafetyEvent>> = _events

    private val _config = MutableStateFlow<SOSConfiguration>(manager.getCurrentConfig())
    val sosConfig: StateFlow<SOSConfiguration> = _config

    private val _emergencyInfo = MutableStateFlow<EmergencyInfo>(manager.getEmergencyInfo())
    val emergencyInfo: StateFlow<EmergencyInfo> = _emergencyInfo

    init {
        viewModelScope.launch {
            loadContacts()
            loadEvents()
        }
    }

    fun onEvent(event: UiEvent) {
        viewModelScope.launch {
            when (event) {
                is UiEvent.TriggerSos -> triggerSos(event.method, event.message)
                UiEvent.CancelSos -> manager.cancelSos()
                is UiEvent.AddContact -> addContact(event.contact)
                is UiEvent.DeleteContact -> deleteContact(event.id)
                is UiEvent.LoadEvents -> loadEvents()
                is UiEvent.ImportDeviceContacts -> importDeviceContacts()
            }
        }
    }

    private suspend fun loadContacts() {
        val result = repository.getEmergencyContacts()
        if (result is Result.Success) {
            _contacts.value = result.value
        }
    }

    private suspend fun loadEvents() {
        val result = repository.getSafetyEvents(Instant.EPOCH, Instant.now())
        if (result is Result.Success) {
            _events.value = result.value.sortedByDescending { it.timestamp }
        }
    }

    private suspend fun triggerSos(method: SOSTriggerMethod, message: String?) {
        val result = manager.triggerSos(method, message = message)
        if (result is Result.Failure) {
            // error surfaced via sosState.ERROR
        }
    }

    private suspend fun addContact(contact: SafetyContact) {
        val result = repository.insertEmergencyContact(contact)
        if (result is Result.Success) {
            loadContacts()
        }
    }

    private suspend fun deleteContact(id: Long) {
        val result = repository.deleteEmergencyContact(id)
        if (result is Result.Success) {
            loadContacts()
        }
    }

    private suspend fun importDeviceContacts() {
        val result = contactsRepository.fetchDeviceContacts()
        if (result is Result.Success) {
            val deviceContacts = result.value
            // Convert device contacts to SafetyContact and add them
            for (contact in deviceContacts) {
                if (contact.phones.isNotEmpty()) {
                    val safetyContact = SafetyContact(
                        name = contact.displayName,
                        phoneNumber = contact.phones.first().number,
                        email = contact.emails.firstOrNull()?.address,
                        relationship = "Device Contact"
                    )
                    repository.insertEmergencyContact(safetyContact)
                }
            }
            loadContacts()
        }
    }

    sealed interface UiEvent {
        data class TriggerSos(val method: SOSTriggerMethod, val message: String?) : UiEvent
        object CancelSos : UiEvent
        data class AddContact(val contact: SafetyContact) : UiEvent
        data class DeleteContact(val id: Long) : UiEvent
        object LoadEvents : UiEvent
        object ImportDeviceContacts : UiEvent
    }
}
