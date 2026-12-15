package com.lifeos.feature.social.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.feature.social.engine.SocialEngine
import com.lifeos.domain.model.Contact
import com.lifeos.domain.model.Interaction
import com.lifeos.domain.model.SpecialDate
import com.lifeos.domain.model.SocialInsight
import com.lifeos.domain.model.ContactGroup
import com.lifeos.domain.model.InteractionType
import com.lifeos.domain.model.InteractionDirection
import com.lifeos.domain.model.InteractionMood
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SocialViewModel @Inject constructor(
    application: Application,
    private val engine: SocialEngine
) : ViewModel() {

    private val _selectedContactId = MutableStateFlow<String?>(null)
    val selectedContactId = _selectedContactId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _interactionsForSelectedContact = MutableStateFlow<List<Interaction>>(emptyList())
    val interactionsForSelectedContact = _interactionsForSelectedContact.asStateFlow()

    private val _filterTier = MutableStateFlow<com.lifeos.domain.model.RelationshipTier?>(null)
    val filterTier = _filterTier.asStateFlow()

    val contacts = engine.contacts
    val favorites = engine.favorites
    val insights = engine.insights
    val upcomingDates = engine.upcomingDates

    sealed interface UiEvent {
        data class SelectContact(val contactId: String?) : UiEvent
        data class SearchContacts(val query: String) : UiEvent
        data class FilterByTier(val tier: com.lifeos.domain.model.RelationshipTier?) : UiEvent
        data class CreateContact(val contact: Contact) : UiEvent
        data class UpdateContact(val contact: Contact) : UiEvent
        data class DeleteContact(val contactId: String) : UiEvent
        data class ToggleFavorite(val contactId: String) : UiEvent
        data class LogInteraction(val interaction: Interaction) : UiEvent
        object SyncContacts : UiEvent
        data class AddSpecialDate(val date: SpecialDate) : UiEvent
        data class DismissInsight(val insightId: String) : UiEvent
        data class CreateGroup(val group: ContactGroup) : UiEvent
        object Refresh : UiEvent
    }

    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.SelectContact -> {
                _selectedContactId.value = event.contactId
                viewModelScope.launch {
                    _interactionsForSelectedContact.value =
                        getInteractionsForSelectedContact()
                }
            }
            is UiEvent.SearchContacts -> {
                _searchQuery.value = event.query
            }
            is UiEvent.FilterByTier -> {
                _filterTier.value = event.tier
            }
            is UiEvent.CreateContact -> {
                viewModelScope.launch {
                    engine.createContact(event.contact)
                }
            }
            is UiEvent.UpdateContact -> {
                viewModelScope.launch {
                    engine.updateContact(event.contact)
                }
            }
            is UiEvent.DeleteContact -> {
                viewModelScope.launch {
                    engine.deleteContact(event.contactId)
                }
            }
            is UiEvent.ToggleFavorite -> {
                viewModelScope.launch {
                    val contact = engine.contacts.value.find { it.id == event.contactId }
                    contact?.let {
                        engine.updateContact(it.copy(favorite = !it.favorite))
                    }
                }
            }
            is UiEvent.LogInteraction -> {
                viewModelScope.launch {
                    engine.logInteraction(event.interaction)
                }
            }
            is UiEvent.SyncContacts -> {
                viewModelScope.launch {
                    engine.syncContactsFromDevice()
                }
            }
            is UiEvent.AddSpecialDate -> {
                viewModelScope.launch {
                    engine.addSpecialDate(event.date)
                }
            }
            is UiEvent.DismissInsight -> {
                viewModelScope.launch {
                    val insight = engine.insights.value.find { it.id == event.insightId }
                    insight?.let {
                        engine.deleteInsight(it)
                        engine.generateInsights()
                    }
                }
            }
            is UiEvent.CreateGroup -> {
                viewModelScope.launch {
                    engine.createGroup(event.group)
                }
            }
            is UiEvent.Refresh -> {
                // Trigger reload
            }
        }
    }

    fun getFilteredContacts(): List<Contact> {
        var result = contacts.value

        if (_searchQuery.value.isNotBlank()) {
            result = result.filter { it.displayName.lowercase().contains(_searchQuery.value.lowercase()) }
        }

        _filterTier.value?.let { tier ->
            // Would filter by tier - need score lookup
        }

        return result
    }

    fun getSelectedContact(): Contact? {
        return _selectedContactId.value?.let { contactId -> engine.contacts.value.find { it.id == contactId } }
    }

    suspend fun getInteractionsForSelectedContact(): List<Interaction> {
        val contactId = _selectedContactId.value ?: return emptyList()
        return engine.getRecentInteractions(contactId, 50)
    }
}