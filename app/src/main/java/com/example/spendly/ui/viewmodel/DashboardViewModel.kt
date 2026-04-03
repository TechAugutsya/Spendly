package com.example.spendly.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly.data.local.entity.TransactionEntity
import com.example.spendly.data.local.entity.TransactionWithCategory
import com.example.spendly.data.preferences.UserPreferencesRepository
import com.example.spendly.data.local.entity.GoalEntity
import com.example.spendly.data.repository.GoalRepository
import com.example.spendly.data.repository.TransactionRepository
import com.example.spendly.domain.finance.CategorySpend
import com.example.spendly.domain.finance.WeeklySpendPoint
import com.example.spendly.domain.finance.categorySpendBreakdown
import com.example.spendly.domain.finance.currentMonthNet
import com.example.spendly.domain.finance.currentNoSpendStreak
import com.example.spendly.domain.finance.previousWeeklySpend
import com.example.spendly.domain.finance.weeklySpending
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val recentTransactions: List<TransactionWithCategory> = emptyList(),
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val savingsRate: Float = 0f,
    val goalTitle: String = "Monthly savings goal",
    val goalCurrentAmount: Double = 0.0,
    val goalTargetAmount: Double = 0.0,
    val noSpendStreak: Int = 0,
    val weeklySpending: List<WeeklySpendPoint> = emptyList(),
    val weeklySpendChangeLabel: String = "Weekly comparison will appear once you add expenses.",
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val currencyCode: String = "INR"
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val goalRepository: GoalRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.getAllTransactionsWithCategory(),
        transactionRepository.getTotalIncome(),
        transactionRepository.getTotalExpense(),
        goalRepository.getAllGoals(),
        preferencesRepository.preferences
    ) { transactions, income, expense, goals, preferences ->
        val totalIncome = income ?: 0.0
        val totalExpense = expense ?: 0.0
        val totalBalance = totalIncome - totalExpense
        val activeGoal = goals.firstOrNull()
        val monthNet = transactions.currentMonthNet().coerceAtLeast(0.0)
        val currentWeekSpend = transactions.weeklySpending().takeLast(7).sumOf { it.amount }
        val previousWeekSpend = transactions.previousWeeklySpend()
        DashboardUiState(
            recentTransactions = transactions.take(5),
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            totalBalance = totalBalance,
            savingsRate = if (totalIncome > 0.0) (totalBalance / totalIncome).coerceIn(0.0, 1.0).toFloat() else 0f,
            goalTitle = activeGoal?.title ?: "Monthly savings goal",
            goalCurrentAmount = monthNet,
            goalTargetAmount = activeGoal?.targetAmount ?: 0.0,
            noSpendStreak = transactions.currentNoSpendStreak(),
            weeklySpending = transactions.weeklySpending(),
            weeklySpendChangeLabel = weeklyChangeLabel(currentWeekSpend, previousWeekSpend),
            categoryBreakdown = transactions.categorySpendBreakdown(),
            currencyCode = preferences.currencyCode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun saveGoalTarget(amount: Double) {
        viewModelScope.launch {
            val current = goalRepository.getAllGoalsSnapshot().firstOrNull()
            val updatedGoal = if (current != null) {
                current.copy(targetAmount = amount)
            } else {
                GoalEntity(
                    title = "Monthly savings goal",
                    targetAmount = amount,
                    currentAmount = 0.0,
                    icon = "goal",
                    color = 0xFF006C4C.toInt()
                )
            }
            goalRepository.insertGoal(updatedGoal)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }
    }
}

private fun weeklyChangeLabel(currentWeekSpend: Double, previousWeekSpend: Double): String {
    if (currentWeekSpend == 0.0 && previousWeekSpend == 0.0) {
        return "Log a few days of spending to compare weekly momentum."
    }
    if (previousWeekSpend == 0.0) {
        return "This is your first tracked spending week."
    }
    val change = ((currentWeekSpend - previousWeekSpend) / previousWeekSpend) * 100
    val direction = if (change <= 0) "down" else "up"
    return "${kotlin.math.abs(change).toInt()}% $direction versus last week"
}
