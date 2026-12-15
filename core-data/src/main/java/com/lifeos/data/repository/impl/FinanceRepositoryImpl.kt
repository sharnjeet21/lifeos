package com.lifeos.data.repository.impl

import android.content.Context
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.data.LifeOSDatabase
import com.lifeos.data.dao.FinanceTransactionDao
import com.lifeos.data.dao.BudgetDao
import com.lifeos.data.dao.InvestmentDao
import com.lifeos.domain.model.FinanceTransaction
import com.lifeos.domain.model.Budget
import com.lifeos.domain.model.Investment
import com.lifeos.domain.model.TransactionCategory
import com.lifeos.domain.repository.FinanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinanceRepositoryImpl @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) : FinanceRepository {
    
    private val database = LifeOSDatabase.getInstance(context, ByteArray(32))
    private val txDao: FinanceTransactionDao = database.financeTransactionDao()
    private val budgetDao: BudgetDao = database.budgetDao()
    private val investmentDao: InvestmentDao = database.investmentDao()
    
    override suspend fun insertTransaction(transaction: FinanceTransaction): Result<Long> = withIO {
        Result.success(txDao.insert(transaction))
    }
    
    override suspend fun getTransactions(start: Instant, end: Instant): Result<List<FinanceTransaction>> = withIO {
        Result.success(txDao.getTransactionsInRange(start.toEpochMilli(), end.toEpochMilli()))
    }
    
    override suspend fun getTransactionsByCategory(category: TransactionCategory, start: Instant, end: Instant): Result<List<FinanceTransaction>> = withIO {
        Result.success(txDao.getTransactionsByCategory(category.name, start.toEpochMilli(), end.toEpochMilli()))
    }
    
    override fun observeTransactions(): Flow<List<FinanceTransaction>> = txDao.observeRecentTransactions(Int.MAX_VALUE)
    
    override suspend fun insertBudget(budget: Budget): Result<Long> = withIO {
        Result.success(budgetDao.insert(budget))
    }
    
    override suspend fun getActiveBudgets(): Result<List<Budget>> = withIO {
        Result.success(budgetDao.getActiveBudgets(Instant.now().toEpochMilli()))
    }
    
    override suspend fun insertInvestment(investment: Investment): Result<Long> = withIO {
        Result.success(investmentDao.insert(investment))
    }
    
    override suspend fun getInvestments(): Result<List<Investment>> = withIO {
        Result.success(investmentDao.getAllInvestments())
    }
    
    override suspend fun updateInvestmentPrice(id: Long, price: Double): Result<Unit> = withIO {
        investmentDao.updatePrice(id, price)
        Result.success(Unit)
    }
}
