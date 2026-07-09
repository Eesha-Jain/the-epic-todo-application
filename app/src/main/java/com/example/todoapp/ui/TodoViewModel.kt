package com.example.todoapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class GroupingOrder {
    NONE, CATEGORY, START_DATE, END_DATE, PRIORITY
}

data class TodoUiState(
    val tasks: List<Task> = emptyList(),
    val categories: List<Category> = emptyList(),
    val sortCriteria: List<SortCriterion> = listOf(SortCriterion(SortOrder.START_DATE)),
    val groupingOrder: GroupingOrder = GroupingOrder.NONE,
    val filterCompleted: Boolean = false,
    val selectedTask: Task? = null,                 // drives the detail sheet
    val selectedTaskForEdit: Task? = null,          // drives the editor sheet in edit mode
    val categoryMap: Map<String, Category> = emptyMap(),
    val groupedTasks: Map<String, List<Task>> = emptyMap(),
    val calendarDaysCount: Int = 5
)

class TodoViewModel(
    private val repository: TodoRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _sortCriteria      = MutableStateFlow<List<SortCriterion>>(listOf(SortCriterion(SortOrder.START_DATE)))
    private val _groupingOrder     = MutableStateFlow(GroupingOrder.NONE)
    private val _filterCompleted   = MutableStateFlow(false)
    // Store IDs only — tasks are derived from repository.tasks so they stay live
    private val _selectedTaskId    = MutableStateFlow<String?>(null)
    private val _editTaskId        = MutableStateFlow<String?>(null)
    private val _calendarDaysCount = MutableStateFlow(DEFAULT_CALENDAR_DAYS)

    init {
        viewModelScope.launch {
            _sortCriteria.value    = preferencesRepository.getSortCriteria()
            _groupingOrder.value   = preferencesRepository.getGroupingOrder()
            _filterCompleted.value = preferencesRepository.getFilterCompleted()
        }
    }

    val uiState: StateFlow<TodoUiState> = combine(
        repository.tasks,
        repository.categories,
        _sortCriteria,
        _groupingOrder,
        _filterCompleted,
        _selectedTaskId,
        _editTaskId,
        _calendarDaysCount
    ) { array ->
        @Suppress("UNCHECKED_CAST") val tasks           = array[0] as List<Task>
        @Suppress("UNCHECKED_CAST") val categories      = array[1] as List<Category>
        @Suppress("UNCHECKED_CAST") val sortCriteria    = array[2] as List<SortCriterion>
        @Suppress("MagicNumber")    val groupingOrder   = array[3] as GroupingOrder
        @Suppress("MagicNumber")    val filterCompleted = array[4] as Boolean
        @Suppress("MagicNumber")    val selectedTaskId  = array[5] as String?
        @Suppress("MagicNumber")    val editTaskId      = array[6] as String?
        @Suppress("MagicNumber")    val calendarDays    = array[7] as Int

        val categoryMap = categories.associateBy { it.id }

        val filteredTasks = if (filterCompleted) tasks.filter { !it.isCompleted } else tasks
        val sortedTasks   = sortTasks(filteredTasks, sortCriteria, categoryMap)

        TodoUiState(
            tasks              = sortedTasks,
            categories         = categories,
            sortCriteria       = sortCriteria,
            groupingOrder      = groupingOrder,
            filterCompleted    = filterCompleted,
            // Derive live task objects from the repository list by ID
            selectedTask       = tasks.find { it.id == selectedTaskId },
            selectedTaskForEdit = tasks.find { it.id == editTaskId },
            categoryMap        = categoryMap,
            groupedTasks       = groupTasks(sortedTasks, groupingOrder, categoryMap),
            calendarDaysCount  = calendarDays
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(SUBSCRIBE_TIMEOUT_MS),
        initialValue = TodoUiState()
    )

    // ── Task actions ──────────────────────────────────────────────────────────

    fun onTaskClick(task: Task) { _selectedTaskId.value = task.id }

    fun onDismissTaskDetail() { _selectedTaskId.value = null }

    fun onEditTaskClick(task: Task) { _editTaskId.value = task.id }

    fun onDismissTaskEdit() { _editTaskId.value = null }

    fun toggleTaskCompletion(task: Task) {
        repository.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    fun addTask(task: Task) { repository.addTask(task) }

    fun updateTask(task: Task) { repository.updateTask(task) }

    fun deleteTask(taskId: String) { repository.deleteTask(taskId) }

    // ── SubTask actions ───────────────────────────────────────────────────────

    fun toggleSubTaskCompletion(taskId: String, subTaskId: String) {
        val task = repository.tasks.value.find { it.id == taskId } ?: return
        repository.updateTask(task.copy(
            subTasks = task.subTasks.map { s ->
                if (s.id == subTaskId) s.copy(isCompleted = !s.isCompleted) else s
            }
        ))
    }

    fun addSubTask(taskId: String, subTask: SubTask) {
        repository.addSubTask(taskId, subTask)
    }

    fun updateSubTask(taskId: String, subTask: SubTask) {
        repository.updateSubTask(taskId, subTask)
    }

    fun deleteSubTask(taskId: String, subTaskId: String) {
        repository.deleteSubTask(taskId, subTaskId)
    }

    fun reorderSubTasks(taskId: String, reordered: List<SubTask>) {
        repository.reorderSubTasks(taskId, reordered)
    }

    fun breakOffSubTask(taskId: String, subTaskId: String) {
        repository.breakOffSubTask(taskId, subTaskId)
    }

    // ── Sort / filter / group ─────────────────────────────────────────────────

    fun cycleSortCriterion(order: SortOrder) {
        val current = _sortCriteria.value.find { it.order == order }
        val updated = _sortCriteria.value.toMutableList()
        when {
            current == null   -> updated.add(SortCriterion(order, ascending = true))
            current.ascending -> updated[updated.indexOf(current)] = current.copy(ascending = false)
            else              -> updated.remove(current)
        }
        _sortCriteria.value = updated
        viewModelScope.launch { preferencesRepository.saveSortCriteria(updated) }
    }

    fun updateGroupingOrder(order: GroupingOrder) {
        _groupingOrder.value = order
        viewModelScope.launch { preferencesRepository.saveGroupingOrder(order) }
    }

    fun toggleFilterCompleted() {
        val updated = !_filterCompleted.value
        _filterCompleted.value = updated
        viewModelScope.launch { preferencesRepository.saveFilterCompleted(updated) }
    }

    fun updateCalendarDaysCount(count: Int) { _calendarDaysCount.value = count }

    fun addCategory(category: Category) { repository.addCategory(category) }

    // ── Private helpers ───────────────────────────────────────────────────────

    companion object {
        const val DEFAULT_CALENDAR_DAYS  = 5
        const val SUBSCRIBE_TIMEOUT_MS   = 5_000L
        const val DAYS_IN_WEEK           = 7L
    }

    private fun sortTasks(
        tasks: List<Task>,
        criteria: List<SortCriterion>,
        categoryMap: Map<String, Category>
    ): List<Task> {
        if (tasks.isEmpty()) return tasks
        var comparator = compareBy<Task> { it.isCompleted }
        criteria.forEach { criterion ->
            comparator = when (criterion.order) {
                SortOrder.START_DATE -> if (criterion.ascending) comparator.thenBy { it.startDate }
                                        else comparator.thenByDescending { it.startDate }
                SortOrder.END_DATE   -> if (criterion.ascending) comparator.thenBy { it.endDate }
                                        else comparator.thenByDescending { it.endDate }
                SortOrder.PRIORITY   -> if (criterion.ascending) comparator.thenBy { it.priority }
                                        else comparator.thenByDescending { it.priority }
                SortOrder.CATEGORY   -> if (criterion.ascending)
                                            comparator.thenBy { categoryMap[it.categoryId]?.name ?: "" }
                                        else
                                            comparator.thenByDescending { categoryMap[it.categoryId]?.name ?: "" }
                SortOrder.TITLE      -> if (criterion.ascending) comparator.thenBy { it.title }
                                        else comparator.thenByDescending { it.title }
            }
        }
        return tasks.sortedWith(comparator)
    }

    private fun groupTasks(
        tasks: List<Task>,
        order: GroupingOrder,
        categoryMap: Map<String, Category>
    ): Map<String, List<Task>> {
        return when (order) {
            GroupingOrder.NONE     -> emptyMap()
            GroupingOrder.CATEGORY -> tasks.groupBy {
                categoryMap[it.categoryId]?.name ?: "Uncategorized"
            }
            GroupingOrder.START_DATE -> {
                val today = LocalDate.now()
                tasks.groupBy { task ->
                    when {
                        task.startDate.isBefore(today)                          -> "Overdue"
                        task.startDate.isEqual(today)                           -> "Today"
                        task.startDate.isEqual(today.plusDays(1))               -> "Tomorrow"
                        task.startDate.isBefore(today.plusDays(DAYS_IN_WEEK))   -> "This Week"
                        else                                                    -> "Future"
                    }
                }
            }
            GroupingOrder.END_DATE -> {
                val today = LocalDate.now()
                tasks.groupBy { task ->
                    when {
                        task.endDate.isBefore(today)                          -> "Overdue"
                        task.endDate.isEqual(today)                           -> "Due Today"
                        task.endDate.isEqual(today.plusDays(1))               -> "Due Tomorrow"
                        task.endDate.isBefore(today.plusDays(DAYS_IN_WEEK))   -> "Due This Week"
                        else                                                  -> "Due Later"
                    }
                }
            }
            GroupingOrder.PRIORITY -> {
                val grouped = tasks.groupBy { task ->
                    when (task.priority) {
                        Priority.HIGH   -> "High"
                        Priority.MEDIUM -> "Medium"
                        Priority.LOW    -> "Low"
                    }
                }
                linkedMapOf<String, List<Task>>().apply {
                    listOf("High", "Medium", "Low").forEach { key ->
                        grouped[key]?.let { put(key, it) }
                    }
                }
            }
        }
    }
}
