package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanTaskDao {
    @Query("SELECT * FROM plan_tasks ORDER BY sortOrder ASC, id ASC")
    fun observeAllTasks(): Flow<List<PlanTaskEntity>>

    @Query("SELECT * FROM plan_tasks WHERE adminId = :adminId ORDER BY sortOrder ASC, id ASC")
    fun observeTasksByAdmin(adminId: String): Flow<List<PlanTaskEntity>>

    @Query("SELECT COUNT(*) FROM plan_tasks")
    suspend fun countTasks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<PlanTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: PlanTaskEntity): Long

    @Query("DELETE FROM plan_tasks WHERE id = :taskId AND isCustomAdded = 1")
    suspend fun deleteCustomTask(taskId: Int)
}
