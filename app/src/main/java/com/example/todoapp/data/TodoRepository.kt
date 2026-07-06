package com.example.todoapp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

class TodoRepository {
    private val _tasks = MutableStateFlow<List<Task>>(initialTasks())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    fun addTask(task: Task) {
        _tasks.value = _tasks.value + task
    }

    fun updateTask(updatedTask: Task) {
        _tasks.value = _tasks.value.map {
            if (it.id == updatedTask.id) updatedTask else it
        }
    }

    fun deleteTask(taskId: String) {
        _tasks.value = _tasks.value.filter { it.id != taskId }
    }

    private fun initialTasks(): List<Task> {
        val today = LocalDate.now()
        val tasksList = mutableListOf<Task>()
        tasksList.add(
            Task(
                title = "Build ToDo App",
                priority = Priority.HIGH,
                category = Category.WORK,
                startDate = today,
                endDate = today.plusDays(2),
                notes = "# ToDo App Project\n\nImplement the following:\n- [x] Data Layer\n- [ ] UI Infrastructure\n- [ ] List View\n- [ ] Calendar View",
                subTasks = listOf(
                    SubTask(taskId = "1", title = "Design Data Model", isCompleted = true),
                    SubTask(taskId = "1", title = "Implement Repository")
                )
            )
        )
        tasksList.add(
            Task(
                title = "Grocery Shopping",
                priority = Priority.MEDIUM,
                category = Category.SHOPPING,
                startDate = today.plusDays(1),
                endDate = today.plusDays(1),
                notes = "Need to buy:\n- Milk\n- Eggs\n- Bread"
            )
        )
        tasksList.add(
            Task(
                title = "Morning Run",
                priority = Priority.LOW,
                category = Category.HEALTH,
                startDate = today,
                endDate = today,
                isCompleted = true
            )
        )
        tasksList.add(
            Task(
                title = "Plan Weekend Trip",
                priority = Priority.MEDIUM,
                category = Category.PERSONAL,
                startDate = today.plusDays(3),
                endDate = today.plusDays(5),
                notes = "Check flights and hotels for **Tokyo**!"
            )
        )
        return tasksList
    }
}
