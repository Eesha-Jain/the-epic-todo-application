package com.example.todoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.data.db.entities.CategoryEntity
import com.example.todoapp.data.db.entities.WorldEntity
import com.example.todoapp.data.repository.CategoryRepository
import com.example.todoapp.data.repository.SettingsRepository
import com.example.todoapp.data.repository.TaskRepository
import com.example.todoapp.data.repository.WorldRepository
import com.example.todoapp.domain.usecase.CompleteTaskUseCase
import com.example.todoapp.domain.usecase.GetVisibleTasksUseCase
import com.example.todoapp.domain.usecase.PushTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

data class TaskListUiState(
    val visibleTasks: List<TaskEntity> = emptyList(),
    val worlds: List<WorldEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val completedTodayCount: Int = 0,
    // Editing
    val editingTaskId: String? = null,
    val pendingNewTaskId: String? = null,   // ephemeral row not yet committed
    // Bottom sheet
    val selectedTaskId: String? = null,
    // Hidden tasks
    val showTomorrow: Boolean = false,
    val showAllHidden: Boolean = false,
    val tomorrowTasks: List<TaskEntity> = emptyList(),
    val allHiddenTasks: List<TaskEntity> = emptyList(),
    // Peak moment
    val showPeakMoment: Boolean = false,
    // World filter
    val activeWorldId: String = ""
)

