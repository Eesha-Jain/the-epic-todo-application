package com.example.todoapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.*
import com.example.todoapp.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

private val TASK_ICON_OPTIONS = listOf(
    "💻", "✈️", "🏋️", "📚", "🎯", "🎨", "🏠", "💡", "🔧", "📝",
    "🛒", "🍳", "🎵", "📷", "🌿", "💪", "🧘", "🚀", "⭐", "🎉"
)

private val dateFmt  = DateTimeFormatter.ofPattern("MMM d")
private val longFmt  = DateTimeFormatter.ofPattern("MMM d, yyyy")

// ── SubTask editor state ──────────────────────────────────────────────────────

private data class EditorSubTaskState(
    val id: String          = UUID.randomUUID().toString(),
    val title: String       = "",
    val description: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate?   = null,
    val sortIndex: Int      = 0,
    val isCompleted: Boolean = false
) {
    fun toSubTask(taskId: String) = SubTask(
        id          = id,
        taskId      = taskId,
        title       = title,
        description = description,
        startDate   = startDate,
        endDate     = endDate,
        sortIndex   = sortIndex,
        isCompleted = isCompleted
    )
}

private fun SubTask.toEditorState() = EditorSubTaskState(
    id          = id,
    title       = title,
    description = description,
    startDate   = startDate,
    endDate     = endDate,
    sortIndex   = sortIndex,
    isCompleted = isCompleted
)

