package com.example.spendly.data.local

import androidx.room.TypeConverter
import com.example.spendly.data.local.entity.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }

    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }

    @TypeConverter
    fun fromTransactionImportance(value: com.example.spendly.data.local.entity.TransactionImportance): String {
        return value.name
    }

    @TypeConverter
    fun toTransactionImportance(value: String): com.example.spendly.data.local.entity.TransactionImportance {
        return com.example.spendly.data.local.entity.TransactionImportance.valueOf(value)
    }
}
