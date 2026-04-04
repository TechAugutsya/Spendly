package com.example.spendly.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.spendly.MainActivity
import com.example.spendly.R
import com.example.spendly.data.preferences.UserPreferencesRepository
import com.example.spendly.ui.theme.AuroraCyan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        createChannel(context)
        val openAppIntent = PendingIntent.getActivity(
            context,
            2001,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val addTransactionIntent = PendingIntent.getActivity(
            context,
            2002,
            Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_OPEN_EDITOR, true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Your daily money check-in is ready")
            .setContentText("Capture today's spending, keep your streak alive, and refresh Spendly's insights.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Take 30 seconds to log today's spending, protect your no-spend streak, and keep your dashboard perfectly up to date.")
                    .setBigContentTitle("Your daily money check-in is ready")
                    .setSummaryText("Spendly reminder")
            )
            .setSubText("Spendly reminder")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setColor(AuroraCyan.value.toInt())
            .setContentIntent(openAppIntent)
            .addAction(0, "Add now", addTransactionIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(7001, notification)

        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = UserPreferencesRepository(appContext).preferences.first()
            if (prefs.remindersEnabled) {
                ReminderScheduler(appContext).scheduleDailyReminder(prefs.reminderHour, prefs.reminderMinute)
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "daily_finance_reminders"

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "Spendly reminders",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Daily reminders to log expenses and review goals"
                    }
                )
            }
        }
    }
}
