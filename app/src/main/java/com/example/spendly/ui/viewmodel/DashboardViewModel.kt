package com.example.spendly.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly.data.local.entity.GoalEntity
import com.example.spendly.data.preferences.UserPreferencesRepository
import com.example.spendly.data.repository.GoalRepository
import com.example.spendly.data.repository.TransactionRepository
import com.example.spendly.domain.finance.CategorySpend
import com.example.spendly.domain.finance.categorySpendBreakdown
import com.example.spendly.domain.finance.WeeklySpendPoint
import com.example.spendly.domain.finance.currentMonthNet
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
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val goalTitle: String = "Monthly savings goal",
    val goalCurrentAmount: Double = 0.0,
    val goalTargetAmount: Double = 0.0,
    val weeklySpending: List<WeeklySpendPoint> = emptyList(),
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val currencyCode: String = "INR",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val goalRepository: GoalRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val refreshSignal = MutableStateFlow(0)

    val uiState: StateFlow<DashboardUiState> = refreshSignal.flatMapLatest {
        flow {
            emit(DashboardUiState(isLoading = true))
            emitAll(
                combine(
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
                    DashboardUiState(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        totalBalance = totalBalance,
                        goalTitle = activeGoal?.title ?: "Monthly savings goal",
                        goalCurrentAmount = monthNet,
                        goalTargetAmount = activeGoal?.targetAmount ?: 0.0,
                        weeklySpending = transactions.weeklySpending(),
                        categoryBreakdown = transactions.categorySpendBreakdown(limit = 4),
                        currencyCode = preferences.currencyCode,
                        isLoading = false
                    )
                }
                    .catch { throwable ->
                        emit(
                            DashboardUiState(
                                isLoading = false,
                                errorMessage = throwable.message ?: "We couldn't load the dashboard."
                            )
                        )
                    }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun retry() {
        refreshSignal.value += 1
    }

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
}
