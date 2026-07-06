package com.example.todoapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.SortOrder
import com.example.todoapp.data.Task
import com.example.todoapp.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.ArrayList

data class TodoUiState(
    val tasks: List<Task> = ArrayList<Task>(),
    val sortOrder: SortOrder = SortOrder.DATE,
    val selectedTask: Task? = null
)

class TodoViewModel(private val repository: TodoRepository) : ViewModel() {
    private val _sortOrder = MutableStateFlow(SortOrder.DATE)
    private val _selectedTask = MutableStateFlow<Task?>(null)

    val uiState: StateFlow<TodoUiState> = combine(
        repository.tasks,
        _sortOrder,
        _selectedTask
    ) { tasks, sortOrder, selectedTask ->
        TodoUiState(
            tasks = sortTasks(tasks, sortOrder),
            sortOrder = sortOrder,
            selectedTask = selectedTask
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodoUiState()
    )

    fun onTaskClick(task: Task) {
        _selectedTask.value = task
    }

    fun onDismissTaskDetail() {
        _selectedTask.value = null
    }

    fun toggleTaskCompletion(task: Task) {
        repository.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    fun updateSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    private fun sortTasks(tasks: List<Task>, order: SortOrder): List<Task> {
        val list = ArrayList(tasks)
        when (order) {
            SortOrder.DATE -> list.sortBy { it.startDate }
            SortOrder.PRIORITY -> list.sortByDescending { it.priority }
            SortOrder.CATEGORY -> list.sortBy { it.category }
            SortOrder.TITLE -> list.sortBy { it.title }
        }
        return list
    }
}
