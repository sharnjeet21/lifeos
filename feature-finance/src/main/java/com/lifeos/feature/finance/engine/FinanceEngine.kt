package com.lifeos.feature.finance.engine

import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.dao.BudgetDao
import com.lifeos.data.dao.FinanceTransactionDao
import com.lifeos.domain.model.Budget
import com.lifeos.domain.model.FinanceTransaction
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FinanceEngine sits between the Finance UI/ViewModel and the persistence layer.
 *
 * NOTE: An existing [com.lifeos.domain.repository.FinanceRepository] is present in
 * core-data, but it only exposes insert/query for transactions and budgets. It is
 * missing update, delete and monthly total aggregation, which Phase 3 requires
 * (ADD / EDIT / DELETE transactions). This engine builds directly on the DAOs
 * (which already expose update/deleteById and SUM queries) so the feature is
 * self-contained and matches the exact API the UI needs.
 */
@Singleton
class FinanceEngine @Inject constructor(
    private val financeTransactionDao: FinanceTransactionDao,
    private val budgetDao: BudgetDao
) {

    /** Income/expense totals for a date range. */
    data class MonthlyTotals(
        val income: Double,
        val expense: Double
    ) {
        val balance: Double get() = income - expense
    }

    /**
     * Observes the most recent transactions as a Flow so the list updates live
     * after add/edit/delete and survives process death via Room.
     */
    fun getRecentTransactions(limit: Int = 100): Flow<List<FinanceTransaction>> =
        financeTransactionDao.observeRecentTransactions(limit)

    suspend fun addTransaction(transaction: FinanceTransaction): Result<Long> = withIO {
        Result.success(financeTransactionDao.insert(transaction))
    }

    suspend fun updateTransaction(transaction: FinanceTransaction): Result<Int> = withIO {
        Result.success(financeTransactionDao.update(transaction))
    }

    suspend fun deleteTransaction(id: Long): Result<Int> = withIO {
        Result.success(financeTransactionDao.deleteById(id))
    }

    suspend fun getMonthlyTotals(start: Instant, end: Instant): Result<MonthlyTotals> = withIO {
        val startMs = start.toEpochMilli()
        val endMs = end.toEpochMilli()
        val income = financeTransactionDao.getTotalIncome(startMs, endMs) ?: 0.0
        val expense = financeTransactionDao.getTotalExpense(startMs, endMs) ?: 0.0
        Result.success(MonthlyTotals(income = income, expense = expense))
    }

    suspend fun getBudgets(): Result<List<Budget>> = withIO {
        Result.success(budgetDao.getActiveBudgets(Instant.now().toEpochMilli()))
    }

    suspend fun getExpensesByCategory(start: Instant, end: Instant): Result<List<FinanceTransactionDao.CategoryTotal>> = withIO {
        val startMs = start.toEpochMilli()
        val endMs = end.toEpochMilli()
        Result.success(financeTransactionDao.getExpensesByCategory(startMs, endMs))
    }
}