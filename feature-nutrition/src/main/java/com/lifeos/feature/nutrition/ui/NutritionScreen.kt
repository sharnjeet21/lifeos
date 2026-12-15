@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.lifeos.feature.nutrition.ui

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size


import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.domain.model.DailyNutritionSummary
import com.lifeos.domain.model.MealEntry
import com.lifeos.domain.model.MealType
import com.lifeos.domain.model.NutritionGoals
import com.lifeos.domain.model.NutritionInsight
import com.lifeos.feature.nutrition.R
import com.lifeos.ui.theme.LifeOSTheme
import kotlinx.coroutines.launch

@Composable
fun NutritionScreen(
    viewModel: NutritionViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val events: NutritionViewModel.NutritionEvent? by viewModel.events.collectAsStateWithLifecycle(initialValue = null)
    events?.let { event ->
        when (event) {
            is NutritionViewModel.NutritionEvent.Navigate -> onNavigate(event.route)
            is NutritionViewModel.NutritionEvent.ShowToast -> showToast(context, event.message)
            is NutritionViewModel.NutritionEvent.ShowError -> showToast(context, event.message, true)
            is NutritionViewModel.NutritionEvent.OpenMealDetail -> onNavigate("nutrition/meal/${event.meal.id}")
            is NutritionViewModel.NutritionEvent.OpenFoodSearch -> onNavigate("nutrition/search/${event.mealType.name}")
            is NutritionViewModel.NutritionEvent.OpenBarcodeScanner -> onNavigate("nutrition/scan/barcode")
            is NutritionViewModel.NutritionEvent.OpenCamera -> onNavigate("nutrition/scan/camera")
            is NutritionViewModel.NutritionEvent.OpenRecipes -> onNavigate("nutrition/recipes")
            is NutritionViewModel.NutritionEvent.OpenGoals -> onNavigate("nutrition/goals")
            is NutritionViewModel.NutritionEvent.OpenInsights -> onNavigate("nutrition/insights")
        }
    }

    var initialized by remember { mutableStateOf(false) }
    if (!initialized) {
        initialized = true
        scope.launch { viewModel.initialize() }
        scope.launch { viewModel.onEvent(NutritionViewModel.NutritionUiEvent.LoadDailySummary) }
        scope.launch { viewModel.onEvent(NutritionViewModel.NutritionUiEvent.LoadInsights) }
    }

    LifeOSTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                TopAppBar(
                    title = { Text("Nutrition", fontWeight = FontWeight.Medium) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.onEvent(NutritionViewModel.NutritionUiEvent.OpenInsights) }) {
                            Icon(Icons.Default.TrendingUp, contentDescription = "Insights")
                        }
                        IconButton(onClick = { viewModel.onEvent(NutritionViewModel.NutritionUiEvent.OpenGoals) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Goals")
                        }
                    }
                )

                if (uiState.isLoading && uiState.dailySummary == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    NutritionContent(
                        uiState = uiState,
                        onEvent = viewModel::onEvent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun NutritionContent(
    uiState: NutritionViewModel.NutritionUiState,
    onEvent: (NutritionViewModel.NutritionUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.dailySummary

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Daily Summary Header
            if (summary != null) {
                DailySummaryCard(summary = summary, onAddWater = {
                    onEvent(NutritionViewModel.NutritionUiEvent.AddWater(250))
                })
            }

            // Quick Actions
            QuickActionsRow(
                onScanBarcode = { onEvent(NutritionViewModel.NutritionUiEvent.OpenBarcodeScanner) },
                onCamera = { onEvent(NutritionViewModel.NutritionUiEvent.OpenCamera) },
                onRecipes = { onEvent(NutritionViewModel.NutritionUiEvent.OpenRecipes) },
                onWater = { onEvent(NutritionViewModel.NutritionUiEvent.AddWater(250)) }
            )

            // Meals List
            if (summary != null) {
                MealsList(
                    summary = summary,
                    onAddFood = { mealType ->
                        onEvent(NutritionViewModel.NutritionUiEvent.OpenFoodSearch(mealType))
                    },
                    onMealClick = { meal ->
                        onEvent(NutritionViewModel.NutritionUiEvent.OpenMealDetail(meal))
                    }
                )
            }

            // Insights
            if (uiState.insights.isNotEmpty()) {
                InsightsSection(insights = uiState.insights)
            }
        }
    }
}

@Composable
fun DailySummaryCard(
    summary: DailyNutritionSummary,
    onAddWater: () -> Unit
) {
    val calorieProgress = summary.calorieProgress
    val goals = summary.goals

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Calorie Ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalorieProgressRing(
                    progress = calorieProgress,
                    caloriesConsumed = summary.totalCalories.toInt(),
                    caloriesGoal = goals.dailyCalories.toInt(),
                    modifier = Modifier.size(80.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Macros
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MacroPill(
                            label = "P",
                            value = "${summary.totalNutrients.protein.toInt()}g",
                            goal = "${goals.dailyProtein.toInt()}g",
                            progress = summary.proteinProgress,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        MacroPill(
                            label = "C",
                            value = "${summary.totalNutrients.carbohydrates.toInt()}g",
                            goal = "${goals.dailyCarbs.toInt()}g",
                            progress = summary.carbsProgress,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MacroPill(
                            label = "F",
                            value = "${summary.totalNutrients.fat.toInt()}g",
                            goal = "${goals.dailyFat.toInt()}g",
                            progress = summary.fatProgress,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Water
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MacroPill(
                            label = "💧",
                            value = "${summary.waterIntakeMl}ml",
                            goal = "${goals.dailyWaterMl}ml",
                            progress = summary.waterProgress,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = onAddWater,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text("+250ml Water", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalorieProgressRing(
    progress: Float,
    caloriesConsumed: Int,
    caloriesGoal: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeWidth = 8.dp
        )
        Text(
            text = "$caloriesConsumed / $caloriesGoal",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun MacroPill(
    label: String,
    value: String,
    goal: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(8.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(color, RoundedCornerShape(2.dp))
                            .graphicsLayer { scaleX = progress.coerceIn(0f, 1f) }
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Text(text = "/ $goal", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onScanBarcode: () -> Unit,
    onCamera: () -> Unit,
    onRecipes: () -> Unit,
    onWater: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionButton(
            icon = Icons.Default.QrCodeScanner,
            label = "Scan Barcode",
            onClick = onScanBarcode,
            color = MaterialTheme.colorScheme.tertiary
        )
        QuickActionButton(
            icon = Icons.Default.CameraAlt,
            label = "Photo Food",
            onClick = onCamera,
            color = MaterialTheme.colorScheme.error
        )
        QuickActionButton(
            icon = Icons.Default.RestaurantMenu,
            label = "Recipes",
            onClick = onRecipes,
            color = MaterialTheme.colorScheme.primary
        )
        QuickActionButton(
            icon = Icons.Default.LocalDrink,
            label = "Water",
            onClick = onWater,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.15f),
            contentColor = color
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(28.dp))
                Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun MealsList(
    summary: DailyNutritionSummary,
    onAddFood: (MealType) -> Unit,
    onMealClick: (MealEntry) -> Unit
) {
    val mealTypes = listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER, MealType.SNACK, MealType.DRINK, MealType.SUPPLEMENT)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        mealTypes.forEach { mealType ->
            val meals = summary.meals.filter { it.mealType == mealType }
            val mealCalories = meals.sumOf { it.totalCalories.toInt() }
            val goalCalories = summary.goals.mealDistribution.caloriesForMeal(mealType, summary.goals.dailyCalories)

            if (meals.isNotEmpty() || mealType == MealType.BREAKFAST) {
                MealSection(
                    mealType = mealType,
                    meals = meals,
                    calories = mealCalories.toFloat(),
                    goalCalories = goalCalories.toInt(),
                    onAddFood = { onAddFood(mealType) },
                    onMealClick = onMealClick
                )
            }
        }
    }
}

@Composable
fun MealSection(
    mealType: MealType,
    meals: List<MealEntry>,
    calories: Float,
    goalCalories: Int,
    onAddFood: () -> Unit,
    onMealClick: (MealEntry) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = mealType.icon, fontSize = 20.sp)
                    Text(text = mealType.displayName, fontSize = 18.sp, fontWeight = FontWeight.Medium)

                    if (goalCalories > 0) {
                        Text(
                            text = "${calories.toInt()} / $goalCalories kcal",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onAddFood) {
                    Icon(Icons.Default.Add, contentDescription = "Add food")
                }
            }

            if (meals.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    meals.forEach { meal ->
                        MealItemCard(meal = meal, onClick = { onMealClick(meal) })
                    }
                }
            } else {
                Text(
                    text = "No items logged",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun MealItemCard(meal: MealEntry, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        onClick = onClick
    ) {
        Box(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = meal.foodItems.joinToString(", ") { it.foodName },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (meal.foodItems.size > 1) {
                        Text(
                            text = meal.foodItems.map { "${it.amount.toInt()}${it.unit}" }.joinToString(" + "),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${meal.totalCalories.toInt()} kcal",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "P:${meal.totalNutrients.protein.toInt()}g C:${meal.totalNutrients.carbohydrates.toInt()}g F:${meal.totalNutrients.fat.toInt()}g",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun InsightsSection(insights: List<NutritionInsight>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = "Insights", tint = MaterialTheme.colorScheme.primary)
                    Text("Insights", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                insights.forEach { insight ->
                    InsightCard(insight = insight)
                }
            }
        }
    }
}

@Composable
fun InsightCard(insight: NutritionInsight) {
    val severityColor = when (insight.severity) {
        com.lifeos.domain.model.InsightSeverity.CRITICAL -> MaterialTheme.colorScheme.error
        com.lifeos.domain.model.InsightSeverity.WARNING -> MaterialTheme.colorScheme.secondary
        com.lifeos.domain.model.InsightSeverity.INFO -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = severityColor.copy(alpha = 0.1f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(severityColor.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(severityColor, RoundedCornerShape(2.dp))
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = insight.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = insight.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun showToast(context: android.content.Context, message: String, isError: Boolean = false) {
    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
}