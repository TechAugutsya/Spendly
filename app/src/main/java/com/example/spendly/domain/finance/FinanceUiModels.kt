package com.example.spendly.domain.finance

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalMall
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.spendly.data.local.entity.TransactionType
import com.example.spendly.data.local.entity.TransactionWithCategory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class CategorySpend(
    val name: String,
    val amount: Double,
    val color: Int,
    val share: Float
)

data class WeeklySpendPoint(
    val label: String,
    val amount: Double
)

data class CategoryFrequency(
    val name: String,
    val count: Int,
    val color: Int
)

data class MonthlyTrendPoint(
    val label: String,
    val income: Double,
    val expense: Double,
    val net: Double,
    val transactionCount: Int
)

enum class TransactionListFilter {
    ALL,
    INCOME,
    EXPENSE
}

data class SupportedCurrency(
    val code: String,
    val label: String
)

const val BASE_CURRENCY_CODE = "INR"

val supportedCurrencies = listOf(
    SupportedCurrency("INR", "Indian Rupee"),
    SupportedCurrency("USD", "US Dollar"),
    SupportedCurrency("EUR", "Euro"),
    SupportedCurrency("GBP", "British Pound"),
    SupportedCurrency("JPY", "Japanese Yen"),
    SupportedCurrency("AED", "UAE Dirham")
)

private val currencyRatesFromInr = mapOf(
    "INR" to 1.0,
    "USD" to 0.012,
    "EUR" to 0.011,
    "GBP" to 0.0095,
    "JPY" to 1.81,
    "AED" to 0.044
)

fun convertFromBaseCurrency(amountInBase: Double, currencyCode: String): Double {
    val rate = currencyRatesFromInr[currencyCode] ?: 1.0
    return amountInBase * rate
}

fun convertToBaseCurrency(displayAmount: Double, currencyCode: String): Double {
    val rate = currencyRatesFromInr[currencyCode] ?: 1.0
    return if (rate == 0.0) displayAmount else displayAmount / rate
}

fun formatCurrency(amountInBase: Double, currencyCode: String = BASE_CURRENCY_CODE): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    formatter.currency = java.util.Currency.getInstance(currencyCode)
    return formatter.format(convertFromBaseCurrency(amountInBase, currencyCode))
}

fun formatCurrencyOneDecimal(amountInBase: Double, currencyCode: String = BASE_CURRENCY_CODE): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    formatter.currency = java.util.Currency.getInstance(currencyCode)
    formatter.minimumFractionDigits = 1
    formatter.maximumFractionDigits = 1
    return formatter.format(convertFromBaseCurrency(amountInBase, currencyCode))
}

fun formatCurrencyTwoDecimal(amountInBase: Double, currencyCode: String = BASE_CURRENCY_CODE): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    formatter.currency = java.util.Currency.getInstance(currencyCode)
    formatter.minimumFractionDigits = 2
    formatter.maximumFractionDigits = 2
    return formatter.format(convertFromBaseCurrency(amountInBase, currencyCode))
}

fun formatEditableAmount(amountInBase: Double, currencyCode: String): String {
    val converted = convertFromBaseCurrency(amountInBase, currencyCode)
    return if (converted % 1.0 == 0.0) converted.toInt().toString() else "%.2f".format(Locale.US, converted)
}

fun formatShortDate(timestamp: Long): String = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))

fun formatLongDate(timestamp: Long): String = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))

fun formatPercent(value: Float): String = "${(value * 100).roundToInt()}%"

fun getIconForName(name: String?): ImageVector {
    return when (name) {
        "restaurant" -> Icons.Rounded.Fastfood
        "directions_car" -> Icons.Rounded.DirectionsCar
        "shopping_cart" -> Icons.Rounded.LocalMall
        "movie" -> Icons.Rounded.Movie
        "medical_services" -> Icons.Rounded.MedicalServices
        "payments" -> Icons.Rounded.Payments
        "goal" -> Icons.Rounded.Flag
        "more_horiz" -> Icons.Rounded.MoreHoriz
        else -> Icons.AutoMirrored.Rounded.Help
    }
}

fun List<TransactionWithCategory>.sumFor(type: TransactionType): Double =
    asSequence()
        .filter { it.transaction.type == type }
        .sumOf { it.transaction.amount }

@RequiresApi(Build.VERSION_CODES.O)
fun List<TransactionWithCategory>.currentMonthNet(): Double {
    val currentMonth = YearMonth.now()
    return asSequence()
        .filter { it.transaction.date.asLocalDate().let(YearMonth::from) == currentMonth }
        .sumOf {
            if (it.transaction.type == TransactionType.INCOME) it.transaction.amount else -it.transaction.amount
        }
}

