package com.example.spendly.ui.component

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendly.data.local.entity.TransactionType
import com.example.spendly.data.local.entity.TransactionWithCategory
import com.example.spendly.domain.finance.formatCurrency
import com.example.spendly.domain.finance.formatShortDate
import com.example.spendly.domain.finance.getIconForName
import com.example.spendly.ui.theme.*

val ScreenHorizontalPadding = 20.dp
val ScreenTopSpacing = 20.dp
val BottomContentSpacing = 112.dp

@Composable
fun screenContainerColor(): Color =
    MaterialTheme.colorScheme.surface.copy(alpha = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) 0.78f else 0.98f)

@Composable
fun screenCardBorderColor(): Color =
    MaterialTheme.colorScheme.outline.copy(alpha = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) 0.28f else 0.14f)

@Composable
fun screenMutedTextColor(): Color =
    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    containerColor: Color = screenContainerColor(),
    borderColor: Color = screenCardBorderColor(),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            content()
        }
    }
}

@Composable
fun AdvancedTransactionRow(
    transactionWithCategory: TransactionWithCategory,
    onClick: () -> Unit,
    currencyCode: String
) {
    val transaction = transactionWithCategory.transaction
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedText = screenMutedTextColor()
    val containerColor = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
        surface.copy(alpha = 0.94f)
    } else {
        Color.White
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .background(containerColor)
            .border(1.dp, screenCardBorderColor(), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = getIconForName(transactionWithCategory.category?.icon),
                contentDescription = null,
                tint = transactionWithCategory.category?.color?.let(::Color) ?: AuroraCyan,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                transaction.title, 
                style = MaterialTheme.typography.titleMedium, 
                fontWeight = FontWeight.SemiBold,
                color = onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                transactionWithCategory.category?.name ?: "General", 
                style = MaterialTheme.typography.bodySmall, 
                color = mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = (if (transaction.type == TransactionType.EXPENSE) "-" else "+") + formatCurrency(transaction.amount, currencyCode),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (transaction.type == TransactionType.EXPENSE) onSurface else AuroraGreen,
                maxLines = 1
            )
            Text(
                text = formatShortDate(transaction.date),
                style = MaterialTheme.typography.labelSmall,
                color = mutedText
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String, 
    subtitle: String, 
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(AuroraSurfaceLighter.copy(alpha = 0.4f), CircleShape), 
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, 
                contentDescription = null, 
                tint = AuroraCyan.copy(alpha = 0.4f),
                modifier = Modifier.size(36.dp)
            )
        }
        Text(
            title, 
            style = MaterialTheme.typography.titleLarge, 
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            subtitle, 
            style = MaterialTheme.typography.bodyMedium, 
            color = screenMutedTextColor(), 
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = AuroraCyan, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LoadingStateCard(
    title: String = "Loading",
    subtitle: String = "Fetching the latest data for this screen."
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CircularProgressIndicator(color = AuroraCyan)
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = screenMutedTextColor(),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
fun ErrorStateCard(
    title: String = "Something went wrong",
    subtitle: String,
    actionLabel: String = "Try Again",
    onAction: () -> Unit
) {
    EmptyStateCard(
        title = title,
        subtitle = subtitle,
        icon = Icons.Rounded.ErrorOutline,
        actionLabel = actionLabel,
        onAction = onAction
    )
}

@Composable
fun PremiumDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    title: String,
    text: String,
    confirmLabel: String = "Confirm",
    dismissLabel: String = "Cancel",
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
        text = { Text(text, color = screenMutedTextColor()) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (isDestructive) ErrorDark else AuroraCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(dismissLabel, color = screenMutedTextColor())
            }
        },
        shape = RoundedCornerShape(28.dp)
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDismissItem(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onDismiss()
                false
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromEndToStart = true,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val isDismissing = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
            val progress = dismissState.progress
            val revealProgress = progress.coerceIn(0f, 1f)
            val pillAlpha by animateFloatAsState(
                targetValue = if (revealProgress > 0.08f || isDismissing) 1f else 0f,
                animationSpec = tween(180),
                label = "pillAlpha"
            )
            val pillOffset by animateDpAsState(
                targetValue = if (revealProgress > 0.22f || isDismissing) 0.dp else 18.dp,
                animationSpec = tween(220),
                label = "pillOffset"
            )

            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (revealProgress > 0.08f || isDismissing) {
                    Surface(
                        color = ErrorDark.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .offset(x = pillOffset)
                            .alpha(pillAlpha)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(Color.White.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = Color.White,
                                    modifier = Modifier.scale(0.94f + (revealProgress * 0.12f))
                                )
                            }
                            AnimatedVisibility(
                                visible = revealProgress > 0.48f,
                                enter = fadeIn() + expandHorizontally(),
                                exit = fadeOut() + shrinkHorizontally()
                            ) {
                                Text(
                                    "Delete",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    ) {
        content()
    }
}
