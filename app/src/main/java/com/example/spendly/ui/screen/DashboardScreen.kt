package com.example.spendly.ui.screen

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendly.domain.finance.CategorySpend
import com.example.spendly.domain.finance.WeeklySpendPoint
import com.example.spendly.domain.finance.formatCurrency
import com.example.spendly.ui.component.BottomContentSpacing
import com.example.spendly.ui.component.ErrorStateCard
import com.example.spendly.ui.component.GlassCard
import com.example.spendly.ui.component.LoadingStateCard
import com.example.spendly.ui.component.ScreenHorizontalPadding
import com.example.spendly.ui.component.ScreenTopSpacing
import com.example.spendly.ui.component.screenCardBorderColor
import com.example.spendly.ui.component.screenMutedTextColor
import com.example.spendly.ui.theme.*
import com.example.spendly.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    contentPadding: PaddingValues,
    onEditGoalClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = ScreenHorizontalPadding,
            end = ScreenHorizontalPadding,
            top = contentPadding.calculateTopPadding() + ScreenTopSpacing,
            bottom = contentPadding.calculateBottomPadding() + BottomContentSpacing
        ),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Home",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Your money at a glance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = screenMutedTextColor()
                )
            }
        }

        when {
            uiState.isLoading -> {
                item {
                    LoadingStateCard(
                        title = "Loading dashboard",
                        subtitle = "Preparing your balance, goal progress, and weekly trend."
                    )
                }
            }

            uiState.errorMessage != null -> {
                item {
                    ErrorStateCard(
                        title = "Dashboard unavailable",
                        subtitle = uiState.errorMessage ?: "We couldn't load the dashboard.",
                        onAction = viewModel::retry
                    )
                }
            }

            else -> {
                item {
                    SavingsProgressCard(
                        goalTitle = uiState.goalTitle,
                        currentAmount = uiState.goalCurrentAmount,
                        targetAmount = uiState.goalTargetAmount,
                        onEditGoalClick = onEditGoalClick,
                        currencyCode = uiState.currencyCode
                    )
                }

                item {
                    OverviewCard(
                        totalBalance = uiState.totalBalance,
                        totalIncome = uiState.totalIncome,
                        totalExpense = uiState.totalExpense,
                        currencyCode = uiState.currencyCode
                    )
                }

                item {
                    WeeklyTrendCard(points = uiState.weeklySpending)
                }

                item {
                    ExpenseBreakdownCard(
                        categories = uiState.categoryBreakdown,
                        currencyCode = uiState.currencyCode
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewCard(
    totalBalance: Double,
    totalIncome: Double,
    totalExpense: Double,
    currencyCode: String
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "TOTAL PORTFOLIO", 
                    style = MaterialTheme.typography.labelSmall, 
                    color = AuroraCyan, 
                    fontWeight = FontWeight.Bold, 
                    letterSpacing = 2.sp
                )
                Text(
                    formatCurrency(totalBalance, currencyCode), 
                    style = MaterialTheme.typography.displayMedium, 
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryPill("Income", formatCurrency(totalIncome, currencyCode), AuroraGreen, Modifier.weight(1f))
                SummaryPill("Expense", formatCurrency(totalExpense, currencyCode), Color.White, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryPill(label: String, value: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(AuroraSurfaceLighter.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = screenMutedTextColor())
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun WeeklyTrendCard(points: List<WeeklySpendPoint>) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Weekly Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "A simple view of the last 7 days of spending.",
                    style = MaterialTheme.typography.bodySmall,
                    color = screenMutedTextColor()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val max = (points.maxOfOrNull { it.amount } ?: 0.0).coerceAtLeast(1.0)
                points.forEach { point ->
                    val ratio = (point.amount / max).toFloat()
                    val animatedRatio by animateFloatAsState(targetValue = ratio, animationSpec = tween(1200, easing = LinearOutSlowInEasing), label = "chart")
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((animatedRatio * 100).dp.coerceAtLeast(6.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(listOf(AuroraIndigo, AuroraIndigo.copy(alpha = 0.1f))))
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(point.label, style = MaterialTheme.typography.labelSmall, color = screenMutedTextColor())
                    }
                }
            }
        }
    }
}

@Composable
private fun SavingsProgressCard(
    goalTitle: String,
    currentAmount: Double,
    targetAmount: Double,
    onEditGoalClick: () -> Unit,
    currencyCode: String
) {
    val progress = if (targetAmount > 0.0) (currentAmount / targetAmount).coerceIn(0.0, 1.0).toFloat() else 0f
    val remainingAmount = (targetAmount - currentAmount).coerceAtLeast(0.0)
    val progressLabel = when {
        targetAmount <= 0.0 -> "Set goal"
        progress >= 1f -> "Goal reached"
        currentAmount <= 0.0 -> "Goal set"
        else -> "${(progress * 100).toInt()}%"
    }
    val summaryText = when {
        targetAmount <= 0.0 -> "Set a monthly savings target to start tracking progress."
        progress >= 1f -> "Great work. You've already reached your monthly savings goal."
        currentAmount <= 0.0 -> "Your target is saved. Progress starts when this month's savings become positive."
        else -> "You're ${formatCurrency(remainingAmount, currencyCode)} away from your monthly savings goal."
    }
    
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, screenCardBorderColor()),
        modifier = Modifier.clickable { onEditGoalClick() }
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    goalTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = AuroraPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Box(
                    modifier = Modifier
                        .background(AuroraPurple.copy(alpha = 0.1f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(progressLabel, style = MaterialTheme.typography.labelSmall, color = AuroraPurple, fontWeight = FontWeight.Bold)
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape),
                color = AuroraPurple,
                trackColor = AuroraSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GoalMetricPill(
                    label = "Target",
                    value = if (targetAmount > 0.0) formatCurrency(targetAmount, currencyCode) else "Not set",
                    modifier = Modifier.weight(1f)
                )
                GoalMetricPill(
                    label = "Saved",
                    value = formatCurrency(currentAmount, currencyCode),
                    modifier = Modifier.weight(1f)
                )
                GoalMetricPill(
                    label = "Remaining",
                    value = if (targetAmount > 0.0) formatCurrency(remainingAmount, currencyCode) else "Not set",
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                summaryText,
                style = MaterialTheme.typography.bodySmall,
                color = screenMutedTextColor()
            )
        }
    }
}

@Composable
private fun ExpenseBreakdownCard(
    categories: List<CategorySpend>,
    currencyCode: String
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Expense Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "A quick look at where this month's spending is going.",
                    style = MaterialTheme.typography.bodySmall,
                    color = screenMutedTextColor()
                )
            }

            if (categories.isEmpty()) {
                Text(
                    "Add expense entries to unlock category breakdown insights.",
                    style = MaterialTheme.typography.bodySmall,
                    color = screenMutedTextColor()
                )
            } else {
                categories.forEach { category ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                category.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                formatCurrency(category.amount, currencyCode),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        LinearProgressIndicator(
                            progress = { category.share },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = Color(category.color),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(AuroraSurfaceLighter.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = screenMutedTextColor()
        )
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