fun List<TransactionWithCategory>.categorySpendBreakdown(limit: Int = 4): List<CategorySpend> {
    val expenses = filter { it.transaction.type == TransactionType.EXPENSE }
    val total = expenses.sumOf { it.transaction.amount }
    if (total <= 0.0) return emptyList()

    return expenses
        .groupBy { it.category?.id ?: -1L }
        .map { (_, items) ->
            val amount = items.sumOf { it.transaction.amount }
            val first = items.first()
            CategorySpend(
                name = first.category?.name ?: "Uncategorized",
                amount = amount,
                color = first.category?.color ?: 0xFF607D8B.toInt(),
                share = (amount / total).toFloat()
            )
        }
        .sortedByDescending { it.amount }
        .take(limit)
}

@RequiresApi(Build.VERSION_CODES.O)
fun List<TransactionWithCategory>.weeklySpending(): List<WeeklySpendPoint> {
    val today = LocalDate.now()
    return (6 downTo 0).map { daysAgo ->
        val date = today.minusDays(daysAgo.toLong())
        val amount = asSequence()
            .filter {
                it.transaction.type == TransactionType.EXPENSE && it.transaction.date.asLocalDate() == date
            }
            .sumOf { it.transaction.amount }
        WeeklySpendPoint(
            label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
            amount = amount
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun List<TransactionWithCategory>.previousWeeklySpend(): Double {
    val start = LocalDate.now().minusDays(13)
    val end = LocalDate.now().minusDays(7)
    return asSequence()
        .filter {
            it.transaction.type == TransactionType.EXPENSE &&
                it.transaction.date.asLocalDate().let { date -> !date.isBefore(start) && !date.isAfter(end) }
        }
        .sumOf { it.transaction.amount }
}

@RequiresApi(Build.VERSION_CODES.O)
fun List<TransactionWithCategory>.monthlyTrend(): List<MonthlyTrendPoint> {
    val currentMonth = YearMonth.now()
    return (5 downTo 0).map { monthsAgo ->
        val month = currentMonth.minusMonths(monthsAgo.toLong())
        val monthlyItems = filter { YearMonth.from(it.transaction.date.asLocalDate()) == month }
        val income = monthlyItems
            .filter { it.transaction.type == TransactionType.INCOME }
            .sumOf { it.transaction.amount }
        val expense = monthlyItems
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        MonthlyTrendPoint(
            label = month.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
            income = income,
            expense = expense,
            net = income - expense,
            transactionCount = monthlyItems.size
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun List<TransactionWithCategory>.currentNoSpendStreak(): Int {
    val expenseDays = filter { it.transaction.type == TransactionType.EXPENSE }
        .map { it.transaction.date.asLocalDate() }
        .toSet()

    var streak = 0
    var cursor = LocalDate.now()
    while (!expenseDays.contains(cursor)) {
        streak += 1
        cursor = cursor.minusDays(1)
        if (streak >= 60) break
    }
    return streak
}

fun List<TransactionWithCategory>.mostFrequentCategory(): CategoryFrequency? {
    val expenses = filter { it.transaction.type == TransactionType.EXPENSE }
    if (expenses.isEmpty()) return null

    return expenses
        .groupBy { it.category?.id ?: -1L }
        .map { (_, items) ->
            val first = items.first()
            CategoryFrequency(
                name = first.category?.name ?: "Uncategorized",
                count = items.size,
                color = first.category?.color ?: 0xFF607D8B.toInt()
            )
        }
        .maxByOrNull { it.count }
}

fun List<TransactionWithCategory>.importanceBreakdown(): Map<com.example.spendly.data.local.entity.TransactionImportance, Float> {
    val expenses = filter { it.transaction.type == TransactionType.EXPENSE }
    if (expenses.isEmpty()) return emptyMap()

    val totalAmount = expenses.sumOf { it.transaction.amount }
    if (totalAmount <= 0.0) return emptyMap()

    return expenses
        .groupBy { it.transaction.importance }
        .mapValues { (_, items) -> (items.sumOf { it.transaction.amount } / totalAmount).toFloat() }
}

fun List<TransactionWithCategory>.spendingEfficiency(): Float {
    val breakdown = importanceBreakdown()
    val needs = breakdown[com.example.spendly.data.local.entity.TransactionImportance.NEED] ?: 0f
    val wants = breakdown[com.example.spendly.data.local.entity.TransactionImportance.WANT] ?: 0f
    if (needs + wants == 0f) return 1f
    return needs / (needs + wants)
}

@RequiresApi(Build.VERSION_CODES.O)
fun Long.asLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