sealed interface TaskListEvent {
    data object PeakMomentTriggered : TaskListEvent
}

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val worldRepository: WorldRepository,
    private val categoryRepository: CategoryRepository,
    private val settingsRepository: SettingsRepository,
    private val getVisibleTasks: GetVisibleTasksUseCase,
    private val completeTask: CompleteTaskUseCase,
    private val pushTask: PushTaskUseCase
) : ViewModel() {

    private val fmt = DateTimeFormatter.ISO_LOCAL_DATE
    private val today get() = LocalDate.now()

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<TaskListEvent>()
    val events: SharedFlow<TaskListEvent> = _events.asSharedFlow()

    init {
        observeTasks()
        observeWorldFilter()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeTasks() {
        viewModelScope.launch {
            getVisibleTasks(today).collect { tasks ->
                val todayStr = today.format(fmt)
                val todayTasks = tasks.filter { !isPastDue(it, todayStr) }
                val pastDue   = tasks.filter {  isPastDue(it, todayStr) }
                val completed = tasks.count { it.isCompleted &&
                        it.completedAt != null &&
                        LocalDate.ofEpochDay(it.completedAt / 86_400_000) == today }

                _uiState.update { s ->
                    s.copy(
                        visibleTasks = pastDue + todayTasks,
                        today = today,
                        completedTodayCount = completed
                    )
                }
            }
        }
    }

    private fun observeWorldFilter() {
        viewModelScope.launch {
            settingsRepository.observeFilterActiveWorldId().collect { id ->
                _uiState.update { it.copy(activeWorldId = id) }
            }
        }
        viewModelScope.launch {
            worldRepository.observeAll().collect { worlds ->
                _uiState.update { it.copy(worlds = worlds) }
            }
        }
        viewModelScope.launch {
            categoryRepository.observeAll().collect { cats ->
                _uiState.update { it.copy(categories = cats) }
            }
        }
    }

    // --- Ring ---

    /** Total denominator = visible non-past-due tasks + 1 synthetic opening task */
    val ringTotal: Int get() {
        val todayStr = today.format(fmt)
        return _uiState.value.visibleTasks.count { !isPastDue(it, todayStr) } + 1
    }
    /** Numerator = completed today + 1 (opening task always pre-counted) */
    val ringDone: Int get() = _uiState.value.completedTodayCount + 1

    // --- Inline editing ---

    fun startEditing(taskId: String) {
        _uiState.update { it.copy(editingTaskId = taskId) }
    }

    fun commitEdit(task: TaskEntity, newTitle: String) {
        viewModelScope.launch {
            if (newTitle.isBlank() && task.id == _uiState.value.pendingNewTaskId) {
                // Empty ephemeral row — delete it silently
                taskRepository.delete(task.id)
                _uiState.update { it.copy(editingTaskId = null, pendingNewTaskId = null) }
            } else if (newTitle.isNotBlank()) {
                taskRepository.update(task.copy(title = newTitle, lastTouchedAt = System.currentTimeMillis()))
                _uiState.update { it.copy(editingTaskId = null, pendingNewTaskId = null) }
            } else {
                _uiState.update { it.copy(editingTaskId = null) }
            }
        }
    }

    /** Return key in rapid-fire: save current + insert new empty row below */
    fun submitAndAddNext(task: TaskEntity, newTitle: String) {
        viewModelScope.launch {
            if (newTitle.isNotBlank()) {
                taskRepository.update(task.copy(title = newTitle, lastTouchedAt = System.currentTimeMillis()))
            }
            val newId = UUID.randomUUID().toString()
            val emptyTask = TaskEntity(
                id = newId,
                title = "",
                sortOrder = task.sortOrder + 1,
                lastTouchedAt = System.currentTimeMillis()
            )
            taskRepository.insert(emptyTask)
            _uiState.update { it.copy(editingTaskId = newId, pendingNewTaskId = newId) }
        }
    }

    fun cancelPendingNew() {
        val pendingId = _uiState.value.pendingNewTaskId ?: return
        viewModelScope.launch {
            taskRepository.delete(pendingId)
            _uiState.update { it.copy(editingTaskId = null, pendingNewTaskId = null) }
        }
    }

    // --- FAB / new task ---

    fun addNewTask() {
        viewModelScope.launch {
            val newId = UUID.randomUUID().toString()
            taskRepository.insert(
                TaskEntity(id = newId, title = "", lastTouchedAt = System.currentTimeMillis())
            )
            _uiState.update { it.copy(editingTaskId = newId, pendingNewTaskId = newId) }
        }
    }

    // --- Complete / Push ---

    fun complete(task: TaskEntity) {
        viewModelScope.launch {
            val prevDone = ringDone
            val prevTotal = ringTotal
            completeTask(task)
            // Check peak moment after completion
            if (prevDone + 1 >= prevTotal) {
                _uiState.update { it.copy(showPeakMoment = true) }
                _events.emit(TaskListEvent.PeakMomentTriggered)
            }
        }
    }

    fun push(task: TaskEntity) {
        viewModelScope.launch { pushTask(task) }
    }

    fun dismissPeakMoment() {
        _uiState.update { it.copy(showPeakMoment = false) }
    }

    // --- Bottom sheet ---

    fun selectTask(taskId: String) { _uiState.update { it.copy(selectedTaskId = taskId) } }
    fun dismissSheet()             { _uiState.update { it.copy(selectedTaskId = null) } }

    // --- Hidden tasks ---

    fun toggleShowTomorrow() {
        val showing = !_uiState.value.showTomorrow
        _uiState.update { it.copy(showTomorrow = showing) }
        if (showing) loadTomorrowTasks()
    }

    fun toggleShowAllHidden() {
        val showing = !_uiState.value.showAllHidden
        _uiState.update { it.copy(showAllHidden = showing) }
        if (showing) loadAllHiddenTasks()
    }

    private fun loadTomorrowTasks() {
        viewModelScope.launch {
            val tomorrow = today.plusDays(1).format(fmt)
            val tasks = taskRepository.getVisibleTasksOnce(tomorrow)
                .filter { !_uiState.value.visibleTasks.any { v -> v.id == it.id } }
            _uiState.update { it.copy(tomorrowTasks = tasks) }
        }
    }

    private fun loadAllHiddenTasks() {
        viewModelScope.launch {
            // All incomplete top-level tasks not currently visible
            val visibleIds = _uiState.value.visibleTasks.map { it.id }.toSet()
            val todayStr = today.format(fmt)
            val all = taskRepository.getVisibleTasksOnce(today.plusYears(10).format(fmt))
                .filter { it.id !in visibleIds && !it.isCompleted && it.parentTaskId == null }
            _uiState.update { it.copy(allHiddenTasks = all) }
        }
    }

    // --- Helpers ---

    private fun isPastDue(task: TaskEntity, todayStr: String): Boolean =
        task.dueDate != null && task.dueDate < todayStr
}
