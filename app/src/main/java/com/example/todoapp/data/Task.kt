package com.example.todoapp.data

import java.time.LocalDate
import java.util.UUID
import java.util.ArrayList

enum class Priority {
    LOW, MEDIUM, HIGH
}

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val icon: String? = null,                       // Optional emoji, e.g. "💻"
    val priority: Priority = Priority.MEDIUM,
    val categoryId: String? = null,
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
    val description: String = "",                   // Text excerpt from notes, or free-typed
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val sortIndex: Int = 0,                         // Controls display order
    val isCompleted: Boolean = false
)

enum class SortOrder(val displayName: String) {
    START_DATE("Start Date"),
    END_DATE("End Date"),
    PRIORITY("Priority"),
    CATEGORY("Category"),
    TITLE("Title");

    override fun toString() = displayName
}

/**
 * Pairs a [SortOrder] with a sort direction.
 * [ascending] = true  → A→Z / low→high / early→late
 * [ascending] = false → Z→A / high→low / late→early
 */
data class SortCriterion(
    val order: SortOrder,
    val ascending: Boolean = true
)
