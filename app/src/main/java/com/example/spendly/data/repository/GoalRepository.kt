package com.example.spendly.data.repository

import com.example.spendly.data.local.dao.GoalDao
import com.example.spendly.data.local.entity.GoalEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepository @Inject constructor(
    private val goalDao: GoalDao
) {
    fun getAllGoals(): Flow<List<GoalEntity>> = goalDao.getAllGoals()

    suspend fun getAllGoalsSnapshot(): List<GoalEntity> = goalDao.getAllGoals().first()

    suspend fun getGoalById(id: Long): GoalEntity? = goalDao.getGoalById(id)

    suspend fun insertGoal(goal: GoalEntity) = goalDao.insertGoal(goal)

    suspend fun replaceAll(goals: List<GoalEntity>) = withContext(Dispatchers.IO) {
        goalDao.clearAll()
        goalDao.insertGoals(goals)
    }

    suspend fun updateGoal(goal: GoalEntity) = goalDao.updateGoal(goal)

    suspend fun deleteGoal(goal: GoalEntity) = goalDao.deleteGoal(goal)
}
