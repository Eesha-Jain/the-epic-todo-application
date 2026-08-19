package com.example.todoapp.data.db.dao

import androidx.room.*
import com.example.todoapp.data.db.entities.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    // --- Observation ---

    @Query("""
        SELECT * FROM tasks
        WHERE isCompleted = 0
          AND parentTaskId IS NULL
          AND (startDate IS NULL OR startDate <= :today)
          AND (
            dueDate IS NULL
            OR dueDate < :today
            OR (
              (SELECT COUNT(*) FROM tasks sub WHERE sub.parentTaskId = tasks.id) > 0
              OR LENGTH(COALESCE(description,'')) > 200
            ) AND (julianday(dueDate) - julianday(:today)) <= 7
            OR (
              (SELECT COUNT(*) FROM tasks sub WHERE sub.parentTaskId = tasks.id) = 0
              AND LENGTH(COALESCE(description,'')) <= 200
            ) AND (julianday(dueDate) - julianday(:today)) <= 3
          )
        ORDER BY
          CASE WHEN dueDate < :today THEN 0 ELSE 1 END ASC,
          CASE WHEN dueDate = :today THEN 0 ELSE 1 END ASC,
          dueDate ASC NULLS LAST,
          CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 WHEN 'LOW' THEN 2 ELSE 3 END ASC,
          sortOrder ASC
    """)
    fun observeVisibleTasks(today: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE parentTaskId = :parentId ORDER BY sortOrder ASC")
    fun observeSubtasks(parentId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun observeTask(id: String): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE scheduledDate = :date AND isCompleted = 0 ORDER BY scheduledTime ASC")
    fun observeScheduledForDate(date: String): Flow<List<TaskEntity>>

    @Query("""
        SELECT * FROM tasks WHERE isCompleted = 0 AND parentTaskId IS NULL
        AND (pushCount >= :pushThreshold OR lastTouchedAt <= :staleDateEpochMs)
    """)
    suspend fun getStaleTaskCandidates(pushThreshold: Int, staleDateEpochMs: Long): List<TaskEntity>

    @Query("""
        SELECT * FROM tasks WHERE isCompleted = 0 AND parentTaskId IS NULL
        AND (startDate IS NULL OR startDate <= :today)
    """)
    suspend fun getVisibleTasksOnce(today: String): List<TaskEntity>

    // --- Writes ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Update
    suspend fun update(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = :isCompleted, completedAt = :completedAt WHERE id = :id")
    suspend fun updateCompletion(id: String, isCompleted: Boolean, completedAt: Long?)

    @Query("UPDATE tasks SET startDate = :startDate, pushCount = :pushCount, lastTouchedAt = :touchedAt WHERE id = :id")
    suspend fun updatePush(id: String, startDate: String, pushCount: Int, touchedAt: Long)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: String)
}
