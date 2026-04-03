package com.example.spendly.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly.data.preferences.ThemeMode
import com.example.spendly.data.preferences.UserPreferences
import com.example.spendly.data.preferences.UserPreferencesRepository
import com.example.spendly.data.repository.TransactionRepository
import com.example.spendly.domain.finance.formatLongDate
import com.example.spendly.reminders.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CsvExportResult(
    val uri: Uri,
    val fileName: String
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: UserPreferencesRepository,
    private val transactionRepository: TransactionRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val uiState: StateFlow<UserPreferences> = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(themeMode)
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setRemindersEnabled(enabled)
            val current = uiState.value
            if (enabled) {
                reminderScheduler.scheduleDailyReminder(current.reminderHour, current.reminderMinute)
            } else {
                reminderScheduler.cancelDailyReminder()
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.setReminderTime(hour, minute)
            if (uiState.value.remindersEnabled) {
                reminderScheduler.scheduleDailyReminder(hour, minute)
            }
        }
    }

    fun setCurrencyCode(currencyCode: String) {
        viewModelScope.launch {
            preferencesRepository.setCurrencyCode(currencyCode)
        }
    }

    fun setUserName(userName: String) {
        viewModelScope.launch {
            preferencesRepository.setUserName(userName)
        }
    }

    fun setMonthlyBudget(monthlyBudget: Double) {
        viewModelScope.launch {
            preferencesRepository.setMonthlyBudget(monthlyBudget)
        }
    }

    suspend fun exportDataToCsv(): CsvExportResult {
        val transactions = transactionRepository.getAllTransactionsWithCategory().first()
        val header = "Date,Title,Amount,Type,Category,Note,Importance\n"
        val body = transactions.joinToString("\n") { t ->
            val date = formatLongDate(t.transaction.date)
            listOf(
                date,
                t.transaction.title,
                t.transaction.amount.toString(),
                t.transaction.type.name,
                t.category?.name.orEmpty(),
                t.transaction.note.orEmpty(),
                t.transaction.importance.name
            ).joinToString(",") { csvEscape(it) }
        }
        val csv = header + body
        val fileName = "spendly-transactions.csv"
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val exportFile = File(exportDir, fileName)
        exportFile.writeText(csv)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            exportFile
        )
        return CsvExportResult(uri = uri, fileName = fileName)
    }

    fun canPostNotifications(): Boolean = reminderScheduler.canPostNotifications()
}

private fun csvEscape(value: String): String = "\"${value.replace("\"", "\"\"")}\""
