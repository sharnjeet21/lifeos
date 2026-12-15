package com.lifeos.feature.nutrition.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.domain.model.FoodItem
import com.lifeos.domain.model.MealEntry
import com.lifeos.domain.model.MealType
import com.lifeos.domain.model.NutritionGoals
import com.lifeos.domain.model.NutritionInsight
import com.lifeos.domain.model.Recipe
import com.lifeos.domain.model.WaterEntry
import com.lifeos.domain.model.DailyNutritionSummary
import java.time.LocalDate
import com.lifeos.feature.nutrition.engine.NutritionEngine
import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NutritionViewModel @Inject constructor(
    private val nutritionEngine: NutritionEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(NutritionUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<NutritionEvent>(Channel.UNLIMITED)
    val events = _events.receiveAsFlow()

    init {
        observeEngine()
    }

    private fun observeEngine() {
        viewModelScope.launch {
            nutritionEngine.isInitialized.collect { initialized ->
                _uiState.value = _uiState.value.copy(isInitialized = initialized)
                if (initialized) {
                    loadDailySummary()
                }
            }
        }

        viewModelScope.launch {
            nutritionEngine.dailySummary.collect { summary ->
                _uiState.value = _uiState.value.copy(dailySummary = summary)
            }
        }

        viewModelScope.launch {
            nutritionEngine.observeGoals().collect { goals ->
                _uiState.value = _uiState.value.copy(goals = goals ?: NutritionGoals())
            }
        }
    }

    sealed interface NutritionEvent {
        data class Navigate(val route: String) : NutritionEvent
        data class ShowToast(val message: String) : NutritionEvent
        data class ShowError(val message: String) : NutritionEvent
        data class OpenMealDetail(val meal: MealEntry) : NutritionEvent
        data class OpenFoodSearch(val mealType: MealType) : NutritionEvent
        object OpenBarcodeScanner : NutritionEvent
        object OpenCamera : NutritionEvent
        object OpenRecipes : NutritionEvent
        object OpenGoals : NutritionEvent
        object OpenInsights : NutritionEvent
    }

    data class NutritionUiState(
        val isInitialized: Boolean = false,
        val isLoading: Boolean = false,
        val dailySummary: DailyNutritionSummary? = null,
        val goals: NutritionGoals = NutritionGoals(),
        val selectedDate: LocalDate = LocalDate.now(),
        val insights: List<NutritionInsight> = emptyList(),
        val searchResults: List<FoodItem> = emptyList(),
        val recentFoods: List<FoodItem> = emptyList(),
        val recipes: List<Recipe> = emptyList()
    )

    sealed interface NutritionUiEvent {
        data class LogFood(val mealType: MealType, val foodItems: List<com.lifeos.domain.model.MealFoodItem>) : NutritionUiEvent
        data class DeleteMeal(val mealId: String) : NutritionUiEvent
        data class AddWater(val amountMl: Int) : NutritionUiEvent
        data class UpdateGoals(val goals: NutritionGoals) : NutritionUiEvent
        data class ChangeDate(val date: LocalDate) : NutritionUiEvent
        object LoadDailySummary : NutritionUiEvent
        object LoadInsights : NutritionUiEvent
        object Refresh : NutritionUiEvent
        data class SearchFood(val query: String) : NutritionUiEvent
        data class OpenMealDetail(val meal: MealEntry) : NutritionUiEvent
        data class OpenFoodSearch(val mealType: MealType) : NutritionUiEvent
        object OpenBarcodeScanner : NutritionUiEvent
        object OpenCamera : NutritionUiEvent
        object OpenRecipes : NutritionUiEvent
        object OpenGoals : NutritionUiEvent
        object OpenInsights : NutritionUiEvent
    }

    fun onEvent(event: NutritionUiEvent) {
        when (event) {
            is NutritionUiEvent.LogFood -> logFood(event.mealType, event.foodItems)
            is NutritionUiEvent.DeleteMeal -> deleteMeal(event.mealId)
            is NutritionUiEvent.AddWater -> addWater(event.amountMl)
            is NutritionUiEvent.UpdateGoals -> updateGoals(event.goals)
            is NutritionUiEvent.ChangeDate -> { _uiState.value = _uiState.value.copy(selectedDate = event.date); loadDailySummary() }
            is NutritionUiEvent.LoadDailySummary -> loadDailySummary()
            is NutritionUiEvent.LoadInsights -> loadInsights()
            is NutritionUiEvent.Refresh -> { loadDailySummary(); loadInsights() }
            is NutritionUiEvent.SearchFood -> searchFood(event.query)
            is NutritionUiEvent.OpenMealDetail -> _events.trySend(NutritionEvent.OpenMealDetail(event.meal))
            is NutritionUiEvent.OpenFoodSearch -> _events.trySend(NutritionEvent.OpenFoodSearch(event.mealType))
            is NutritionUiEvent.OpenBarcodeScanner -> _events.trySend(NutritionEvent.OpenBarcodeScanner)
            is NutritionUiEvent.OpenCamera -> _events.trySend(NutritionEvent.OpenCamera)
            is NutritionUiEvent.OpenRecipes -> _events.trySend(NutritionEvent.OpenRecipes)
            is NutritionUiEvent.OpenGoals -> _events.trySend(NutritionEvent.OpenGoals)
            is NutritionUiEvent.OpenInsights -> _events.trySend(NutritionEvent.OpenInsights)
        }
    }

    private fun loadDailySummary() {
        val date = _uiState.value.selectedDate
        viewModelScope.launch(Dispatchers.IO) {
            val result = nutritionEngine.getMealsForDate(date)
            // Daily summary is updated via StateFlow
        }
    }

    private fun loadInsights() {
        val date = _uiState.value.selectedDate
        viewModelScope.launch(Dispatchers.IO) {
            val result = nutritionEngine.generateInsights(date)
            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(insights = result.value ?: emptyList())
            }
        }
    }

    private fun logFood(mealType: MealType, foodItems: List<com.lifeos.domain.model.MealFoodItem>) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch(Dispatchers.IO) {
            val result = nutritionEngine.logMeal(
                date = _uiState.value.selectedDate,
                mealType = mealType,
                foodItems = foodItems
            )
            _uiState.value = _uiState.value.copy(isLoading = false)
            when (result) {
                is Result.Failure -> {
                    _events.trySend(NutritionEvent.ShowError("Failed to log meal: ${result.exception.message}"))
                }
                is Result.Success -> {
                    _events.trySend(NutritionEvent.ShowToast("Meal logged"))
                }
            }
        }
    }

    private fun deleteMeal(mealId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = nutritionEngine.deleteMeal(mealId)
            when (result) {
                is Result.Failure -> {
                    _events.trySend(NutritionEvent.ShowError("Failed to delete meal: ${result.exception.message}"))
                }
                is Result.Success -> {
                    _events.trySend(NutritionEvent.ShowToast("Meal deleted"))
                }
            }
        }
    }

    private fun addWater(amountMl: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = nutritionEngine.addWater(amountMl)
            when (result) {
                is Result.Failure -> {
                    _events.trySend(NutritionEvent.ShowError("Failed to add water: ${result.exception.message}"))
                }
                is Result.Success -> {
                    _events.trySend(NutritionEvent.ShowToast("Water added"))
                }
            }
        }
    }

    private fun updateGoals(goals: NutritionGoals) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = nutritionEngine.updateGoals(goals)
            when (result) {
                is Result.Failure -> {
                    _events.trySend(NutritionEvent.ShowError("Failed to update goals: ${result.exception.message}"))
                }
                is Result.Success -> {
                    _events.trySend(NutritionEvent.ShowToast("Goals updated"))
                }
            }
        }
    }

    private fun searchFood(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val result = nutritionEngine.searchFoods(query)
            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(searchResults = result.value ?: emptyList())
            }
        }
    }

    suspend fun initialize(): Result<Unit> {
        return nutritionEngine.initialize()
    }

    override fun onCleared() {
        nutritionEngine.shutdown()
        super.onCleared()
    }
}
