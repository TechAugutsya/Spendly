package com.example.spendly.ui.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly.data.preferences.UserPreferencesRepository
import com.example.spendly.data.repository.TransactionRepository
import com.example.spendly.domain.finance.CategorySpend
import com.example.spendly.domain.finance.MonthlyTrendPoint
import com.example.spendly.domain.finance.WeeklySpendPoint
import com.example.spendly.domain.finance.asLocalDate
import com.example.spendly.domain.finance.categorySpendBreakdown
import com.example.spendly.domain.finance.currentNoSpendStreak
import com.example.spendly.domain.finance.formatCurrency
import com.example.spendly.domain.finance.importanceBreakdown
import com.example.spendly.domain.finance.monthlyTrend
import com.example.spendly.domain.finance.mostFrequentCategory
import com.example.spendly.domain.finance.previousWeeklySpend
import com.example.spendly.domain.finance.spendingEfficiency
import com.example.spendly.domain.finance.weeklySpending
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class InsightsUiState(
    val topCategory: CategorySpend? = null,
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val biggestExpenseLabel: String = "No spending yet",
    val weekComparison: String = "Add a few transactions to unlock pattern detection.",
    val currentWeekSpend: Double = 0.0,
    val previousWeekSpend: Double = 0.0,
    val monthlyTrend: List<MonthlyTrendPoint> = emptyList(),
    val weeklySpending: List<WeeklySpendPoint> = emptyList(),
    val noSpendStreak: Int = 0,
    val dailyAverage: Double = 0.0,
    val frequentCategory: com.example.spendly.domain.finance.CategoryFrequency? = null,
    val importanceBreakdown: Map<com.example.spendly.data.local.entity.TransactionImportance, Float> = emptyMap(),
    val spendingEfficiency: Float = 0f,
    val currencyCode: String = "INR",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class InsightsViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val refreshSignal = MutableStateFlow(0)

    @RequiresApi(Build.VERSION_CODES.O)
    val uiState: StateFlow<InsightsUiState> = refreshSignal.flatMapLatest {
        flow {
            emit(InsightsUiState(isLoading = true))
            emitAll(
                combine(
                    transactionRepository.getAllTransactionsWithCategory(),
                    preferencesRepository.preferences
                ) { transactions, preferences ->
                    val categories = transactions.categorySpendBreakdown(limit = 6)
                    val topCategory = categories.firstOrNull()
                    val currentWeekSpend = transactions.weeklySpending().sumOf { it.amount }
                    val previousWeekSpend = transactions.previousWeeklySpend()
                    val dailyAverage = if (transactions.isNotEmpty()) {
                        val expenses = transactions.filter { it.transaction.type == com.example.spendly.data.local.entity.TransactionType.EXPENSE }
                        if (expenses.isNotEmpty()) {
                            val sum = expenses.sumOf { it.transaction.amount }
                            val earliest = expenses.minOf { it.transaction.date }.asLocalDate()
                            val days = java.time.temporal.ChronoUnit.DAYS.between(earliest, java.time.LocalDate.now()).coerceAtLeast(1)
                            sum / days
                        } else 0.0
                    } else 0.0

                    InsightsUiState(
                        topCategory = topCategory,
                        categoryBreakdown = categories,
                        biggestExpenseLabel = topCategory?.let {
                            "${it.name} leads with ${formatCurrency(it.amount, preferences.currencyCode)}"
                        } ?: "Track your first expense to see category leaders.",
                        weekComparison = buildWeekComparison(currentWeekSpend, previousWeekSpend, preferences.currencyCode),
                        currentWeekSpend = currentWeekSpend,
                        previousWeekSpend = previousWeekSpend,
                        monthlyTrend = transactions.monthlyTrend(),
                        weeklySpending = transactions.weeklySpending(),
                        noSpendStreak = transactions.currentNoSpendStreak(),
                        dailyAverage = dailyAverage,
                        frequentCategory = transactions.mostFrequentCategory(),
                        importanceBreakdown = transactions.importanceBreakdown(),
                        spendingEfficiency = transactions.spendingEfficiency(),
                        currencyCode = preferences.currencyCode,
                        isLoading = false
                    )
                }
                    .catch { throwable ->
                        emit(
                            InsightsUiState(
                                isLoading = false,
                                errorMessage = throwable.message ?: "We couldn't load your insights."
                            )
                        )
                    }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InsightsUiState()
    )

    fun retry() {
        refreshSignal.value += 1
    }
}

private fun buildWeekComparison(currentWeekSpend: Double, previousWeekSpend: Double, currencyCode: String): String {
    if (currentWeekSpend == 0.0 && previousWeekSpend == 0.0) {
        return "Add some daily activity and Spendly will compare weekly movement."
    }
    if (previousWeekSpend == 0.0) {
        return "This is your first full tracked week."
    }
    val difference = currentWeekSpend - previousWeekSpend
    val direction = if (difference <= 0) "less" else "more"
    return "${formatCurrency(kotlin.math.abs(difference), currencyCode)} $direction than last week"
}
