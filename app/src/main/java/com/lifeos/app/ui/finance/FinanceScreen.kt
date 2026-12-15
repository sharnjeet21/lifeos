package com.lifeos.app.ui.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lifeos.ui.components.EmptyState
import com.lifeos.ui.components.LifeOSCard
import com.lifeos.ui.components.MetricCard
import com.lifeos.ui.theme.LifeOSTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart

data class TransactionItem(
    val title: String,
    val amount: Double,
    val isIncome: Boolean,
    val category: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen() {
    var incomeTotal by remember { mutableDoubleStateOf(2400.0) }
    var expenseTotal by remember { mutableDoubleStateOf(650.0) }
    var showDialog by remember { mutableStateOf(false) }
    var isIncomeMode by remember { mutableStateOf(false) }
    var titleText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    
    val transactions = remember {
        mutableStateListOf(
            TransactionItem("Salary Deposit", 2400.0, true, "Income"),
            TransactionItem("Grocery Store", 120.0, false, "Food"),
            TransactionItem("Electric Bill", 85.0, false, "Utilities"),
            TransactionItem("Dining Out", 45.0, false, "Dining")
        )
    }

    val balance = incomeTotal - expenseTotal

    fun openAddDialog(isIncome: Boolean) {
        isIncomeMode = isIncome
        titleText = if (isIncome) "New Income" else "New Expense"
        amountText = ""
        showDialog = true
    }

    LifeOSTheme {
        MaterialTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TopAppBar(
                        title = { Text("Finance", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        actions = {
                            IconButton(onClick = { openAddDialog(false) }) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Add transaction"
                                )
                            }
                        }
                    )
                    
                    // Summary Cards
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("This Month", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MetricCard(
                                    title = "Income",
                                    value = "$${incomeTotal.toInt()}",
                                    unit = "",
                                    icon = Icons.Filled.AccountBalanceWallet,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricCard(
                                    title = "Expenses",
                                    value = "$${expenseTotal.toInt()}",
                                    unit = "",
                                    icon = Icons.Filled.ShoppingCart,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricCard(
                                    title = "Balance",
                                    value = "$${balance.toInt()}",
                                    unit = "",
                                    icon = Icons.Filled.Savings,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    
                    // Recent Transactions
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Recent Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            if (transactions.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    transactions.take(5).forEach { tx ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(tx.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                                Text(tx.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(
                                                text = if (tx.isIncome) "+$${tx.amount.toInt()}" else "-$${tx.amount.toInt()}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (tx.isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            } else {
                                EmptyState(
                                    icon = Icons.Filled.ReceiptLong,
                                    title = "No Transactions",
                                    subtitle = "Your transactions will appear here",
                                    actionLabel = "Add Transaction",
                                    action = { openAddDialog(false) }
                                )
                            }
                        }
                    }
                    
                    // Quick Actions
                    LifeOSCard {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionButton(
                                    label = "Add Expense",
                                    icon = Icons.Filled.RemoveShoppingCart,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                ) { openAddDialog(false) }

                                QuickActionButton(
                                    label = "Add Income",
                                    icon = Icons.Filled.AddShoppingCart,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                ) { openAddDialog(true) }

                                QuickActionButton(
                                    label = "Set Budget",
                                    icon = Icons.Filled.PieChart,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.weight(1f)
                                ) { openAddDialog(false) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (isIncomeMode) "Add Income" else "Add Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount ($)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = amountText.toDoubleOrNull() ?: 0.0
                        if (titleText.isNotBlank() && amount > 0) {
                            if (isIncomeMode) {
                                incomeTotal += amount
                            } else {
                                expenseTotal += amount
                            }
                            transactions.add(
                                0,
                                TransactionItem(
                                    title = titleText.trim(),
                                    amount = amount,
                                    isIncome = isIncomeMode,
                                    category = if (isIncomeMode) "Income" else "General"
                                )
                            )
                            showDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val actionColor = color
    
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape)
                    .background(actionColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.padding(top = 4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
    }
}
