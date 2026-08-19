package com.example.todoapp.data.repository

import com.example.todoapp.data.db.entities.TaskEntity
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeVisibleTasks(today: String): Flow<List<TaskEntity>>
    fun observeSubtasks(parentId: String): Flow<List<TaskEntity>>
    fun observeTask(id: String): Flow<TaskEntity?>
    fun observeScheduledForDate(date: String): Flow<List<TaskEntity>>
    suspend fun getVisibleTasksOnce(today: String): List<TaskEntity>
    suspend fun getStaleTaskCandidates(pushThreshold: Int, staleDateEpochMs: Long): List<TaskEntity>
    suspend fun insert(task: TaskEntity)
    suspend fun insertAll(tasks: List<TaskEntity>)
    suspend fun update(task: TaskEntity)
    suspend fun updateCompletion(id: String, isCompleted: Boolean, completedAt: Long?)
    suspend fun updatePush(id: String, startDate: String, pushCount: Int, touchedAt: Long)
    suspend fun delete(id: String)
}
