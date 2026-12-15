package com.lifeos.feature.travel.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.feature.travel.engine.TravelEngine
import com.lifeos.domain.model.Trip
import com.lifeos.domain.model.ItineraryItem
import com.lifeos.domain.model.PackingList
import com.lifeos.domain.model.Expense
import com.lifeos.domain.model.TravelDocument
import com.lifeos.domain.model.TravelCompanion
import com.lifeos.domain.model.ItineraryType
import com.lifeos.domain.model.PackingCategory
import com.lifeos.domain.model.ExpenseCategory
import com.lifeos.domain.model.DocumentType
import com.lifeos.domain.model.CompanionRole
import java.time.LocalDate
import java.time.ZonedDateTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TravelViewModel @Inject constructor(
    application: Application,
    private val engine: TravelEngine
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab = _selectedTab.asStateFlow()

    val trips = engine.trips
    val currentTrip = engine.currentTrip
    val itinerary = engine.itinerary
    val packingLists = engine.packingLists
    val expenses = engine.expenses
    val documents = engine.documents
    val companions = engine.companions

    sealed interface UiEvent {
        data class SelectTab(val index: Int) : UiEvent
        data class SelectTrip(val tripId: String?) : UiEvent
        data class CreateTrip(val trip: Trip) : UiEvent
        data class UpdateTrip(val trip: Trip) : UiEvent
        data class DeleteTrip(val tripId: String) : UiEvent
        data class AddItineraryItem(val item: ItineraryItem) : UiEvent
        data class UpdateItineraryItem(val item: ItineraryItem) : UiEvent
        data class DeleteItineraryItem(val itemId: String) : UiEvent
        data class CreatePackingList(val list: PackingList) : UiEvent
        data class AddPackingItem(val listId: String, val item: com.lifeos.domain.model.PackingItem) : UiEvent
        data class TogglePackingItem(val listId: String, val itemId: String, val packed: Boolean) : UiEvent
        data class AddExpense(val expense: Expense) : UiEvent
        data class UpdateExpense(val expense: Expense) : UiEvent
        data class DeleteExpense(val expenseId: String) : UiEvent
        data class AddDocument(val doc: TravelDocument) : UiEvent
        data class AddCompanion(val companion: TravelCompanion) : UiEvent
        data object Refresh : UiEvent
    }

    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.SelectTab -> {
                _selectedTab.value = event.index
            }
            is UiEvent.SelectTrip -> {
                viewModelScope.launch {
                    engine.setCurrentTrip(event.tripId)
                }
            }
            is UiEvent.CreateTrip -> {
                viewModelScope.launch {
                    engine.createTrip(event.trip)
                }
            }
            is UiEvent.UpdateTrip -> {
                viewModelScope.launch {
                    engine.updateTrip(event.trip)
                }
            }
            is UiEvent.DeleteTrip -> {
                viewModelScope.launch {
                    engine.deleteTrip(event.tripId)
                }
            }
            is UiEvent.AddItineraryItem -> {
                viewModelScope.launch {
                    engine.addItineraryItem(event.item)
                }
            }
            is UiEvent.UpdateItineraryItem -> {
                viewModelScope.launch {
                    engine.updateItineraryItem(event.item)
                }
            }
            is UiEvent.DeleteItineraryItem -> {
                viewModelScope.launch {
                    engine.deleteItineraryItem(event.itemId)
                }
            }
            is UiEvent.CreatePackingList -> {
                viewModelScope.launch {
                    engine.createPackingList(event.list)
                }
            }
            is UiEvent.AddPackingItem -> {
                viewModelScope.launch {
                    engine.addPackingItem(event.listId, event.item)
                }
            }
            is UiEvent.TogglePackingItem -> {
                viewModelScope.launch {
                    engine.togglePackingItem(event.listId, event.itemId, event.packed)
                }
            }
            is UiEvent.AddExpense -> {
                viewModelScope.launch {
                    engine.addExpense(event.expense)
                }
            }
            is UiEvent.UpdateExpense -> {
                viewModelScope.launch {
                    engine.updateExpense(event.expense)
                }
            }
            is UiEvent.DeleteExpense -> {
                viewModelScope.launch {
                    engine.deleteExpense(event.expenseId)
                }
            }
            is UiEvent.AddDocument -> {
                viewModelScope.launch {
                    engine.addDocument(event.doc)
                }
            }
            is UiEvent.AddCompanion -> {
                viewModelScope.launch {
                    // Would add companion
                }
            }
            is UiEvent.Refresh -> {
                // Trigger reload
            }
        }
    }
}