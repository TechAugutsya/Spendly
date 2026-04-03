package com.example.spendly.data.repository

import com.example.spendly.data.local.dao.TransactionDao
import com.example.spendly.data.local.entity.TransactionEntity
import com.example.spendly.data.local.entity.TransactionType
import com.example.spendly.data.local.entity.TransactionWithCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun getAllTransactionsWithCategory(): Flow<List<TransactionWithCategory>> = 
        transactionDao.getAllTransactionsWithCategory()

    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun getTransactionById(id: Long): TransactionEntity? = transactionDao.getTransactionById(id)

    fun getTransactionsByType(type: TransactionType): Flow<List<TransactionEntity>> = 
        transactionDao.getTransactionsByType(type)

    suspend fun insertTransaction(transaction: TransactionEntity) = 
        transactionDao.insertTransaction(transaction)

    suspend fun upsert(transaction: TransactionEntity) =
        transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) = 
        transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) = 
        transactionDao.deleteTransaction(transaction)

    suspend fun deleteTransactionById(id: Long) =
        transactionDao.deleteTransactionById(id)

    suspend fun replaceAll(transactions: List<TransactionEntity>) = withContext(Dispatchers.IO) {
        transactionDao.clearAll()
        transactionDao.insertTransactions(transactions)
    }

    fun getTotalIncome(): Flow<Double?> = transactionDao.getTotalIncome()

    fun getTotalExpense(): Flow<Double?> = transactionDao.getTotalExpense()
}
