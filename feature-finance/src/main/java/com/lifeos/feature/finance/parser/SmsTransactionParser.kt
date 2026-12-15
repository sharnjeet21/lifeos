package com.lifeos.feature.finance.parser

import android.content.Context
import android.provider.Telephony
import android.telephony.SmsMessage
import com.lifeos.common.Result
import com.lifeos.common.withIO
import com.lifeos.domain.model.FinanceTransaction
import com.lifeos.domain.model.TransactionCategory
import com.lifeos.domain.model.TransactionType
import com.lifeos.domain.repository.FinanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.regex.Pattern
import kotlin.math.min

@Singleton
class SmsTransactionParser @Inject constructor(
    private val context: Context,
    private val financeRepository: FinanceRepository,
    private val scope: CoroutineScope
) {
    // Bank SMS patterns - ordered by specificity
    private val BANK_PATTERNS = listOf(
        // HDFC Bank
        BankPattern("HDFC", "HDFCBANK",
            Pattern.compile("""(?i)INR\s*([\d,]+\.?\d*)\s*(debited|credited).*?(\w{4}\d{4}).*?(?:at|on)\s+([\d/]+).*?(?:info|ref)[:\s]*(\w+)"""),
            listOf("debited" to TransactionType.EXPENSE, "credited" to TransactionType.INCOME)
        ),
        // ICICI Bank
        BankPattern("ICICI", "ICICIBANK",
            Pattern.compile("""(?i)(?:INR|Rs\.?)\s*([\d,]+\.?\d*)\s*(debited|credited).*?(?:card|acct)\s*(\w{4}).*?(?:on|at)\s+([\d/]+).*?(?:ref|txn)[:\s]*(\w+)"""),
            listOf("debited" to TransactionType.EXPENSE, "credited" to TransactionType.INCOME)
        ),
        // SBI
        BankPattern("SBI", "SBIBANK",
            Pattern.compile("""(?i)INR\s*([\d,]+\.?\d*)\s*(debited|credited).*?a/c\s*(\w{4}).*?(?:on|at)\s+([\d/]+).*?(?:ref|txn)[:\s]*(\w+)"""),
            listOf("debited" to TransactionType.EXPENSE, "credited" to TransactionType.INCOME)
        ),
        // Axis Bank
        BankPattern("AXIS", "AXISBANK",
            Pattern.compile("""(?i)INR\s*([\d,]+\.?\d*)\s*(debited|credited).*?card\s*(\w{4}).*?(?:on|at)\s+([\d/]+).*?(?:ref|txn)[:\s]*(\w+)"""),
            listOf("debited" to TransactionType.EXPENSE, "credited" to TransactionType.INCOME)
        ),
        // Kotak Mahindra
        BankPattern("KOTAK", "KOTAKBANK",
            Pattern.compile("""(?i)(?:INR|Rs\.?)\s*([\d,]+\.?\d*)\s*(debited|credited).*?a/c\s*(\w{4}).*?(?:on|at)\s+([\d/]+).*?(?:ref|txn)[:\s]*(\w+)"""),
            listOf("debited" to TransactionType.EXPENSE, "credited" to TransactionType.INCOME)
        ),
        // Generic UPI
        BankPattern("UPI", "UPI",
            Pattern.compile("""(?i)INR\s*([\d,]+\.?\d*)\s*(debited|credited).*?UPI.*?(?:ref|txn)[:\s]*(\w+)"""),
            listOf("debited" to TransactionType.EXPENSE, "credited" to TransactionType.INCOME)
        )
    )
    
    private data class BankPattern(
        val bankName: String,
        val bankCode: String,
        val pattern: Pattern,
        val actionKeywords: List<Pair<String, TransactionType>>
    )
    
    suspend fun parseSms(smsBody: String, timestamp: Long): Result<FinanceTransaction?> = withIO {
        var foundTransaction: FinanceTransaction? = null
        BANK_PATTERNS.forEach { bankPattern ->
            if (foundTransaction == null) {
                val matcher = bankPattern.pattern.matcher(smsBody)
                if (matcher.find()) {
                    val amountStr = matcher.group(1).replace(",", "")
                    val action = matcher.group(2).lowercase()
                    val accountLast4 = if (matcher.groupCount() >= 3) matcher.group(3) else "XXXX"
                    val dateStr = if (matcher.groupCount() >= 4) matcher.group(4) else ""
                    val refNumber = if (matcher.groupCount() >= 5) matcher.group(5) else ""
                    
                    val amount = amountStr.toDoubleOrNull()
                    if (amount != null) {
                        // Determine transaction type
                        val type = bankPattern.actionKeywords.find { (keyword, _) -> action.contains(keyword) }?.second ?: TransactionType.EXPENSE
                        
                        // Parse date (simplified)
                        val txnTime = parseDate(dateStr, timestamp)
                        
                        // Extract merchant name
                        val merchant = extractMerchant(smsBody, bankPattern)
                        
                        // Auto-categorize
                        val category = categorizeTransaction(smsBody, merchant)
                        
                        val transaction = FinanceTransaction(
                            amount = amount,
                            currency = "INR",
                            type = type,
                            category = category,
                            merchant = merchant,
                            description = smsBody,
                            timestamp = txnTime,
                            accountId = accountLast4,
                            isRecurring = false,
                            notes = "Parsed from SMS: $bankPattern.bankName (confidence: ${calculateConfidence(bankPattern, smsBody)})"
                        )
                        
                        // Save to repository
                        scope.launch(Dispatchers.IO) {
                            financeRepository.insertTransaction(transaction)
                        }
                        
                        foundTransaction = transaction
                    }
                }
            }
        }
        Result.success(foundTransaction)
    }
    
    private fun parseDate(dateStr: String, fallbackTimestamp: Long): Instant {
        return try {
            if (dateStr.isNotBlank()) {
                // Try parsing common date formats
                val patterns = listOf("dd/MM/yy", "dd/MM/yyyy", "dd-MM-yy", "dd-MM-yyyy")
                for (pattern in patterns) {
                    try {
                        val formatter = java.time.format.DateTimeFormatter.ofPattern(pattern)
                        val localDate = LocalDate.parse(dateStr, formatter)
                        return localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
                    } catch (e: Exception) {
                        // Try next pattern
                    }
                }
            }
            Instant.ofEpochMilli(fallbackTimestamp)
        } catch (e: Exception) {
            Instant.ofEpochMilli(fallbackTimestamp)
        }
    }
    
    private fun extractMerchant(smsBody: String, bankPattern: BankPattern): String {
        // Try to extract merchant from SMS body
        val merchantPatterns = listOf(
            Pattern.compile("""(?i)(?:at|to|from)\s+([A-Z0-9\s&.-]+?)(?:\s+on|\s+at|\s+ref|\s*$)"""),
            Pattern.compile("""(?i)(?:paid to|received from)\s+([A-Z0-9\s&.-]+?)(?:\s+on|\s+at|\s+ref|\s*$)""")
        )
        
        for (pattern in merchantPatterns) {
            val matcher = pattern.matcher(smsBody)
            if (matcher.find() && matcher.groupCount() >= 1) {
                return matcher.group(1).trim()
            }
        }
        return bankPattern.bankName
    }
    
    private fun categorizeTransaction(smsBody: String, merchant: String): TransactionCategory {
        val lowerBody = smsBody.lowercase()
        val lowerMerchant = merchant.lowercase()
        
        // Categorization rules
        if (lowerBody.contains("swiggy") || lowerBody.contains("zomato") || lowerMerchant.contains("food") || lowerMerchant.contains("restaurant")) {
            return TransactionCategory.FOOD_DINING
        }
        if (lowerBody.contains("uber") || lowerBody.contains("ola") || lowerBody.contains("rapido") || lowerMerchant.contains("transport")) {
            return TransactionCategory.TRANSPORTATION
        }
        if (lowerBody.contains("amazon") || lowerBody.contains("flipkart") || lowerBody.contains("myntra") || lowerMerchant.contains("shopping")) {
            return TransactionCategory.SHOPPING
        }
        if (lowerBody.contains("netflix") || lowerBody.contains("spotify") || lowerBody.contains("prime") || lowerBody.contains("hotstar")) {
            return TransactionCategory.ENTERTAINMENT
        }
        if (lowerBody.contains("electricity") || lowerBody.contains("water bill") || lowerBody.contains("gas bill") || lowerBody.contains("broadband") || lowerBody.contains("recharge")) {
            return TransactionCategory.UTILITIES
        }
        if (lowerBody.contains("medical") || lowerBody.contains("hospital") || lowerBody.contains("pharmacy") || lowerBody.contains("health")) {
            return TransactionCategory.HEALTHCARE
        }
        if (lowerBody.contains("salary") || lowerBody.contains("credited") && lowerBody.contains("payroll")) {
            return TransactionCategory.INCOME
        }
        if (lowerBody.contains("interest") || lowerBody.contains("dividend")) {
            return TransactionCategory.INVESTMENT
        }
        
        return TransactionCategory.OTHER
    }
    
    private fun calculateConfidence(bankPattern: BankPattern, smsBody: String): Float {
        var confidence = 0.5f
        if (smsBody.lowercase().contains(bankPattern.bankName.lowercase())) confidence += 0.2f
        if (smsBody.lowercase().contains("inr") || smsBody.lowercase().contains("rs.")) confidence += 0.1f
        if (smsBody.contains("debited") || smsBody.contains("credited")) confidence += 0.1f
        if (smsBody.contains("ref") || smsBody.contains("txn") || smsBody.contains("utr")) confidence += 0.1f
        return kotlin.math.min(confidence, 1.0f)
    }
}
