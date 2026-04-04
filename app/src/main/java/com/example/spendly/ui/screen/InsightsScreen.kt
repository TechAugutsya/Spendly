package com.example.spendly.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendly.domain.finance.CategorySpend
import com.example.spendly.domain.finance.MonthlyTrendPoint
import com.example.spendly.domain.finance.WeeklySpendPoint
import com.example.spendly.domain.finance.convertFromBaseCurrency
import com.example.spendly.domain.finance.formatCurrency
import com.example.spendly.domain.finance.formatCurrencyTwoDecimal
import com.example.spendly.ui.component.BottomContentSpacing
import com.example.spendly.ui.component.ErrorStateCard
import com.example.spendly.ui.component.GlassCard
import com.example.spendly.ui.component.LoadingStateCard
import com.example.spendly.ui.component.ScreenHorizontalPadding
import com.example.spendly.ui.component.ScreenTopSpacing
import com.example.spendly.ui.component.screenMutedTextColor
import com.example.spendly.ui.theme.*
import com.example.spendly.ui.viewmodel.InsightsViewModel

@Composable
fun InsightsScreen(
    viewModel: InsightsViewModel,
    contentPadding: PaddingValues
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTrend by remember { mutableStateOf(TrendMode.MONTHLY) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = ScreenHorizontalPadding,
            end = ScreenHorizontalPadding,
            top = contentPadding.calculateTopPadding() + ScreenTopSpacing,
            bottom = contentPadding.calculateBottomPadding() + BottomContentSpacing
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        when {
            uiState.isLoading -> {
                item {
                    LoadingStateCard(
                        title = "Loading insights",
                        subtitle = "Crunching your trends, streaks, and category breakdowns."
                    )
                }
            }

            uiState.errorMessage != null -> {
                item {
                    ErrorStateCard(
                        title = "Insights unavailable",
                        subtitle = uiState.errorMessage ?: "We couldn't load your insights.",
                        onAction = viewModel::retry
                    )
                }
            }

            else -> {
                item {
                    GlassCard(
                        borderColor = AuroraPurple.copy(alpha = 0.3f),
                        containerColor = AuroraSurface.copy(alpha = 0.6f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(60.dp).background(AuroraPurple.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AuroraPurple, modifier = Modifier.size(32.dp))
                            }
                            Column {
                                Text("No-Spend Streak", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (uiState.noSpendStreak > 0) "${uiState.noSpendStreak} days and counting!" else "Log a clean day to start your streak",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = screenMutedTextColor()
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Insights, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(20.dp))
                            Text("Spending Patterns", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        }
                        Text(
                            "Quick highlights to help you understand where your money is going.",
                            style = MaterialTheme.typography.bodySmall,
                            color = screenMutedTextColor()
                        )

                        PatternPulseRow(uiState = uiState)
                    }
                }

                item {
                    GlassCard(containerColor = AuroraSurface.copy(alpha = 0.3f), borderColor = AuroraCyan.copy(alpha = 0.15f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    if (uiState.weekComparison.contains("less")) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = if (uiState.weekComparison.contains("less")) AuroraGreen else AuroraPink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("Weekly Comparison", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            Text(
                                uiState.weekComparison,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 24.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TrendSummaryPill(
                                    label = "Current week",
                                    value = formatCurrency(uiState.currentWeekSpend, uiState.currencyCode),
                                    color = AuroraCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                TrendSummaryPill(
                                    label = "Previous week",
                                    value = formatCurrency(uiState.previousWeekSpend, uiState.currencyCode),
                                    color = AuroraIndigo,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Monthly and Weekly Trends", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                }

                item {
                    TrendCard(
                        selectedTrend = selectedTrend,
                        onTrendSelected = { selectedTrend = it },
                        monthlyPoints = uiState.monthlyTrend,
                        weeklyPoints = uiState.weeklySpending,
                        currencyCode = uiState.currencyCode
                    )
                }

                if (uiState.categoryBreakdown.isNotEmpty()) {
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                                Text("Category Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "See which categories take the biggest share of your spending.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = screenMutedTextColor()
                                )

                                CategoryBreakdownList(
                                    categories = uiState.categoryBreakdown,
                                    currencyCode = uiState.currencyCode
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendCard(
    selectedTrend: TrendMode,
    onTrendSelected: (TrendMode) -> Unit,
    monthlyPoints: List<MonthlyTrendPoint>,
    weeklyPoints: List<WeeklySpendPoint>,
    currencyCode: String
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (selectedTrend == TrendMode.MONTHLY) {
                        "See how income and spending move over the last six months"
                    } else {
                        "Review daily spending across the last seven days"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = screenMutedTextColor()
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TrendMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = TrendMode.entries.size),
                        onClick = { onTrendSelected(mode) },
                        selected = selectedTrend == mode,
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = AuroraCyan.copy(alpha = 0.18f),
                            activeContentColor = AuroraCyan,
                            inactiveContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            inactiveContentColor = screenMutedTextColor()
                        )
                    ) {
                        Text(mode.label, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (selectedTrend == TrendMode.MONTHLY) {
                MonthlyTrendChart(points = monthlyPoints, currencyCode = currencyCode)
            } else {
                WeeklyTrendChart(points = weeklyPoints, currencyCode = currencyCode)
            }
        }
    }
}

@Composable
private fun MonthlyTrendChart(
    points: List<MonthlyTrendPoint>,
    currencyCode: String
) {
    if (points.isEmpty()) {
        Text(
            "Add more transactions to unlock monthly trend insights.",
            style = MaterialTheme.typography.bodySmall,
            color = screenMutedTextColor()
        )
    } else {
        val rangeLabel = "${points.first().label} to ${points.last().label}"
        val maxAmount = points.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1.0) ?: 1.0
        val maxNetMagnitude = points.maxOfOrNull { kotlin.math.abs(it.net) }?.coerceAtLeast(1.0) ?: 1.0
        val latest = points.last()
        val previous = points.dropLast(1).lastOrNull()
        val latestDelta = previous?.let { latest.net - it.net }

        Text(
            text = rangeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = AuroraCyan,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrendSummaryPill(
                label = "${latest.label} net",
                value = formatCurrency(latest.net, currencyCode),
                color = if (latest.net >= 0) AuroraGreen else AuroraPink,
                modifier = Modifier.weight(1f)
            )
            TrendSummaryPill(
                label = "Vs previous month",
                value = latestDelta?.let { formatCurrency(it, currencyCode) } ?: "No data",
                color = if ((latestDelta ?: 0.0) >= 0) AuroraCyan else AuroraPink,
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                MonthlyNetLineGraph(
                    points = points,
                    maxNetMagnitude = maxNetMagnitude
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    points.forEachIndexed { index, point ->
                        MonthTrendColumn(
                            point = point,
                            maxAmount = maxAmount,
                            isCurrentMonth = index == points.lastIndex,
                            currencyCode = currencyCode,
                            modifier = Modifier.width(92.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrendLegend("Income", AuroraGreen, Modifier.weight(1f))
            TrendLegend("Expense", AuroraIndigo, Modifier.weight(1f))
            TrendLegend("Net", AuroraCyan, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrendSummaryPill(
                label = "${latest.label} income",
                value = formatCurrency(latest.income, currencyCode),
                color = AuroraGreen,
                modifier = Modifier.weight(1f)
            )
            TrendSummaryPill(
                label = "${latest.label} expense",
                value = formatCurrency(latest.expense, currencyCode),
                color = AuroraIndigo,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrendSummaryPill(
                label = "Highest expense month",
                value = points.maxByOrNull { it.expense }?.let { "${it.label} ${formatCurrency(it.expense, currencyCode)}" } ?: "No data",
                color = AuroraIndigo,
                modifier = Modifier.weight(1f)
            )
            TrendSummaryPill(
                label = "Latest month entries",
                value = "${latest.transactionCount} records",
                color = AuroraCyan,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MonthlyNetLineGraph(
    points: List<MonthlyTrendPoint>,
    maxNetMagnitude: Double
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Net momentum",
            style = MaterialTheme.typography.labelMedium,
            color = screenMutedTextColor(),
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baselineY = size.height / 2f
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = androidx.compose.ui.geometry.Offset(0f, baselineY),
                    end = androidx.compose.ui.geometry.Offset(size.width, baselineY),
                    strokeWidth = 2f
                )

                if (points.isEmpty()) return@Canvas

                val stepX = if (points.size == 1) 0f else size.width / (points.size - 1)
                val path = Path()
                points.forEachIndexed { index, point ->
                    val x = stepX * index
                    val normalized = (point.net / maxNetMagnitude).toFloat().coerceIn(-1f, 1f)
                    val y = baselineY - (normalized * (size.height * 0.34f))
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(AuroraCyan, AuroraPink)),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f, cap = StrokeCap.Round)
                )

                points.forEachIndexed { index, point ->
                    val x = stepX * index
                    val normalized = (point.net / maxNetMagnitude).toFloat().coerceIn(-1f, 1f)
                    val y = baselineY - (normalized * (size.height * 0.34f))
                    drawCircle(
                        color = if (point.net >= 0) AuroraGreen else AuroraPink,
                        radius = 8f,
                        center = androidx.compose.ui.geometry.Offset(x, y)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 3f,
                        center = androidx.compose.ui.geometry.Offset(x, y)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthTrendColumn(
    point: MonthlyTrendPoint,
    maxAmount: Double,
    isCurrentMonth: Boolean,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isCurrentMonth) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.28f)
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            point.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isCurrentMonth) FontWeight.Bold else FontWeight.Medium,
            color = if (isCurrentMonth) AuroraCyan else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Row(
            modifier = Modifier.height(98.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height((86f * (point.income / maxAmount).toFloat()).dp.coerceAtLeast(6.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(AuroraGreen, AuroraGreen.copy(alpha = 0.2f))))
            )
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height((86f * (point.expense / maxAmount).toFloat()).dp.coerceAtLeast(6.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(AuroraIndigo, AuroraIndigo.copy(alpha = 0.2f))))
            )
        }
        Text(
            formatCurrencyTwoDecimal(point.net, currencyCode),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (point.net >= 0) AuroraGreen else AuroraPink,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MiniTrendValueRow(
                label = "In",
                value = formatCurrencyTwoDecimal(point.income, currencyCode),
                color = AuroraGreen
            )
            MiniTrendValueRow(
                label = "Out",
                value = formatCurrencyTwoDecimal(point.expense, currencyCode),
                color = AuroraIndigo
            )
        }
    }
}

@Composable
private fun MiniTrendValueRow(
    label: String,
    value: String,
    color: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = screenMutedTextColor(),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeeklyTrendChart(
    points: List<WeeklySpendPoint>,
    currencyCode: String
) {
    if (points.isEmpty()) {
        Text(
            "Add transactions to unlock weekly spending insights.",
            style = MaterialTheme.typography.bodySmall,
            color = screenMutedTextColor()
        )
    } else {
        val maxAmount = points.maxOfOrNull { it.amount }?.coerceAtLeast(1.0) ?: 1.0
        Text(
            "Last 7 days",
            style = MaterialTheme.typography.labelMedium,
            color = AuroraCyan,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val isHighest = point.amount > 0 && point.amount == maxAmount
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((132f * (point.amount / maxAmount).toFloat()).dp.coerceAtLeast(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(
                                    if (isHighest) listOf(AuroraPink, AuroraPink.copy(alpha = 0.5f))
                                    else listOf(AuroraCyan, AuroraIndigo.copy(alpha = 0.28f))
                                )
                            )
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        weeklyAxisLabel(point.amount, currencyCode),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isHighest) AuroraPink else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = screenMutedTextColor(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        val highest = points.maxByOrNull { it.amount }
        val total = points.sumOf { it.amount }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrendSummaryPill(
                label = "7-day spend",
                value = formatCurrency(total, currencyCode),
                color = AuroraCyan,
                modifier = Modifier.weight(1f)
            )
            TrendSummaryPill(
                label = highest?.label ?: "Peak day",
                value = formatCurrency(highest?.amount ?: 0.0, currencyCode),
                color = AuroraIndigo,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun weeklyAxisLabel(amountInBase: Double, currencyCode: String): String {
    val displayAmount = convertFromBaseCurrency(amountInBase, currencyCode)
    return when {
        displayAmount >= 1000 -> String.format("%.1fk", displayAmount / 1000.0)
        displayAmount >= 100 -> displayAmount.toInt().toString()
        displayAmount > 0 -> String.format("%.0f", displayAmount)
        else -> "0"
    }
}

@Composable
private fun TrendSummaryPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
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
            color = color
        )
    }
}

private enum class TrendMode(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

@Composable
private fun TrendLegend(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = screenMutedTextColor()
        )
    }
}

@Composable
private fun CategoryBreakdownList(
    categories: List<CategorySpend>,
    currencyCode: String
) {
    if (categories.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            categories.forEach { category ->
                CategoryProgressRow(category, currencyCode)
            }
        }
    } else {
        Text(
            "Track expenses to see category movement", 
            color = screenMutedTextColor(), 
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun CategoryProgressRow(category: CategorySpend, currencyCode: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(category.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(formatCurrency(category.amount, currencyCode), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { category.share },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = Color(category.color),
            trackColor = AuroraSurface
        )
    }
}

@Composable
private fun PatternPulseRow(uiState: com.example.spendly.ui.viewmodel.InsightsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Highest Spending Category
        PatternPulseCard(
            title = "Highest Category",
            value = uiState.topCategory?.name ?: "None",
            detail = uiState.topCategory?.let { formatCurrency(it.amount, uiState.currencyCode) } ?: "No entries",
            icon = Icons.Rounded.TrendingUp,
            accentColor = AuroraPink,
            modifier = Modifier.width(160.dp)
        )

        // Frequent Category
        PatternPulseCard(
            title = "Frequent Category",
            value = uiState.frequentCategory?.name ?: "None",
            detail = uiState.frequentCategory?.let { "${it.count} transactions" } ?: "No entries",
            icon = Icons.Rounded.Repeat,
            accentColor = AuroraCyan,
            modifier = Modifier.width(160.dp)
        )

        // Spending Efficiency (Needs vs Wants)
        PatternPulseCard(
            title = "Efficiency",
            value = if (uiState.spendingEfficiency > 0) "${(uiState.spendingEfficiency * 100).toInt()}%" else "Neutral",
            detail = "Needs vs Total",
            icon = Icons.Rounded.Scale,
            accentColor = AuroraGreen,
            modifier = Modifier.width(160.dp)
        )

        // Daily Burn
        PatternPulseCard(
            title = "Daily Burn",
            value = formatCurrency(uiState.dailyAverage, uiState.currencyCode),
            detail = "Avg day outflow",
            icon = Icons.Rounded.Bolt,
            accentColor = AuroraPurple,
            modifier = Modifier.width(160.dp)
        )
    }
}

@Composable
private fun PatternPulseCard(
    title: String,
    value: String,
    detail: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        containerColor = AuroraSurface.copy(alpha = 0.5f),
        borderColor = accentColor.copy(alpha = 0.2f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(accentColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.labelSmall, color = screenMutedTextColor(), fontWeight = FontWeight.Bold)
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(detail, style = MaterialTheme.typography.labelSmall, color = accentColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

