package com.example.todoapp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.ArrayList

class TodoRepository {
    private val _tasks = MutableStateFlow<List<Task>>(ArrayList<Task>())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(initialCategories())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    init {
        _tasks.value = initialTasks()
    }

    fun addTask(task: Task) {
        val list = ArrayList(_tasks.value)
        list.add(task)
        _tasks.value = list
    }

    fun updateTask(updatedTask: Task) {
        val list = ArrayList<Task>()
        for (task in _tasks.value) {
            if (task.id == updatedTask.id) {
                list.add(updatedTask)
            } else {
                list.add(task)
            }
        }
        _tasks.value = list
    }

    fun deleteTask(taskId: String) {
        val list = ArrayList<Task>()
        for (task in _tasks.value) {
            if (task.id != taskId) {
                list.add(task)
            }
        }
        _tasks.value = list
    }

    fun addCategory(category: Category) {
        val list = ArrayList(_categories.value)
        list.add(category)
        _categories.value = list
    }

    fun deleteCategory(categoryId: String) {
        val list = ArrayList<Category>()
        for (cat in _categories.value) {
            if (cat.id != categoryId) {
                list.add(cat)
            }
        }
        _categories.value = list
    }

    private fun initialCategories(): List<Category> {
        val list = ArrayList<Category>()
        list.add(Category(id = "work", name = "WORK", color = 0xFFBBDEFB)) // Light Blue
        list.add(Category(id = "personal", name = "PERSONAL", color = 0xFFF8BBD0)) // Pink
        list.add(Category(id = "shopping", name = "SHOPPING", color = 0xFFFFF9C4)) // Yellow
        list.add(Category(id = "health", name = "HEALTH", color = 0xFFC8E6C9)) // Light Green
        return list
    }

    private fun initialTasks(): List<Task> {
        val today = LocalDate.now()
        val tasksList = ArrayList<Task>()
        tasksList.add(
            Task(
                title = "Build ToDo App",
                priority = Priority.HIGH,
                categoryId = "work",
                startDate = today,
                endDate = today.plusDays(2),
                notes = "# ToDo App Project\n\nImplement the following:\n" +
                        "- [x] Data Layer\n- [ ] UI Infrastructure\n" +
                        "- [ ] List View\n- [ ] Calendar View",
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
                categoryId = "shopping",
                startDate = today.plusDays(1),
                endDate = today.plusDays(1),
                notes = "Need to buy:\n- Milk\n- Eggs\n- Bread"
            )
        )
        tasksList.add(
            Task(
                title = "Morning Run",
                priority = Priority.LOW,
                categoryId = "health",
                startDate = today,
                endDate = today,
                isCompleted = true
            )
        )
        tasksList.add(
            Task(
                title = "Plan Weekend Trip",
                priority = Priority.MEDIUM,
                categoryId = "personal",
                startDate = today.plusDays(3),
                endDate = today.plusDays(5),
                notes = "Check flights and hotels for **Tokyo**!"
            )
        )
        return tasksList
    }
}
