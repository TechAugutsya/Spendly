package com.example.spendly.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly.data.local.entity.TransactionEntity
import com.example.spendly.data.local.entity.TransactionWithCategory
import com.example.spendly.data.preferences.UserPreferencesRepository
import com.example.spendly.data.repository.TransactionRepository
import com.example.spendly.domain.finance.TransactionListFilter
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

data class TransactionsUiState(
    val query: String = "",
    val filter: TransactionListFilter = TransactionListFilter.ALL,
    val transactions: List<TransactionWithCategory> = emptyList(),
    val totalCount: Int = 0,
    val currencyCode: String = "INR",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(TransactionListFilter.ALL)
    private val refreshSignal = MutableStateFlow(0)

    val uiState: StateFlow<TransactionsUiState> = refreshSignal.flatMapLatest {
        flow {
            emit(
                TransactionsUiState(
                    query = query.value,
                    filter = filter.value,
                    isLoading = true,
                    errorMessage = null
                )
            )
            emitAll(
                combine(
                    transactionRepository.getAllTransactionsWithCategory(),
                    query,
                    filter,
                    preferencesRepository.preferences
                ) { transactions, currentQuery, currentFilter, preferences ->
                    val filtered = transactions.filter { transaction ->
                        val matchesFilter = when (currentFilter) {
                            TransactionListFilter.ALL -> true
                            TransactionListFilter.INCOME -> transaction.transaction.type.name == TransactionListFilter.INCOME.name
                            TransactionListFilter.EXPENSE -> transaction.transaction.type.name == TransactionListFilter.EXPENSE.name
                        }
                        val matchesQuery = currentQuery.isBlank() ||
                            transaction.transaction.title.contains(currentQuery, ignoreCase = true) ||
                            transaction.category?.name.orEmpty().contains(currentQuery, ignoreCase = true)
                        matchesFilter && matchesQuery
                    }
                    TransactionsUiState(
                        query = currentQuery,
                        filter = currentFilter,
                        transactions = filtered,
                        totalCount = transactions.size,
                        currencyCode = preferences.currencyCode,
                        isLoading = false
                    )
                }
                    .catch { throwable ->
                        emit(
                            TransactionsUiState(
                                query = query.value,
                                filter = filter.value,
                                isLoading = false,
                                errorMessage = throwable.message ?: "We couldn't load your transactions."
                            )
                        )
                    }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterChange(value: TransactionListFilter) {
        filter.value = value
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }
    }

    fun retry() {
        refreshSignal.value += 1
    }
}
