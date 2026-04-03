package com.example.spendly.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendly.data.preferences.ThemeMode
import com.example.spendly.domain.finance.supportedCurrencies
import com.example.spendly.ui.component.BottomContentSpacing
import com.example.spendly.ui.component.ScreenHorizontalPadding
import com.example.spendly.ui.component.ScreenTopSpacing
import com.example.spendly.ui.component.screenCardBorderColor
import com.example.spendly.ui.component.screenContainerColor
import com.example.spendly.ui.component.screenMutedTextColor
import com.example.spendly.ui.theme.*
import com.example.spendly.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    contentPadding: PaddingValues,
    onRequestNotificationPermission: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val canPostNotifications = viewModel.canPostNotifications()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showReminderTimePicker by remember { mutableStateOf(false) }
    var exportStatus by remember { mutableStateOf<String?>(null) }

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
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Preferences", style = MaterialTheme.typography.labelMedium, color = AuroraCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Account & Setup", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            }
        }

        item {
            SettingsCard(
                title = "Journal Profile",
                subtitle = "Personalize your experience and set financial guardrails."
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = uiState.userName,
                        onValueChange = viewModel::setUserName,
                        label = { Text("Display Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AuroraCyan, unfocusedBorderColor = screenCardBorderColor())
                    )
                    OutlinedTextField(
                        value = uiState.monthlyBudget.toString(),
                        onValueChange = { val value = it.toDoubleOrNull() ?: 0.0; viewModel.setMonthlyBudget(value) },
                        label = { Text("Monthly Budget Guide (${uiState.currencyCode})") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AuroraCyan, unfocusedBorderColor = screenCardBorderColor())
                    )
                    Text(
                        "Use this as your personal monthly spending guide while reviewing your trends and habits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = screenMutedTextColor()
                    )
                }
            }
        }

        item {
            SettingsCard(
                title = "Appearance",
                subtitle = "Choose how Spendly should look on your device."
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = uiState.themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraCyan,
                                selectedLabelColor = AuroraSurface,
                                labelColor = screenMutedTextColor(),
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ),
                            border = null
                        )
                    }
                }
            }
        }

        item {
            SettingsCard(
                title = "Currency Configuration",
                subtitle = "Choose your primary reporting currency. All charts and goals will update immediately."
            ) {
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    supportedCurrencies.forEach { currency ->
                        val selected = uiState.currencyCode == currency.code
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setCurrencyCode(currency.code) },
                            label = { Text(currency.code) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraCyan,
                                selectedLabelColor = AuroraSurface
                            ),
                            border = null
                        )
                    }
                }
            }
        }

        item {
            SettingsCard(
                title = "System Reminders",
                subtitle = if (canPostNotifications) "Get a gentle nudge to record your daily spending." else "Enable notification permission to track your habits better."
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (uiState.remindersEnabled) "Reminders Active" else "Reminders Muted",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (uiState.remindersEnabled) AuroraGreen else screenMutedTextColor()
                    )
                    Switch(
                        checked = uiState.remindersEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !canPostNotifications) onRequestNotificationPermission()
                            else viewModel.setRemindersEnabled(enabled)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = AuroraGreen, checkedTrackColor = AuroraGreen.copy(alpha = 0.2f))
                    )
                }

                if (uiState.remindersEnabled) {
                    OutlinedButton(
                        onClick = { showReminderTimePicker = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                    ) {
                        Text(
                            "Reminder time: ${formatReminderTime(uiState.reminderHour, uiState.reminderMinute)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            SettingsCard(
                title = "Data & Maintenance",
                subtitle = "Manage your financial records and export data for external use."
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            exportStatus = null
                            coroutineScope.launch {
                                runCatching {
                                    val export = viewModel.exportDataToCsv()
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_STREAM, export.uri)
                                        putExtra(Intent.EXTRA_SUBJECT, export.fileName)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Share transaction export")
                                    )
                                    exportStatus = "CSV prepared and ready to share."
                                }.onFailure {
                                    exportStatus = "We couldn't export your data right now."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraIndigo)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export to CSV", fontWeight = FontWeight.Bold)
                    }

                    exportStatus?.let { status ->
                        Text(
                            status,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (status.contains("ready")) AuroraGreen else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, screenCardBorderColor())
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(20.dp))
                        Text("Privacy & Offline-First", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Spendly is built with a strictly local-first approach using SQLite and Room. Your data never leaves your device, and all analytics run on-device for maximum privacy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = screenMutedTextColor(),
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }

    if (showReminderTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.reminderHour,
            initialMinute = uiState.reminderMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showReminderTimePicker = false },
            title = { Text("Choose reminder time", fontWeight = FontWeight.Bold) },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReminderTime(timePickerState.hour, timePickerState.minute)
                    showReminderTimePicker = false
                }) {
                    Text("Save", color = AuroraCyan, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReminderTimePicker = false }) {
                    Text("Cancel", color = screenMutedTextColor())
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = screenContainerColor()),
        border = androidx.compose.foundation.BorderStroke(1.dp, screenCardBorderColor())
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = screenMutedTextColor())
            }
            content()
        }
    }
}

private fun formatReminderTime(hour: Int, minute: Int): String {
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val period = if (hour >= 12) "PM" else "AM"
    return String.format("%d:%02d %s", displayHour, minute, period)
}
