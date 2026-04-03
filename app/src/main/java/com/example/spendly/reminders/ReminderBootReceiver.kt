package com.example.spendly.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.spendly.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = UserPreferencesRepository(appContext).preferences.first()
            if (prefs.remindersEnabled) {
                ReminderScheduler(appContext).scheduleDailyReminder(prefs.reminderHour, prefs.reminderMinute)
            }
        }
    }
}
