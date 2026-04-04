package com.example.spendly.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.spendly.data.local.dao.CategoryDao
import com.example.spendly.data.local.dao.GoalDao
import com.example.spendly.data.local.dao.TransactionDao
import com.example.spendly.data.local.entity.CategoryEntity
import com.example.spendly.data.local.entity.GoalEntity
import com.example.spendly.data.local.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        GoalEntity::class
    ],
    version = 10,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SpendlyDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun goalDao(): GoalDao

    companion object {
        const val DATABASE_NAME = "spendly_db"
        
        val CALLBACK = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                val cursor = db.query("SELECT COUNT(*) FROM categories")
                if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                    seedDatabase(db)
                }
                cursor.close()
            }
        }

        private fun seedDatabase(db: SupportSQLiteDatabase) {
            db.beginTransaction()
            try {
                db.execSQL("INSERT INTO categories (name, icon, color) VALUES ('Food', 'restaurant', ${0xFFF44336.toInt()})")
                db.execSQL("INSERT INTO categories (name, icon, color) VALUES ('Transport', 'directions_car', ${0xFF2196F3.toInt()})")
                db.execSQL("INSERT INTO categories (name, icon, color) VALUES ('Shopping', 'shopping_cart', ${0xFFFF9800.toInt()})")
                db.execSQL("INSERT INTO categories (name, icon, color) VALUES ('Entertainment', 'movie', ${0xFF9C27B0.toInt()})")
                db.execSQL("INSERT INTO categories (name, icon, color) VALUES ('Health', 'medical_services', ${0xFF4CAF50.toInt()})")
                db.execSQL("INSERT INTO categories (name, icon, color) VALUES ('Salary', 'payments', ${0xFF009688.toInt()})")
                db.execSQL("INSERT INTO categories (name, icon, color) VALUES ('Others', 'more_horiz', ${0xFF607D8B.toInt()})")

                val now = System.currentTimeMillis()

                db.execSQL("INSERT INTO goals (title, targetAmount, currentAmount, deadline, icon, color) VALUES ('Monthly savings goal', 1200.0, 0.0, NULL, 'goal', ${0xFF006C4C.toInt()})")

                val monthlyProfiles = listOf(
                    MonthSeedProfile("Base Salary", 3200.0, 1450.0, 220.0, 120.0, 90.0, 65.0, null, 0.0, 0.0),
                    MonthSeedProfile("Base Salary", 4100.0, 1680.0, 340.0, 170.0, 280.0, 120.0, "Year-end Bonus", 950.0, 0.0),
                    MonthSeedProfile("Base Salary", 3005.0, 1320.0, 260.0, 140.0, 110.0, 55.0, null, 0.0, 175.0),
                    MonthSeedProfile("Base Salary", 2880.0, 1760.0, 410.0, 210.0, 240.0, 180.0, "Freelance Project", 620.0, 520.0),
                    MonthSeedProfile("Base Salary", 2660.0, 1540.0, 190.0, 130.0, 80.0, 40.0, null, 0.0, 0.0),
                    MonthSeedProfile("Base Salary", 4525.0, 1380.0, 285.0, 160.0, 210.0, 95.0, "Performance Bonus", 1180.0, 140.0)
                )

                monthlyProfiles.forEachIndexed { index, profile ->
                    val ts = monthTimestamp(offsetFromCurrent = monthlyProfiles.lastIndex - index)

                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('${profile.incomeTitle}', ${profile.incomeAmount}, $ts, 6, 'INCOME', NULL, 'UNSPECIFIED')")

                    if (profile.bonusTitle != null && profile.bonusAmount > 0.0) {
                        db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('${profile.bonusTitle}', ${profile.bonusAmount}, ${ts + 1000}, 6, 'INCOME', NULL, 'UNSPECIFIED')")
                    }

                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Rent & Utilities', ${profile.rentAmount}, ${ts + 2000}, 7, 'EXPENSE', NULL, 'NEED')")
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Dining Out', ${profile.foodAmount}, ${ts + 4000}, 1, 'EXPENSE', NULL, 'WANT')")
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Commute', ${profile.transportAmount}, ${ts + 6000}, 2, 'EXPENSE', NULL, 'NEED')")
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Shopping', ${profile.shoppingAmount}, ${ts + 8000}, 3, 'EXPENSE', NULL, 'WANT')")
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Health', ${profile.healthAmount}, ${ts + 10000}, 5, 'EXPENSE', NULL, 'NEED')")

                    if (profile.otherExpenseAmount > 0.0) {
                        db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Special Expense', ${profile.otherExpenseAmount}, ${ts + 12000}, 7, 'EXPENSE', NULL, 'WANT')")
                    }
                }
                
                val day = 24 * 60 * 60 * 1000L
                val random = java.util.Random()
                for (i in 0 until 14) {
                    val ts = now - (i * day)
                    val amount = 500.0 + random.nextInt(701)
                    
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Daily Expense', $amount, $ts, ${1 + (i % 5)}, 'EXPENSE', NULL, 'NEED')")
                    
                    if (i % 2 == 0) {
                        val wantAmount = 100.0 + random.nextInt(301)
                        db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Leisure Extra', $wantAmount, ${ts + 1000}, 4, 'EXPENSE', NULL, 'WANT')")
                    }
                }
                
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }

        private fun monthTimestamp(offsetFromCurrent: Int): Long {
            val calendar = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.DAY_OF_MONTH, 5)
                set(java.util.Calendar.HOUR_OF_DAY, 9)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
                add(java.util.Calendar.MONTH, -offsetFromCurrent)
            }
            return calendar.timeInMillis
        }

        private data class MonthSeedProfile(
            val incomeTitle: String,
            val incomeAmount: Double,
            val rentAmount: Double,
            val foodAmount: Double,
            val transportAmount: Double,
            val shoppingAmount: Double,
            val healthAmount: Double,
            val bonusTitle: String?,
            val bonusAmount: Double,
            val otherExpenseAmount: Double
        )
    }
}