// ── Full editor sheet ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    categories: List<Category>,
    existingTask: Task? = null,       // null = create, non-null = edit
    onSave: (Task) -> Unit,
    onBreakOffSubTask: (taskId: String, subTaskId: String) -> Unit = { _, _ -> },
    onManageCategories: () -> Unit
) {
    val isEditMode = existingTask != null

    // ── Form state ────────────────────────────────────────────────────────────
    var title            by remember { mutableStateOf(existingTask?.title ?: "") }
    var selectedIcon     by remember { mutableStateOf(existingTask?.icon) }
    var priority         by remember { mutableStateOf(existingTask?.priority ?: Priority.MEDIUM) }
    var selectedCategory by remember { mutableStateOf(existingTask?.categoryId) }
    var startDate        by remember { mutableStateOf(existingTask?.startDate ?: LocalDate.now()) }
    var endDate          by remember { mutableStateOf(existingTask?.endDate ?: LocalDate.now()) }
    var notesValue       by remember {
        mutableStateOf(TextFieldValue(existingTask?.notes ?: ""))
    }
    var subtasks         by remember {
        mutableStateOf(
            existingTask?.subTasks
                ?.sortedBy { it.sortIndex }
                ?.map { it.toEditorState() }
                ?: emptyList()
        )
    }

    // Date picker state
    var showStartDatePicker  by remember { mutableStateOf(false) }
    var showEndDatePicker    by remember { mutableStateOf(false) }
    // Subtask date picker: stores the subTask id being edited + which field (start/end)
    var subDatePickerId      by remember { mutableStateOf<String?>(null) }
    var subDatePickingStart  by remember { mutableStateOf(true) }

    val hasSelection = notesValue.selection.length > 0
    val onSurface    = MaterialTheme.colorScheme.onSurface
    val primary      = MaterialTheme.colorScheme.primary

    // ── Date picker dialogs ────────────────────────────────────────────────────
    if (showStartDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton    = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        startDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                        if (endDate.isBefore(startDate)) endDate = startDate
                    }
                    showStartDatePicker = false
                }) { Text("OK") }
            },
            dismissButton    = { TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    if (showEndDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = endDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton    = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        val picked = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                        endDate = if (picked.isBefore(startDate)) startDate else picked
                    }
                    showEndDatePicker = false
                }) { Text("OK") }
            },
            dismissButton    = { TextButton(onClick = { showEndDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    subDatePickerId?.let { subId ->
        val sub   = subtasks.find { it.id == subId }
        val init  = if (subDatePickingStart) sub?.startDate else sub?.endDate
        val state = rememberDatePickerState(
            initialSelectedDateMillis = init?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { subDatePickerId = null },
            confirmButton    = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        val picked = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                        subtasks = subtasks.map { s ->
                            if (s.id != subId) s
                            else if (subDatePickingStart) s.copy(startDate = picked,
                                endDate = if (s.endDate != null && picked.isAfter(s.endDate)) picked else s.endDate)
                            else s.copy(endDate = if (picked.isBefore(s.startDate ?: picked)) s.startDate ?: picked else picked)
                        }
                    }
                    subDatePickerId = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { subDatePickerId = null }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    // ── Form body ─────────────────────────────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            if (isEditMode) "Edit Task" else "Create Task",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(20.dp))

        // ── Title card ────────────────────────────────────────────────────────
        Surface(
            shape    = RoundedCornerShape(18.dp),
            color    = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedIcon != null) {
                    Text(selectedIcon!!, fontSize = 22.sp, modifier = Modifier.padding(end = 10.dp))
                } else {
                    Box(modifier = Modifier.size(28.dp).padding(end = 10.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            drawCircle(color = SubtleGray.copy(alpha = 0.4f), style = Stroke(1.5.dp.toPx()))
                        }
                    }
                }
                BasicTextField(
                    value         = title,
                    onValueChange = { title = it },
                    textStyle     = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold, color = onSurface),
                    cursorBrush   = SolidColor(primary),
                    singleLine    = true,
                    decorationBox = { inner ->
                        if (title.isEmpty()) Text("What needs to be done?",
                            style = MaterialTheme.typography.titleMedium,
                            color = onSurface.copy(alpha = 0.38f))
                        inner()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Icon picker ───────────────────────────────────────────────────────
        Text("Icon  (optional)", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TASK_ICON_OPTIONS.size) { idx ->
                val emoji      = TASK_ICON_OPTIONS[idx]
                val isSelected = selectedIcon == emoji
                Surface(
                    onClick  = { selectedIcon = if (isSelected) null else emoji },
                    shape    = CircleShape,
                    color    = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                               else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 20.sp) }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Priority ──────────────────────────────────────────────────────────
        Text("Priority", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            Priority.entries.forEach { p ->
                Chip(
                    text           = p.name,
                    containerColor = getPriorityColor(p).copy(alpha = 0.3f),
                    selected       = priority == p,
                    onClick        = { priority = p },
                    modifier       = Modifier.padding(end = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Category ──────────────────────────────────────────────────────────
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Category", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onManageCategories) {
                Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Manage")
            }
        }
        LazyRow(
            modifier              = Modifier.padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories.size) { idx ->
                val cat   = categories[idx]
                val label = buildString {
                    cat.icon?.let { append(it); append(" ") }
                    append(cat.name)
                }
                Chip(
                    text           = label,
                    containerColor = Color(cat.color).copy(alpha = 0.3f),
                    selected       = selectedCategory == cat.id,
                    onClick        = {
                        selectedCategory = if (selectedCategory == cat.id) null else cat.id
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Duration ──────────────────────────────────────────────────────────
        Text("Duration", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
        Row(
            modifier              = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick     = { showStartDatePicker = true },
                label       = { Text("Start: ${startDate.format(longFmt)}") },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, null, Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick     = { showEndDatePicker = true },
                label       = { Text("End: ${endDate.format(longFmt)}") },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, null, Modifier.size(16.dp)) }
            )
        }

        Spacer(Modifier.height(16.dp))

        // ── Notes + text-selection chip ───────────────────────────────────────
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Notes", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(visible = hasSelection, enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    onClick = {
                        val sel = notesValue.text
                            .substring(notesValue.selection.start, notesValue.selection.end)
                            .trim().removePrefix("-").trim()
                        val newSub = EditorSubTaskState(
                            description = sel,
                            sortIndex   = subtasks.size
                        )
                        subtasks = subtasks + newSub
                        notesValue = notesValue.copy(selection = TextRange(notesValue.selection.end))
                    },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier          = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.width(4.dp))
                        Text("↳ Use as subtask description",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value         = notesValue,
            onValueChange = { notesValue = it },
            modifier      = Modifier.fillMaxWidth().height(120.dp),
            placeholder   = { Text("Add details… select text to create a subtask description") },
            shape         = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = SubtleGray.copy(alpha = 0.35f))
        Spacer(Modifier.height(16.dp))

        // ── Subtasks section ──────────────────────────────────────────────────
        SubtaskEditorSection(
            subtasks        = subtasks,
            isEditMode      = isEditMode,
            taskId          = existingTask?.id ?: "",
            onAddSubtask    = {
                subtasks = subtasks + EditorSubTaskState(sortIndex = subtasks.size)
            },
            onDelete        = { id -> subtasks = subtasks.filter { it.id != id } },
            onUpdateTitle   = { id, t ->
                subtasks = subtasks.map { if (it.id == id) it.copy(title = t) else it }
            },
            onUpdateDesc    = { id, d ->
                subtasks = subtasks.map { if (it.id == id) it.copy(description = d) else it }
            },
            onPickStartDate = { id ->
                subDatePickerId     = id
                subDatePickingStart = true
            },
            onPickEndDate   = { id ->
                subDatePickerId     = id
                subDatePickingStart = false
            },
            onMoveUp        = { id ->
                val idx = subtasks.indexOfFirst { it.id == id }
                if (idx > 0) subtasks = subtasks.toMutableList().also { list ->
                    val tmp = list[idx - 1]; list[idx - 1] = list[idx]; list[idx] = tmp
                }.mapIndexed { i, s -> s.copy(sortIndex = i) }
            },
            onMoveDown      = { id ->
                val idx = subtasks.indexOfFirst { it.id == id }
                if (idx < subtasks.lastIndex) subtasks = subtasks.toMutableList().also { list ->
                    val tmp = list[idx + 1]; list[idx + 1] = list[idx]; list[idx] = tmp
                }.mapIndexed { i, s -> s.copy(sortIndex = i) }
            },
            onBreakOff      = { id ->
                val taskId = existingTask?.id ?: return@SubtaskEditorSection
                onBreakOffSubTask(taskId, id)
                subtasks = subtasks.filter { it.id != id }
            }
        )

        Spacer(Modifier.height(32.dp))

        // ── Save button ───────────────────────────────────────────────────────
        Button(
            onClick  = {
                if (title.isBlank()) return@Button
                val taskId   = existingTask?.id ?: UUID.randomUUID().toString()
                val newTask  = Task(
                    id         = taskId,
                    title      = title.trim(),
                    icon       = selectedIcon,
                    priority   = priority,
                    categoryId = selectedCategory,
                    startDate  = startDate,
                    endDate    = endDate,
                    notes      = notesValue.text,
                    isCompleted = existingTask?.isCompleted ?: false,
                    subTasks   = subtasks.mapIndexed { i, s ->
                        s.copy(sortIndex = i).toSubTask(taskId)
                    }
                )
                onSave(newTask)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(50)
        ) {
            Text(if (isEditMode) "Save Changes" else "Create Task",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

// ── Subtask section ───────────────────────────────────────────────────────────

@Composable
private fun SubtaskEditorSection(
    subtasks: List<EditorSubTaskState>,
    isEditMode: Boolean,
    taskId: String,
    onAddSubtask: () -> Unit,
    onDelete: (String) -> Unit,
    onUpdateTitle: (String, String) -> Unit,
    onUpdateDesc: (String, String) -> Unit,
    onPickStartDate: (String) -> Unit,
    onPickEndDate: (String) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onBreakOff: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Subtasks", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
            if (subtasks.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Surface(
                    color    = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape    = RoundedCornerShape(10.dp)
                ) {
                    Text("${subtasks.size}",
                        style    = MaterialTheme.typography.labelSmall,
                        color    = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp))
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        if (subtasks.isEmpty()) {
            Surface(
                onClick  = onAddSubtask,
                shape    = RoundedCornerShape(50),
                color    = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth().height(44.dp)
            ) {
                Row(Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment     = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, null, Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.70f))
                    Spacer(Modifier.width(6.dp))
                    Text("Add a subtask",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.70f))
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                subtasks.forEachIndexed { idx, sub ->
                    SubtaskEditorCard(
                        sub            = sub,
                        isFirst        = idx == 0,
                        isLast         = idx == subtasks.lastIndex,
                        isEditMode     = isEditMode,
                        onUpdateTitle  = { onUpdateTitle(sub.id, it) },
                        onUpdateDesc   = { onUpdateDesc(sub.id, it) },
                        onDelete       = { onDelete(sub.id) },
                        onPickStart    = { onPickStartDate(sub.id) },
                        onPickEnd      = { onPickEndDate(sub.id) },
                        onMoveUp       = { onMoveUp(sub.id) },
                        onMoveDown     = { onMoveDown(sub.id) },
                        onBreakOff     = { onBreakOff(sub.id) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onAddSubtask, modifier = Modifier.align(Alignment.Start)) {
                Icon(Icons.Default.Add, null, Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add another", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// ── Individual subtask editor card ────────────────────────────────────────────

@Composable
private fun SubtaskEditorCard(
    sub: EditorSubTaskState,
    isFirst: Boolean,
    isLast: Boolean,
    isEditMode: Boolean,
    onUpdateTitle: (String) -> Unit,
    onUpdateDesc: (String) -> Unit,
    onDelete: () -> Unit,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onBreakOff: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val onSurface    = MaterialTheme.colorScheme.onSurface
    val onVariant    = MaterialTheme.colorScheme.onSurfaceVariant
    val primary      = MaterialTheme.colorScheme.primary
    val dateLabel    = remember(sub.startDate, sub.endDate) {
        when {
            sub.startDate == null -> null
            sub.endDate == null || sub.startDate == sub.endDate -> sub.startDate.format(dateFmt)
            else -> "${sub.startDate.format(dateFmt)} – ${sub.endDate.format(dateFmt)}"
        }
    }

    Surface(
        shape    = RoundedCornerShape(16.dp),
        color    = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            // ── Top row: reorder | title | date | ⋮ ──────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Up/down reorder buttons
                Column {
                    IconButton(onClick = onMoveUp, modifier = Modifier.size(20.dp), enabled = !isFirst) {
                        Icon(Icons.Default.KeyboardArrowUp, "Up",
                            Modifier.size(16.dp),
                            tint = if (!isFirst) onVariant.copy(alpha = 0.55f) else onVariant.copy(alpha = 0.20f))
                    }
                    IconButton(onClick = onMoveDown, modifier = Modifier.size(20.dp), enabled = !isLast) {
                        Icon(Icons.Default.KeyboardArrowDown, "Down",
                            Modifier.size(16.dp),
                            tint = if (!isLast) onVariant.copy(alpha = 0.55f) else onVariant.copy(alpha = 0.20f))
                    }
                }
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value         = sub.title,
                    onValueChange = onUpdateTitle,
                    textStyle     = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight     = FontWeight.Medium,
                        color          = onSurface,
                        textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else null
                    ),
                    cursorBrush   = SolidColor(primary),
                    singleLine    = true,
                    decorationBox = { inner ->
                        if (sub.title.isEmpty()) Text("Subtask name",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onSurface.copy(alpha = 0.38f))
                        inner()
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                // Date chip or calendar icon
                if (dateLabel != null) {
                    Surface(
                        onClick = onPickStart,
                        color   = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.60f),
                        shape   = RoundedCornerShape(50)
                    ) {
                        Text(dateLabel,
                            style    = MaterialTheme.typography.labelSmall,
                            color    = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                } else {
                    IconButton(onClick = onPickStart, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.CalendarMonth, "Set dates",
                            Modifier.size(16.dp), tint = onVariant.copy(alpha = 0.45f))
                    }
                }
                Spacer(Modifier.width(2.dp))
                // Overflow menu (⋮)
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, "More",
                            Modifier.size(16.dp), tint = onVariant.copy(alpha = 0.45f))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        if (dateLabel != null) {
                            DropdownMenuItem(
                                text    = { Text("Change end date") },
                                onClick = { menuExpanded = false; onPickEnd() },
                                leadingIcon = { Icon(Icons.Default.CalendarMonth, null, Modifier.size(16.dp)) }
                            )
                            HorizontalDivider()
                        }
                        if (isEditMode) {
                            DropdownMenuItem(
                                text    = { Text("Break Off as Task") },
                                onClick = { menuExpanded = false; onBreakOff() },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.CallSplit, null, Modifier.size(16.dp)) }
                            )
                            HorizontalDivider()
                        }
                        DropdownMenuItem(
                            text    = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { menuExpanded = false; onDelete() },
                            leadingIcon = { Icon(Icons.Default.Delete, null, Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            }

            // ── Hairline + description field ──────────────────────────────────
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.5.dp, color = onSurface.copy(alpha = 0.07f))
            Spacer(Modifier.height(6.dp))
            BasicTextField(
                value         = sub.description,
                onValueChange = onUpdateDesc,
                textStyle     = MaterialTheme.typography.bodySmall.copy(
                    fontStyle = FontStyle.Italic,
                    color     = onVariant.copy(alpha = 0.80f)
                ),
                cursorBrush   = SolidColor(primary),
                decorationBox = { inner ->
                    if (sub.description.isEmpty()) Text("Add description (optional)",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = onVariant.copy(alpha = 0.35f))
                    inner()
                },
                modifier = Modifier.fillMaxWidth().padding(start = 36.dp)
            )
        }
    }
}
