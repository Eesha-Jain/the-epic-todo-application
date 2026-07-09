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

    // ── Task CRUD ─────────────────────────────────────────────────────────────

    fun addTask(task: Task) {
        _tasks.value = _tasks.value + task
    }

    fun updateTask(updatedTask: Task) {
        _tasks.value = _tasks.value.map { if (it.id == updatedTask.id) updatedTask else it }
    }

    fun deleteTask(taskId: String) {
        _tasks.value = _tasks.value.filter { it.id != taskId }
    }

    // ── Category CRUD ─────────────────────────────────────────────────────────

    fun addCategory(category: Category) {
        _categories.value = _categories.value + category
    }

    fun deleteCategory(categoryId: String) {
        _categories.value = _categories.value.filter { it.id != categoryId }
    }

    // ── SubTask operations (all backed by updateTask) ─────────────────────────

    fun addSubTask(taskId: String, subTask: SubTask) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        val newIndex = task.subTasks.size
        updateTask(task.copy(subTasks = task.subTasks + subTask.copy(sortIndex = newIndex)))
    }

    fun updateSubTask(taskId: String, updatedSubTask: SubTask) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        updateTask(task.copy(
            subTasks = task.subTasks.map { if (it.id == updatedSubTask.id) updatedSubTask else it }
        ))
    }

    fun deleteSubTask(taskId: String, subTaskId: String) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        updateTask(task.copy(subTasks = task.subTasks.filter { it.id != subTaskId }))
    }

    fun reorderSubTasks(taskId: String, reordered: List<SubTask>) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        val indexed = reordered.mapIndexed { i, sub -> sub.copy(sortIndex = i) }
        updateTask(task.copy(subTasks = indexed))
    }

    /**
     * Removes the subtask from its parent and creates a new standalone [Task] from it.
     * The new task inherits the parent's category and priority.
     * Returns the newly created task so the caller can navigate to it if desired.
     */
    fun breakOffSubTask(taskId: String, subTaskId: String): Task? {
        val parent  = _tasks.value.find { it.id == taskId } ?: return null
        val subTask = parent.subTasks.find { it.id == subTaskId } ?: return null

        // Remove from parent
        updateTask(parent.copy(subTasks = parent.subTasks.filter { it.id != subTaskId }))

        // Create standalone task
        val newTask = Task(
            title      = subTask.title,
            priority   = parent.priority,
            categoryId = parent.categoryId,
            startDate  = subTask.startDate ?: parent.startDate,
            endDate    = subTask.endDate   ?: parent.endDate,
            notes      = subTask.description
        )
        addTask(newTask)
        return newTask
    }

    // ── Seed data ─────────────────────────────────────────────────────────────

    private fun initialCategories(): List<Category> = listOf(
        Category(id = "work",     name = "WORK",     color = 0xFFBBDEFB, icon = "💼"),
        Category(id = "personal", name = "PERSONAL", color = 0xFFF8BBD0, icon = "🏡"),
        Category(id = "shopping", name = "SHOPPING", color = 0xFFFFF9C4, icon = "🛒"),
        Category(id = "health",   name = "HEALTH",   color = 0xFFC8E6C9, icon = "🏃")
    )

    private fun initialTasks(): List<Task> {
        val today = LocalDate.now()
        return listOf(
            Task(
                title      = "Build ToDo App",
                icon       = "💻",
                priority   = Priority.HIGH,
                categoryId = "work",
                startDate  = today,
                endDate    = today.plusDays(6),
                notes      = "# ToDo App Project\n\nImplement the following:\n" +
                             "- [x] Data Layer\n- [ ] UI Infrastructure\n" +
                             "- [ ] List View\n- [ ] Calendar View",
                subTasks   = listOf(
                    SubTask(taskId = "1", title = "Design wireframes",
                        description = "Sketch every screen before touching code.",
                        startDate = today, endDate = today.plusDays(1),
                        sortIndex = 0, isCompleted = true),
                    SubTask(taskId = "1", title = "Implement data layer",
                        description = "Repository pattern + StateFlow storage.",
                        startDate = today.plusDays(1), endDate = today.plusDays(3),
                        sortIndex = 1),
                    SubTask(taskId = "1", title = "Build UI screens",
                        startDate = today.plusDays(2), endDate = today.plusDays(5),
                        sortIndex = 2),
                    SubTask(taskId = "1", title = "Write unit tests",
                        sortIndex = 3)
                )
            ),
            Task(
                title      = "Grocery Shopping",
                icon       = "🛒",
                priority   = Priority.MEDIUM,
                categoryId = "shopping",
                startDate  = today.plusDays(1),
                endDate    = today.plusDays(1),
                notes      = "Need to buy:\n- Milk\n- Eggs\n- Bread"
            ),
            Task(
                title      = "Morning Run",
                icon       = "🏃",
                priority   = Priority.LOW,
                categoryId = "health",
                startDate  = today,
                endDate    = today,
                isCompleted = true
            ),
            Task(
                title      = "Plan Weekend Trip",
                icon       = "✈️",
                priority   = Priority.MEDIUM,
                categoryId = "personal",
                startDate  = today.plusDays(3),
                endDate    = today.plusDays(5),
                notes      = "Check flights and hotels for **Tokyo**!",
                subTasks   = listOf(
                    SubTask(taskId = "4", title = "Research destinations",
                        sortIndex = 0),
                    SubTask(taskId = "4", title = "Book flights",
                        startDate = today.plusDays(3), endDate = today.plusDays(3),
                        sortIndex = 1),
                    SubTask(taskId = "4", title = "Book hotel",
                        startDate = today.plusDays(3), endDate = today.plusDays(4),
                        sortIndex = 2)
                )
            )
        )
    }
}
