package com.example.spendly.di

import android.content.Context
import androidx.room.Room
import com.example.spendly.data.local.SpendlyDatabase
import com.example.spendly.data.local.dao.CategoryDao
import com.example.spendly.data.local.dao.GoalDao
import com.example.spendly.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SpendlyDatabase {
        return Room.databaseBuilder(
            context,
            SpendlyDatabase::class.java,
            SpendlyDatabase.DATABASE_NAME
        ).addCallback(SpendlyDatabase.CALLBACK)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(database: SpendlyDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: SpendlyDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    @Singleton
    fun provideGoalDao(database: SpendlyDatabase): GoalDao {
        return database.goalDao()
    }
}
