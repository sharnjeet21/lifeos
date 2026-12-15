package com.lifeos.feature.finance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.common.Result
import com.lifeos.data.dao.FinanceTransactionDao
import com.lifeos.domain.model.Budget
import com.lifeos.domain.model.FinanceTransaction
import com.lifeos.feature.finance.engine.FinanceEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val engine: FinanceEngine
) : ViewModel() {

    val transactions: StateFlow<List<FinanceTransaction>> = engine.getRecentTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _budgets = MutableStateFlow<List<Budget>>(emptyList())
    val budgets: StateFlow<List<Budget>> = _budgets

    private val _monthlyIncome = MutableStateFlow(0.0)
    val monthlyIncome: StateFlow<Double> = _monthlyIncome

    private val _monthlyExpense = MutableStateFlow(0.0)
    val monthlyExpense: StateFlow<Double> = _monthlyExpense

    private val _categorySpending = MutableStateFlow<Map<String, Double>>(emptyMap())
    val categorySpending: StateFlow<Map<String, Double>> = _categorySpending

    private var currentStart: Instant = monthStart()
    private var currentEnd: Instant = monthEnd()

    init {
        loadBudgets()
        loadMonthlyTotals()
        loadCategorySpending()
    }

    fun onEvent(event: UiEvent) {
        viewModelScope.launch {
            when (event) {
                is UiEvent.AddTransaction -> {
                    val result = engine.addTransaction(event.txn)
                    if (result is Result.Success) {
                        loadMonthlyTotals()
                    }
                }
                is UiEvent.UpdateTransaction -> {
                    val result = engine.updateTransaction(event.txn)
                    if (result is Result.Success) {
                        loadMonthlyTotals()
                    }
                }
                is UiEvent.DeleteTransaction -> {
                    val result = engine.deleteTransaction(event.id)
                    if (result is Result.Success) {
                        loadMonthlyTotals()
                    }
                }
                is UiEvent.Refresh -> {
                    loadMonthlyTotals()
                    loadBudgets()
                }
                is UiEvent.SelectMonth -> {
                    currentStart = event.start
                    currentEnd = event.end
                    loadMonthlyTotals()
                }
            }
        }
    }

    private fun loadMonthlyTotals() {
        viewModelScope.launch {
            val result = engine.getMonthlyTotals(currentStart, currentEnd)
            if (result is Result.Success) {
                _monthlyIncome.value = result.value.income
                _monthlyExpense.value = result.value.expense
            }
        }
    }

    private fun loadBudgets() {
        viewModelScope.launch {
            val result = engine.getBudgets()
            if (result is Result.Success) {
                _budgets.value = result.value
            }
        }
    }

    private fun loadCategorySpending() {
        viewModelScope.launch {
            val result = engine.getExpensesByCategory(currentStart, currentEnd)
            if (result is Result.Success) {
                val map = result.value.associate { it.category to it.total }.toMutableMap()
                _categorySpending.value = map
            }
        }
    }

    private fun monthStart(): Instant =
        Instant.now().atZone(ZoneId.systemDefault())
            .toLocalDate()
            .withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()

    private fun monthEnd(): Instant =
        ZonedDateTime.now(ZoneId.systemDefault())
            .toLocalDate()
            .withDayOfMonth(1)
            .plusMonths(1)
            .atStartOfDay(ZoneId.systemDefault())
            .minusSeconds(1)
            .toInstant()

    sealed interface UiEvent {
        data class AddTransaction(val txn: FinanceTransaction) : UiEvent
        data class UpdateTransaction(val txn: FinanceTransaction) : UiEvent
        data class DeleteTransaction(val id: Long) : UiEvent
        object Refresh : UiEvent
        data class SelectMonth(val start: Instant, val end: Instant) : UiEvent
    }
}