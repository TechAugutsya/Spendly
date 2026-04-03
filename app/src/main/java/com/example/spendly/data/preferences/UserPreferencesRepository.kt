package com.example.spendly.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val currencyCode: String = "INR",
    val userName: String = "Elite User",
    val monthlyBudget: Double = 50000.0
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ThemeMode = stringPreferencesKey("theme_mode")
        val RemindersEnabled = booleanPreferencesKey("reminders_enabled")
        val ReminderHour = intPreferencesKey("reminder_hour")
        val ReminderMinute = intPreferencesKey("reminder_minute")
        val CurrencyCode = stringPreferencesKey("currency_code")
        val UserName = stringPreferencesKey("user_name")
        val MonthlyBudget = doublePreferencesKey("monthly_budget")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.ThemeMode]
                ?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
                ?: ThemeMode.SYSTEM,
            remindersEnabled = prefs[Keys.RemindersEnabled] ?: false,
            reminderHour = prefs[Keys.ReminderHour] ?: 20,
            reminderMinute = prefs[Keys.ReminderMinute] ?: 0,
            currencyCode = prefs[Keys.CurrencyCode] ?: "INR",
            userName = prefs[Keys.UserName] ?: "Elite User",
            monthlyBudget = prefs[Keys.MonthlyBudget] ?: 50000.0
        )
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { it[Keys.ThemeMode] = themeMode.name }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RemindersEnabled] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.ReminderHour] = hour
            it[Keys.ReminderMinute] = minute
        }
    }

    suspend fun setCurrencyCode(currencyCode: String) {
        context.dataStore.edit { it[Keys.CurrencyCode] = currencyCode }
    }

    suspend fun setUserName(userName: String) {
        context.dataStore.edit { it[Keys.UserName] = userName }
    }

    suspend fun setMonthlyBudget(monthlyBudget: Double) {
        context.dataStore.edit { it[Keys.MonthlyBudget] = monthlyBudget }
    }
}
