package com.example.spendly.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly.data.local.entity.CategoryEntity
import com.example.spendly.data.local.entity.TransactionEntity
import com.example.spendly.data.local.entity.TransactionType
import com.example.spendly.data.preferences.UserPreferencesRepository
import com.example.spendly.data.repository.CategoryRepository
import com.example.spendly.data.repository.TransactionRepository
import com.example.spendly.domain.finance.BASE_CURRENCY_CODE
import com.example.spendly.domain.finance.convertToBaseCurrency
import com.example.spendly.domain.finance.formatEditableAmount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTransactionUiState(
    val transactionId: Long? = null,
    val title: String = "",
    val amount: String = "",
    val date: Long = System.currentTimeMillis(),
    val originalDate: Long? = null,
    val savedDate: Long? = null,
    val categoryId: Long? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val importance: com.example.spendly.data.local.entity.TransactionImportance = com.example.spendly.data.local.entity.TransactionImportance.UNSPECIFIED,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null,
    val currencyCode: String = BASE_CURRENCY_CODE
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val transactionIdArg: Long? = savedStateHandle.get<Long>("transactionId")?.takeIf { it > 0L }

    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            transactionId = transactionIdArg,
            isEditMode = transactionIdArg != null,
            isLoading = transactionIdArg != null
        )
    )
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    val categories: StateFlow<List<CategoryEntity>> = categoryRepository.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { preferences ->
                _uiState.value = _uiState.value.copy(currencyCode = preferences.currencyCode)
            }
        }
    }

    init {
        if (transactionIdArg != null) {
            viewModelScope.launch {
                val transaction = transactionRepository.getTransactionById(transactionIdArg)
                _uiState.value = if (transaction != null) {
                    _uiState.value.copy(
                        transactionId = transaction.id,
                        title = transaction.title,
                        amount = formatEditableAmount(transaction.amount, _uiState.value.currencyCode),
                        date = transaction.date,
                        originalDate = transaction.previousDate,
                        savedDate = transaction.date,
                        categoryId = transaction.categoryId,
                        type = transaction.type,
                        importance = transaction.importance,
                        isEditMode = true,
                        isLoading = false
                    )
                } else {
                    _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "We couldn't load this transaction."
                    )
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.value = _uiState.value.copy(title = title, errorMessage = null)
    }

    fun onAmountChange(amount: String) {
        if (amount.isEmpty() || amount.toDoubleOrNull() != null) {
            _uiState.value = _uiState.value.copy(amount = amount, errorMessage = null)
        }
    }

    fun onDateChange(date: Long) {
        _uiState.value = _uiState.value.copy(date = date)
    }

    fun onCategoryChange(categoryId: Long) {
        _uiState.value = _uiState.value.copy(categoryId = categoryId)
    }

    fun onTypeChange(type: TransactionType) {
        _uiState.value = _uiState.value.copy(type = type)
    }

    fun onImportanceChange(importance: com.example.spendly.data.local.entity.TransactionImportance) {
        _uiState.value = _uiState.value.copy(importance = importance)
    }

    fun saveTransaction() {
        val currentState = _uiState.value
        val amountValue = currentState.amount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0.0) {
            _uiState.value = currentState.copy(errorMessage = "Enter a valid amount greater than zero.")
            return
        }

        val categoryIdValue = currentState.categoryId
        if (categoryIdValue == null) {
            _uiState.value = currentState.copy(errorMessage = "Choose a category to continue.")
            return
        }

        viewModelScope.launch {
            val baseAmount = convertToBaseCurrency(amountValue, currentState.currencyCode)
            val existingTransaction = if (currentState.transactionId != null) {
                transactionRepository.getTransactionById(currentState.transactionId)
            } else {
                null
            }
            val transaction = TransactionEntity(
                id = currentState.transactionId ?: 0L,
                title = currentState.title.ifBlank { "Untitled" },
                amount = baseAmount,
                date = currentState.date,
                previousDate = existingTransaction?.let { existing ->
                    if (existing.date != currentState.date) existing.date else existing.previousDate
                },
                categoryId = categoryIdValue,
                type = currentState.type,
                importance = currentState.importance
            )
            if (currentState.isEditMode) {
                transactionRepository.updateTransaction(transaction)
            } else {
                transactionRepository.insertTransaction(transaction)
            }
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }

    fun resetSaveState() {
        _uiState.value = _uiState.value.copy(isSaved = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun deleteTransaction() {
        val id = _uiState.value.transactionId ?: return
        viewModelScope.launch {
            transactionRepository.deleteTransactionById(id)
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }
}
