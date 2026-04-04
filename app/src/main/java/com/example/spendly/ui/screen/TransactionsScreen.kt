package com.example.spendly.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spendly.data.local.entity.TransactionEntity
import com.example.spendly.domain.finance.TransactionListFilter
import com.example.spendly.ui.component.AdvancedTransactionRow
import com.example.spendly.ui.component.BottomContentSpacing
import com.example.spendly.ui.component.EmptyStateCard
import com.example.spendly.ui.component.ErrorStateCard
import com.example.spendly.ui.component.GlassCard
import com.example.spendly.ui.component.LoadingStateCard
import com.example.spendly.ui.component.PremiumDialog
import com.example.spendly.ui.component.ScreenHorizontalPadding
import com.example.spendly.ui.component.ScreenTopSpacing
import com.example.spendly.ui.component.SwipeToDismissItem
import com.example.spendly.ui.component.screenCardBorderColor
import com.example.spendly.ui.component.screenMutedTextColor
import com.example.spendly.ui.theme.*
import com.example.spendly.ui.viewmodel.TransactionsViewModel

@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    contentPadding: PaddingValues,
    onTransactionClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = ScreenHorizontalPadding,
            end = ScreenHorizontalPadding,
            top = contentPadding.calculateTopPadding() + ScreenTopSpacing,
            bottom = contentPadding.calculateBottomPadding() + BottomContentSpacing
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Transaction History",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Add, search, filter, edit, and delete your financial entries.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = screenMutedTextColor()
                )
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = viewModel::onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search transactions") },
                        placeholder = { Text("Search title or category...", color = screenMutedTextColor()) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AuroraCyan) },
                        trailingIcon = {
                            if (uiState.query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = screenMutedTextColor())
                                }
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AuroraCyan,
                            unfocusedBorderColor = screenCardBorderColor(),
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            cursorColor = AuroraCyan,
                            focusedLabelColor = AuroraCyan
                        )
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TransactionListFilter.entries.forEach { filter ->
                            val selected = uiState.filter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.onFilterChange(filter) },
                                label = { Text(filter.name.lowercase().replaceFirstChar { it.uppercase() }) },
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
                    Text(
                        "Filter by all entries, income, or expenses.",
                        style = MaterialTheme.typography.bodySmall,
                        color = screenMutedTextColor()
                    )
                }
            }
        }

        item {
            Card(
                onClick = { onTransactionClick(-1L) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = AuroraIndigo.copy(alpha = 0.1f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, AuroraIndigo.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).background(AuroraIndigo, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                    }
                    Text("Add transaction", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        if (uiState.isLoading) {
            item {
                LoadingStateCard(
                    title = "Loading transactions",
                    subtitle = "Fetching your latest entries and filters."
                )
            }
        } else if (uiState.errorMessage != null) {
            item {
                ErrorStateCard(
                    title = "Transactions unavailable",
                    subtitle = uiState.errorMessage ?: "We couldn't load your transactions.",
                    onAction = viewModel::retry
                )
            }
        } else if (uiState.transactions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = if (uiState.query.isEmpty()) "No transactions yet" else "No matches found",
                    subtitle = if (uiState.query.isEmpty()) "Add your first income or expense entry to start tracking." else "Try adjusting your filters or search keywords.",
                    icon = if (uiState.query.isEmpty()) Icons.Rounded.AutoAwesome else Icons.Rounded.SearchOff,
                    actionLabel = if (uiState.query.isNotEmpty()) "Reset Search" else null,
                    onAction = { viewModel.onQueryChange(""); viewModel.onFilterChange(TransactionListFilter.ALL) }
                )
            }
        } else {
            items(uiState.transactions, key = { it.transaction.id }) { transaction ->
                SwipeToDismissItem(
                    onDismiss = { transactionToDelete = transaction.transaction },
                    content = {
                        AdvancedTransactionRow(
                            transactionWithCategory = transaction,
                            onClick = { onTransactionClick(transaction.transaction.id) },
                            currencyCode = uiState.currencyCode
                        )
                    }
                )
            }
        }
    }

    if (transactionToDelete != null) {
        PremiumDialog(
            onDismissRequest = { transactionToDelete = null },
            onConfirm = {
                transactionToDelete?.let(viewModel::deleteTransaction)
                transactionToDelete = null
            },
            title = "Delete Entry?",
            text = "This action cannot be undone. Do you want to remove this record from your journal?",
            isDestructive = true,
            confirmLabel = "Delete"
        )
    }
}
