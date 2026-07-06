package com.example.todoapp.data

import java.time.LocalDate
import java.util.UUID
import java.util.ArrayList

enum class Priority {
    LOW, MEDIUM, HIGH
}

enum class Category {
    WORK, PERSONAL, SHOPPING, HEALTH, OTHER
}

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val priority: Priority = Priority.MEDIUM,
    val category: Category = Category.OTHER,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val subTasks: List<SubTask> = ArrayList<SubTask>()
)

data class SubTask(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String,
    val title: String,
    val isCompleted: Boolean = false
)

enum class SortOrder {
    DATE, PRIORITY, CATEGORY, TITLE
}
