package com.example.spendly.ui.screen

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendly.data.local.entity.TransactionEntity
import com.example.spendly.domain.finance.WeeklySpendPoint
import com.example.spendly.domain.finance.formatCurrency
import com.example.spendly.ui.component.BottomContentSpacing
import com.example.spendly.ui.component.EmptyStateCard
import com.example.spendly.ui.component.GlassCard
import com.example.spendly.ui.component.PremiumDialog
import com.example.spendly.ui.component.ScreenHorizontalPadding
import com.example.spendly.ui.component.ScreenTopSpacing
import com.example.spendly.ui.component.SwipeToDismissItem
import com.example.spendly.ui.component.AdvancedTransactionRow
import com.example.spendly.ui.component.screenCardBorderColor
import com.example.spendly.ui.component.screenMutedTextColor
import com.example.spendly.ui.theme.*
import com.example.spendly.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    contentPadding: PaddingValues,
    onTransactionClick: (Long) -> Unit,
    onEditGoalClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    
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

        // Savings Goal Progress
        item {
            SavingsProgressCard(
                goalTitle = uiState.goalTitle,
                currentAmount = uiState.goalCurrentAmount,
                targetAmount = uiState.goalTargetAmount,
                onEditGoalClick = onEditGoalClick,
                currencyCode = uiState.currencyCode
            )
        }

        // Summary: Balance, Income, Expense
        item {
            OverviewCard(
                totalBalance = uiState.totalBalance,
                totalIncome = uiState.totalIncome,
                totalExpense = uiState.totalExpense,
                currencyCode = uiState.currencyCode
            )
        }

        // Visual: Weekly Trend
        item {
            WeeklyTrendCard(points = uiState.weeklySpending)
        }

        // Recent Timeline
        item {
            Text(
                "Recent activity", 
                style = MaterialTheme.typography.titleMedium, 
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (uiState.recentTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "A blank canvas",
                    subtitle = "Financial wisdom starts with the first entry."
                )
            }
        } else {
            items(uiState.recentTransactions, key = { it.transaction.id }) { transaction ->
                SwipeToDismissItem(
                    onDismiss = { transactionToDelete = transaction.transaction },
                    content = {
                        AdvancedTransactionRow(
                            transactionWithCategory = transaction,
                            onClick = { onTransactionClick(transaction.transaction.id) },
                            currencyCode = uiState.currencyCode
                        )
                    }
                )
            }
        }
    }

    if (transactionToDelete != null) {
        PremiumDialog(
            onDismissRequest = { transactionToDelete = null },
            onConfirm = {
                transactionToDelete?.let(viewModel::deleteTransaction)
                transactionToDelete = null
            },
            title = "Delete Entry?",
            text = "This action cannot be undone. Do you want to remove this record from your dashboard activity?",
            isDestructive = true,
            confirmLabel = "Delete"
        )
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
            Text("Weekly Trajectory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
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
    
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, screenCardBorderColor()),
        modifier = Modifier.clickable { onEditGoalClick() }
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(goalTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = AuroraPurple, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Box(modifier = Modifier.background(AuroraPurple.copy(alpha = 0.1f), CircleShape).padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = AuroraPurple, fontWeight = FontWeight.Bold)
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape),
                color = AuroraPurple,
                trackColor = AuroraSurface
            )
            Text(
                "Saved ${formatCurrency(currentAmount, currencyCode)} of ${formatCurrency(targetAmount, currencyCode)} this month",
                style = MaterialTheme.typography.bodySmall,
                color = screenMutedTextColor()
            )
        }
    }
}
