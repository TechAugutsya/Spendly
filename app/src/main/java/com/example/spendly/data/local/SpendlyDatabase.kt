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
    version = 8,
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
                // Seeding in onOpen ensures tables are already created/re-created
                // We check if categories are empty to avoid double-seeding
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
                val month = 30 * 24 * 60 * 60 * 1000L

                db.execSQL("INSERT INTO goals (title, targetAmount, currentAmount, deadline, icon, color) VALUES ('April freedom fund', 1200.0, 0.0, NULL, 'goal', ${0xFF006C4C.toInt()})")
                
                // Seeding 6 months of data
                for (i in 5 downTo 0) {
                    val ts = now - (i * month)
                    val monthIncome = 4000.0 + (i * 200)
                    
                    // Monthly Salary
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Salary', $monthIncome, $ts, 6, 'INCOME', 'Monthly payout', 'UNSPECIFIED')")
                    
                    // Monthly Expenses
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Rent & Utilities', 1200.0, ${ts + 1000}, 7, 'EXPENSE', 'Fixed costs', 'NEED')")
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Dining out', ${200.0 + (i * 50)}, ${ts + 4000}, 1, 'EXPENSE', 'Social dinner', 'WANT')")
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Commute', 80.0, ${ts + 8000}, 2, 'EXPENSE', 'Gas and bus', 'NEED')")
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Retail Therapy', ${150.0 - (i * 20)}, ${ts + 12000}, 3, 'EXPENSE', 'Shopping spree', 'WANT')")
                    
                    if (i % 2 == 0) {
                        db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Medicine', 45.0, ${ts + 15000}, 5, 'EXPENSE', 'Medication', 'NEED')")
                    }
                }
                
                // Detailed Recent Week Data (Dynamic pricing 500-1200 for each day)
                val day = 24 * 60 * 60 * 1000L
                val random = java.util.Random()
                for (i in 0 until 14) {
                    val ts = now - (i * day)
                    // Every day gets a substantial hit between 500 and 1200
                    val amount = 500.0 + random.nextInt(701)
                    
                    db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Daily Expense', $amount, $ts, ${1 + (i % 5)}, 'EXPENSE', 'Auto-seeded daily activity', 'NEED')")
                    
                    // Add some extra "Wants" on weekends/alternate days
                    if (i % 2 == 0) {
                        val wantAmount = 100.0 + random.nextInt(301)
                        db.execSQL("INSERT INTO transactions (title, amount, date, categoryId, type, note, importance) VALUES ('Leisure Extra', $wantAmount, ${ts + 1000}, 4, 'EXPENSE', 'Weekend/social fun', 'WANT')")
                    }
                }
                
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }
}
