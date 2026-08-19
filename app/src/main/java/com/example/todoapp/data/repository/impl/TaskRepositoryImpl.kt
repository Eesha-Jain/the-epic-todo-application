package com.example.todoapp.data.repository.impl

import com.example.todoapp.data.db.dao.TaskDao
import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.data.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao
) : TaskRepository {
    override fun observeVisibleTasks(today: String) = dao.observeVisibleTasks(today)
    override fun observeSubtasks(parentId: String) = dao.observeSubtasks(parentId)
    override fun observeTask(id: String) = dao.observeTask(id)
    override fun observeScheduledForDate(date: String) = dao.observeScheduledForDate(date)
    override suspend fun getVisibleTasksOnce(today: String) = dao.getVisibleTasksOnce(today)
    override suspend fun getStaleTaskCandidates(pushThreshold: Int, staleDateEpochMs: Long) =
        dao.getStaleTaskCandidates(pushThreshold, staleDateEpochMs)
    override suspend fun insert(task: TaskEntity) = dao.insert(task)
    override suspend fun insertAll(tasks: List<TaskEntity>) = dao.insertAll(tasks)
    override suspend fun update(task: TaskEntity) = dao.update(task)
    override suspend fun updateCompletion(id: String, isCompleted: Boolean, completedAt: Long?) =
        dao.updateCompletion(id, isCompleted, completedAt)
    override suspend fun updatePush(id: String, startDate: String, pushCount: Int, touchedAt: Long) =
        dao.updatePush(id, startDate, pushCount, touchedAt)
    override suspend fun delete(id: String) = dao.delete(id)
}
