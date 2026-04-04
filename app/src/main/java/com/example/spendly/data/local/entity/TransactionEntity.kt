package com.example.spendly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val date: Long,
    val previousDate: Long? = null,
    val categoryId: Long,
    val type: TransactionType,
    val importance: TransactionImportance = TransactionImportance.UNSPECIFIED,
    val note: String? = null
)

enum class TransactionImportance {
    UNSPECIFIED,
    NEED,
    WANT,
    GOAL
}

enum class TransactionType {
    INCOME,
    EXPENSE
}
