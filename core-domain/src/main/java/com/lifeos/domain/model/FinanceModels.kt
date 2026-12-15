package com.lifeos.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

enum class TransactionCategory {
    FOOD_DINING, TRANSPORTATION, SHOPPING, ENTERTAINMENT, HEALTHCARE, EDUCATION,
    UTILITIES, HOUSING, INSURANCE, INVESTMENT, INCOME, TRANSFER, GIFTS_DONATIONS,
    PERSONAL_CARE, TRAVEL, SUBSCRIPTIONS, TAXES, FEES, OTHER
}

enum class TransactionType {
    EXPENSE, INCOME, TRANSFER, REFUND
}

@Entity(tableName = "FinanceTransaction")
data class FinanceTransaction(

 @PrimaryKey

 val id: Long = 0,
    val amount: Double,
    val currency: String = "USD",
    val category: TransactionCategory,
    val type: TransactionType = TransactionType.EXPENSE,
    val merchant: String?,
    val description: String?,
    val timestamp: Instant = Instant.now(),
    val accountId: String,
    val isRecurring: Boolean = false,
    val recurringRule: String? = null,
    val tags: List<String> = emptyList(),
    val locationLatitude: Double? = null,
    val locationLongitude: Double? = null,
    val receiptImageUri: String? = null,
    val notes: String? = null
)

@Entity(tableName = "Budget")
data class Budget(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String,
    val category: TransactionCategory,
    val amount: Double,
    val periodStart: Instant,
    val periodEnd: Instant,
    val isActive: Boolean = true,
    val alertThreshold: Double = 0.8,
    val rollover: Boolean = false
)

@Entity(tableName = "Investment")
data class Investment(    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val symbol: String,
    val name: String,
    val quantity: Double,
    val averageCost: Double,
    val currentPrice: Double?,
    val accountId: String,
    val investmentType: InvestmentType = InvestmentType.STOCK,
    val purchaseDate: Instant = Instant.now(),
    val dividendYield: Double? = null
)

enum class InvestmentType {
    STOCK, ETF, MUTUAL_FUND, CRYPTO, BOND, REAL_ESTATE, COMMODITY, OTHER
}
