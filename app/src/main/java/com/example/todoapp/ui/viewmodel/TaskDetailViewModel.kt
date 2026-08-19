package com.example.todoapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.db.entities.CategoryEntity
import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.data.db.entities.WorldEntity
import com.example.todoapp.data.repository.CategoryRepository
import com.example.todoapp.data.repository.TaskRepository
import com.example.todoapp.data.repository.WorldRepository
import com.example.todoapp.domain.model.AppConstants
import com.example.todoapp.domain.model.Priority
import com.example.todoapp.domain.model.RecurrenceRule
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class TaskDetailUiState(
    val task: TaskEntity? = null,
    val subtasks: List<TaskEntity> = emptyList(),
    val worlds: List<WorldEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    private val worldRepository: WorldRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    // taskId injected from nav args when coming from full-push detail screen.
    // When used as a sheet ViewModel, taskId is updated via loadTask().
    private val navTaskId: String? = savedStateHandle["taskId"]

    private val _taskId = MutableStateFlow(navTaskId ?: "")
    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                _taskId.flatMapLatest { id ->
                    if (id.isBlank()) flowOf(null)
                    else taskRepository.observeTask(id)
                },
                _taskId.flatMapLatest { id ->
                    if (id.isBlank()) flowOf(emptyList())
                    else taskRepository.observeSubtasks(id)
                },
                worldRepository.observeAll(),
                categoryRepository.observeAll()
            ) { task, subtasks, worlds, categories ->
                TaskDetailUiState(
                    task = task,
                    subtasks = subtasks,
                    worlds = worlds,
                    categories = categories,
                    isLoading = false
                )
            }.collect { _uiState.value = it }
        }
    }

    /** Called from TaskListViewModel's sheet to target a specific task. */
    fun loadTask(id: String) { _taskId.value = id }

    // ── Field writes ──────────────────────────────────────────────────────────

    fun updateTitle(title: String) = updateTask { it.copy(title = title) }
    fun updateDescription(desc: String) = updateTask { it.copy(description = desc.ifBlank { null }) }
    fun updateDueDate(date: String?) = updateTask { it.copy(dueDate = date) }
    fun updateStartDate(date: String?) = updateTask { it.copy(startDate = date) }
    fun updateWorld(worldId: String?) = updateTask { it.copy(worldId = worldId) }
    fun updateCategory(categoryId: String?) = updateTask { it.copy(categoryId = categoryId) }
    fun updatePriority(priority: Priority) = updateTask { it.copy(priority = priority) }
    fun updateRecurrence(rule: RecurrenceRule?) = updateTask { it.copy(recurrenceRule = rule) }

    // ── Subtask creation ──────────────────────────────────────────────────────

    fun addSubtask(title: String) {
        val parent = _uiState.value.task ?: return
        viewModelScope.launch {
            taskRepository.insert(
                TaskEntity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    parentTaskId = parent.id,
                    sortOrder = _uiState.value.subtasks.size,
                    lastTouchedAt = System.currentTimeMillis()
                )
            )
        }
    }

    /** Text-selection → Create subtask flow: remove selected text from description, add subtask. */
    fun createSubtaskFromSelection(selectedText: String, updatedDescription: String) {
        updateTask { it.copy(description = updatedDescription.ifBlank { null }) }
        addSubtask(selectedText.trim())
    }

    fun deleteSubtask(subtaskId: String) {
        viewModelScope.launch { taskRepository.delete(subtaskId) }
    }

    fun reorderSubtask(subtask: TaskEntity, newOrder: Int) {
        viewModelScope.launch {
            taskRepository.update(subtask.copy(sortOrder = newOrder))
        }
    }

    // ── Task-level actions ────────────────────────────────────────────────────

    fun deleteTask() {
        val id = _taskId.value.ifBlank { return }
        viewModelScope.launch { taskRepository.delete(id) }
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private fun updateTask(transform: (TaskEntity) -> TaskEntity) {
        val task = _uiState.value.task ?: return
        viewModelScope.launch {
            taskRepository.update(
                transform(task).copy(lastTouchedAt = System.currentTimeMillis())
            )
        }
    }

    /** True when the task description qualifies as "large" per CDR-303-FLT-002. */
    val isInferredLarge: Boolean get() =
        (_uiState.value.task?.description?.length ?: 0) > AppConstants.LARGE_DESCRIPTION_THRESHOLD ||
        _uiState.value.subtasks.isNotEmpty()
}
