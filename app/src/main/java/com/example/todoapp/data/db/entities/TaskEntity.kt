package com.example.todoapp.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.todoapp.domain.model.Priority
import com.example.todoapp.domain.model.RecurrenceRule

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = WorldEntity::class,
            parentColumns = ["id"],
            childColumns = ["worldId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentTaskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["isCompleted", "startDate", "dueDate"]),
        Index(value = ["parentTaskId"]),
        Index(value = ["worldId"]),
        Index(value = ["categoryId"]),
        Index(value = ["scheduledDate"])
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String? = null,
    val startDate: String? = null,          // "yyyy-MM-dd"
    val dueDate: String? = null,            // "yyyy-MM-dd"
    val worldId: String? = null,
    val categoryId: String? = null,
    val priority: Priority = Priority.NONE,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,          // epoch ms
    val pushCount: Int = 0,
    val lastTouchedAt: Long = System.currentTimeMillis(),
    val recurrenceRule: RecurrenceRule? = null,
    val parentTaskId: String? = null,
    val sortOrder: Int = 0,
    val scheduledDate: String? = null,      // "yyyy-MM-dd"
    val scheduledTime: String? = null       // "HH:mm"
)
