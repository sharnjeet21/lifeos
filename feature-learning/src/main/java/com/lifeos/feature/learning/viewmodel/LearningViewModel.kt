package com.lifeos.feature.learning.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.feature.learning.engine.LearningEngine
import com.lifeos.domain.model.Deck
import com.lifeos.domain.model.Flashcard
import com.lifeos.domain.model.ReviewResult
import com.lifeos.domain.model.Rating
import com.lifeos.domain.model.SkillTree
import com.lifeos.domain.model.SkillNode
import com.lifeos.domain.model.NodeStatus
import java.time.LocalDate
import java.time.Instant
import com.lifeos.domain.model.AnkiImportData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LearningViewModel @Inject constructor(
    application: Application,
    private val engine: LearningEngine
) : ViewModel() {

    private val _selectedDeckId = MutableStateFlow<String?>(null)
    val selectedDeckId = _selectedDeckId.asStateFlow()

    private val _currentCard = MutableStateFlow<Flashcard?>(null)
    val currentCard = _currentCard.asStateFlow()

    private val _showAnswer = MutableStateFlow(false)
    val showAnswer = _showAnswer.asStateFlow()

    private val _sessionActive = MutableStateFlow(false)
    val sessionActive = _sessionActive.asStateFlow()

    val decks = engine.decks
    val dueCounts = engine.dueCounts
    val currentSession = engine.currentSession
    val stats = engine.stats

    sealed interface UiEvent {
        data class SelectDeck(val deckId: String?) : UiEvent
        data class CreateDeck(val deck: Deck) : UiEvent
        data class UpdateDeck(val deck: Deck) : UiEvent
        data class DeleteDeck(val deckId: String) : UiEvent
        data class AddCard(val card: Flashcard) : UiEvent
        data class UpdateCard(val card: Flashcard) : UiEvent
        data class DeleteCard(val cardId: String) : UiEvent
        data class ReviewCard(val cardId: String, val rating: Rating, val timeTakenMs: Long) : UiEvent
        object ShowAnswer : UiEvent
        object NextCard : UiEvent
        data class StartSession(val deckId: String) : UiEvent
        object EndSession : UiEvent
        data class CreateSkillTree(val tree: SkillTree) : UiEvent
        data class CompleteNode(val nodeId: String) : UiEvent
        data class ImportAnki(val data: AnkiImportData) : UiEvent
        object Refresh : UiEvent
    }

    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.SelectDeck -> {
                _selectedDeckId.value = event.deckId
                _currentCard.value = null
                _showAnswer.value = false
            }
            is UiEvent.CreateDeck -> {
                viewModelScope.launch {
                    engine.createDeck(event.deck)
                }
            }
            is UiEvent.UpdateDeck -> {
                viewModelScope.launch {
                    engine.updateDeck(event.deck)
                }
            }
            is UiEvent.DeleteDeck -> {
                viewModelScope.launch {
                    engine.deleteDeck(event.deckId)
                }
            }
            is UiEvent.AddCard -> {
                viewModelScope.launch {
                    engine.addCard(event.card)
                }
            }
            is UiEvent.UpdateCard -> {
                viewModelScope.launch {
                    engine.updateCard(event.card)
                }
            }
            is UiEvent.DeleteCard -> {
                viewModelScope.launch {
                    engine.deleteCard(event.cardId)
                }
            }
            is UiEvent.ReviewCard -> {
                viewModelScope.launch {
                    val updated = engine.processReview(event.cardId, event.rating, event.timeTakenMs)
                    _currentCard.value = updated
                    _showAnswer.value = false
                    loadNextCard()
                }
            }
            is UiEvent.ShowAnswer -> {
                _showAnswer.value = true
            }
            is UiEvent.NextCard -> {
                loadNextCard()
            }
            is UiEvent.StartSession -> {
                viewModelScope.launch {
                    val session = engine.startSession(event.deckId)
                    _sessionActive.value = true
                    loadNextCard()
                }
            }
            is UiEvent.EndSession -> {
                viewModelScope.launch {
                    val session = engine.currentSession.value
                    session?.let { engine.endSession(it) }
                    _sessionActive.value = false
                    _currentCard.value = null
                }
            }
            is UiEvent.CreateSkillTree -> {
                viewModelScope.launch {
                    engine.createSkillTree(event.tree)
                }
            }
            is UiEvent.CompleteNode -> {
                viewModelScope.launch {
                    engine.completeNode(event.nodeId)
                }
            }
            is UiEvent.ImportAnki -> {
                viewModelScope.launch {
                    engine.importAnki(event.data)
                }
            }
            is UiEvent.Refresh -> {
                // Trigger reload
            }
        }
    }

    private fun loadNextCard() {
        _selectedDeckId.value?.let { deckId ->
            viewModelScope.launch {
                val due = engine.getDueCards(deckId, 1)
                if (due.isNotEmpty()) {
                    _currentCard.value = due.first()
                } else {
                    val newCards = engine.getNewCards(deckId, 1)
                    if (newCards.isNotEmpty()) {
                        _currentCard.value = newCards.first()
                    } else {
                        val learning = engine.getLearningCards(deckId, 1)
                        if (learning.isNotEmpty()) {
                            _currentCard.value = learning.first()
                        }
                    }
                }
                _showAnswer.value = false
            }
        }
    }
}