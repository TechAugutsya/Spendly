package com.example.spendly.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendly.data.local.entity.TransactionType
import com.example.spendly.domain.finance.formatShortDate
import com.example.spendly.domain.finance.getIconForName
import com.example.spendly.ui.component.GlassCard
import com.example.spendly.ui.component.ScreenHorizontalPadding
import com.example.spendly.ui.component.PremiumDialog
import com.example.spendly.ui.component.screenCardBorderColor
import com.example.spendly.ui.component.screenMutedTextColor
import com.example.spendly.ui.theme.*
import com.example.spendly.ui.viewmodel.AddTransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: AddTransactionViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val categories by viewModel.categories.collectAsState()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val snackbars = remember { SnackbarHostState() }

    val hasChanges = uiState.amount != "0" && uiState.amount.isNotEmpty() || uiState.title.isNotEmpty()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.resetSaveState()
            onBackClick()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbars.showSnackbar(message)
            viewModel.clearError()
        }
    }

    val handleBack = {
        if (hasChanges && !uiState.isEditMode) {
            showDiscardConfirm = true
        } else {
            onBackClick()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        if (uiState.isEditMode) "Edit Transaction" else "Add Transaction",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AuroraCyan)
                    }
                },
                actions = {
                    if (uiState.isEditMode) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = AuroraPink)
                        }
                    }
                },
                windowInsets = WindowInsets.statusBars
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbars) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AuroraCyan)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = ScreenHorizontalPadding),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                GlassCard(
                    modifier = Modifier.padding(top = 16.dp),
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "AMOUNT (${uiState.currencyCode})",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyan,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Enter the amount for this transaction",
                            style = MaterialTheme.typography.bodySmall,
                            color = screenMutedTextColor()
                        )
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                            if (uiState.amount.isEmpty()) {
                                Text(
                                    "0.00",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 64.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    textAlign = TextAlign.Center
                                )
                            }
                            androidx.compose.foundation.text.BasicTextField(
                                value = uiState.amount,
                                onValueChange = viewModel::onAmountChange,
                                textStyle = MaterialTheme.typography.displayLarge.copy(
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 64.sp
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(AuroraCyan)
                            )
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            TransactionType.entries.forEachIndexed { index, type ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = TransactionType.entries.size),
                                    onClick = { viewModel.onTypeChange(type) },
                                    selected = uiState.type == type,
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = if (type == TransactionType.INCOME) AuroraGreen.copy(alpha = 0.2f) else ErrorDark.copy(alpha = 0.2f),
                                        activeContentColor = if (type == TransactionType.INCOME) AuroraGreen else ErrorDark,
                                        inactiveContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        inactiveContentColor = screenMutedTextColor()
                                    )
                                ) {
                                    Text(type.name.lowercase().replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Spending intent", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Optional: mark whether this was a need or a want.",
                            style = MaterialTheme.typography.bodySmall,
                            color = screenMutedTextColor()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            com.example.spendly.data.local.entity.TransactionImportance.entries.forEach { importance ->
                                if (importance != com.example.spendly.data.local.entity.TransactionImportance.UNSPECIFIED) {
                                    val selected = uiState.importance == importance
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (selected) AuroraCyan.copy(alpha = 0.15f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) AuroraCyan.copy(alpha = 0.5f) else screenCardBorderColor(),
                                                RoundedCornerShape(16.dp)
                                            )
                                            .clickable { viewModel.onImportanceChange(importance) }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            importance.name.lowercase().replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) AuroraCyan else screenMutedTextColor()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = uiState.title,
                            onValueChange = viewModel::onTitleChange,
                            placeholder = { Text("What was this transaction for?", color = screenMutedTextColor()) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            singleLine = true,
                            colors = editorFieldColors()
                        )
                    }
                }
            }

            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        androidx.compose.foundation.layout.FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            categories.forEach { category ->
                                val selected = uiState.categoryId == category.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (selected) Color(category.color).copy(alpha = 0.18f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) Color(category.color).copy(alpha = 0.4f) else screenCardBorderColor(),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable { viewModel.onCategoryChange(category.id) }
                                        .padding(horizontal = 18.dp, vertical = 12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(
                                            getIconForName(category.icon),
                                            contentDescription = null,
                                            tint = if (selected) Color(category.color) else screenMutedTextColor(),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            category.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else screenMutedTextColor()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (uiState.isEditMode) "Tap below to update the transaction date. We'll show the previous and edited dates when they differ."
                            else "Tap the field below to choose a transaction date.",
                            style = MaterialTheme.typography.bodySmall,
                            color = screenMutedTextColor()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { showDatePicker = true }
                        ) {
                        OutlinedTextField(
                            value = formatShortDate(uiState.date),
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                                label = { Text("Transaction date") },
                                placeholder = { Text("Select a date") },
                                trailingIcon = {
                                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = AuroraCyan)
                                },
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = editorFieldColors()
                            )
                        }
                        val originalDate = uiState.originalDate
                        val savedDate = uiState.savedDate
                        if (uiState.isEditMode && savedDate != null) {
                            val dateChanged = savedDate != uiState.date
                            val leftLabel = if (originalDate != null) "Previous" else "Saved"
                            val leftValue = formatShortDate(originalDate ?: savedDate)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DateStatePill(
                                    label = leftLabel,
                                    value = leftValue,
                                    accentColor = if (originalDate != null) screenMutedTextColor() else AuroraCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                DateStatePill(
                                    label = if (dateChanged) "Edited" else "Current",
                                    value = formatShortDate(uiState.date),
                                    accentColor = if (dateChanged) AuroraGreen else AuroraCyan,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = viewModel::saveTransaction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(top = 4.dp),
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraIndigo)
                ) {
                    Text(
                        text = if (uiState.isEditMode) "Save Transaction" else "Add Transaction",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = uiState.date)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let(viewModel::onDateChange)
                    showDatePicker = false
                }) { Text("Confirm", color = AuroraCyan) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showDeleteConfirm) {
        PremiumDialog(
            onDismissRequest = { showDeleteConfirm = false },
            onConfirm = {
                viewModel.deleteTransaction()
                showDeleteConfirm = false
            },
            title = "Delete Record?",
            text = "This entry will be permanently removed from your history.",
            confirmLabel = "Delete",
            isDestructive = true
        )
    }

    if (showDiscardConfirm) {
        PremiumDialog(
            onDismissRequest = { showDiscardConfirm = false },
            onConfirm = onBackClick,
            title = "Discard Entry?",
            text = "You have unsaved changes. Are you sure you want to discard this record?",
            confirmLabel = "Discard",
            isDestructive = true
        )
    }
}

@Composable
private fun editorFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AuroraCyan,
    unfocusedBorderColor = screenCardBorderColor(),
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    disabledTextColor = MaterialTheme.colorScheme.onSurface,
    disabledBorderColor = screenCardBorderColor(),
    disabledLabelColor = screenMutedTextColor(),
    disabledTrailingIconColor = AuroraCyan,
    focusedLabelColor = AuroraCyan,
    unfocusedLabelColor = screenMutedTextColor(),
    cursorColor = AuroraCyan
)

@Composable
private fun DateStatePill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}
