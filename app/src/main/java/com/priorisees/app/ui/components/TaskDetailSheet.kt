package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.db.entities.CategoryEntity
import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.data.db.entities.WorldEntity
import com.example.todoapp.domain.model.Priority
import com.example.todoapp.domain.model.RecurrenceRule
import com.example.todoapp.ui.theme.ColorPalette
import com.example.todoapp.ui.viewmodel.TaskDetailViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TaskDetailSheet(
    vm: TaskDetailViewModel,
    onOpenFullDetail: (String) -> Unit,
    onDeleteTask: () -> Unit
) {
    val state by vm.uiState.collectAsState()
    val task = state.task ?: return

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        // Title
        SheetSectionLabel("Title")
        OutlinedTextField(
            value = task.title,
            onValueChange = { vm.updateTitle(it) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        // Dates row
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DatePickerField(
                label = "Start date",
                value = task.startDate,
                onClear = { vm.updateStartDate(null) },
                onSet = { vm.updateStartDate(it) },
                modifier = Modifier.weight(1f)
            )
            DatePickerField(
                label = "Due date",
                value = task.dueDate,
                onClear = { vm.updateDueDate(null) },
                onSet = { vm.updateDueDate(it) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // World
        if (state.worlds.isNotEmpty()) {
            SheetSectionLabel("World")
            WorldCategoryRow(
                worlds = state.worlds,
                categories = state.categories,
                selectedWorldId = task.worldId,
                selectedCategoryId = task.categoryId,
                onWorldSelected = { vm.updateWorld(it) },
                onCategorySelected = { vm.updateCategory(it) }
            )
            Spacer(Modifier.height(16.dp))
        }

        // Priority
        SheetSectionLabel("Priority")
        PriorityRow(
            selected = task.priority,
            onSelect = { vm.updatePriority(it) }
        )

        Spacer(Modifier.height(16.dp))

        // Recurrence
        SheetSectionLabel("Repeat")
        RecurrenceRow(
            selected = task.recurrenceRule,
            onSelect = { vm.updateRecurrence(it) }
        )

        Spacer(Modifier.height(16.dp))

        // Description preview / edit link
        SheetSectionLabel("Description")
        val descPreview = task.description?.take(120) ?: ""
        OutlinedButton(
            onClick = { onOpenFullDetail(task.id) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (descPreview.isNotBlank()) descPreview + if ((task.description?.length ?: 0) > 120) "…" else ""
                          else "Add description, subtasks…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (descPreview.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.ChevronRight, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(24.dp))

        // Delete
        TextButton(
            onClick = onDeleteTask,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Delete task")
        }
    }
}

// ── Small sub-components ───────────────────────────────────────────────────────

@Composable
private fun SheetSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun DatePickerField(
    label: String,
    value: String?,
    onClear: () -> Unit,
    onSet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }
    val fmt = DateTimeFormatter.ofPattern("MMM d")
    val display = value?.let { runCatching { LocalDate.parse(it).format(fmt) }.getOrNull() }

    OutlinedButton(
        onClick = { showPicker = true },
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = display ?: label,
            style = MaterialTheme.typography.bodySmall,
            color = if (display != null) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showPicker) {
        SimpleDatePickerDialog(
            initial = value?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now(),
            onDismiss = { showPicker = false },
            onConfirm = { date ->
                onSet(date.toString())
                showPicker = false
            },
            onClear = { onClear(); showPicker = false }
        )
    }
}

@Composable
private fun WorldCategoryRow(
    worlds: List<WorldEntity>,
    categories: List<CategoryEntity>,
    selectedWorldId: String?,
    selectedCategoryId: String?,
    onWorldSelected: (String?) -> Unit,
    onCategorySelected: (String?) -> Unit
) {
    var expandWorld by remember { mutableStateOf(false) }
    var expandCat by remember { mutableStateOf(false) }

    val selectedWorld = worlds.find { it.id == selectedWorldId }
    val filteredCats = categories.filter { it.worldId == selectedWorldId }
    val selectedCat = filteredCats.find { it.id == selectedCategoryId }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // World chip
        Box {
            FilterChip(
                selected = selectedWorldId != null,
                onClick = { expandWorld = true },
                label = { Text(selectedWorld?.name ?: "World") }
            )
            DropdownMenu(expanded = expandWorld, onDismissRequest = { expandWorld = false }) {
                DropdownMenuItem(
                    text = { Text("None") },
                    onClick = { onWorldSelected(null); expandWorld = false }
                )
                worlds.forEach { w ->
                    DropdownMenuItem(
                        text = { Text(w.name) },
                        onClick = { onWorldSelected(w.id); expandWorld = false }
                    )
                }
            }
        }

        // Category chip (only if a world is selected and has categories)
        if (selectedWorldId != null && filteredCats.isNotEmpty()) {
            Box {
                FilterChip(
                    selected = selectedCategoryId != null,
                    onClick = { expandCat = true },
                    label = { Text(selectedCat?.name ?: "Category") }
                )
                DropdownMenu(expanded = expandCat, onDismissRequest = { expandCat = false }) {
                    DropdownMenuItem(
                        text = { Text("None") },
                        onClick = { onCategorySelected(null); expandCat = false }
                    )
                    filteredCats.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.name) },
                            onClick = { onCategorySelected(c.id); expandCat = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityRow(selected: Priority, onSelect: (Priority) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Priority.entries.forEach { p ->
            FilterChip(
                selected = selected == p,
                onClick = { onSelect(p) },
                label = { Text(p.name.lowercase().replaceFirstChar { it.uppercase() }) }
            )
        }
    }
}

@Composable
private fun RecurrenceRow(selected: RecurrenceRule?, onSelect: (RecurrenceRule?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected != null,
            onClick = { expanded = true },
            label = { Text(selected?.name?.lowercase()?.replace('_', ' ')?.replaceFirstChar { it.uppercase() } ?: "Never") },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, Modifier.size(16.dp)) }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("Never") }, onClick = { onSelect(null); expanded = false })
            RecurrenceRule.entries.forEach { r ->
                DropdownMenuItem(
                    text = { Text(r.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }) },
                    onClick = { onSelect(r); expanded = false }
                )
            }
        }
    }
}

// Simple inline date-picker dialog (no external dep required)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDatePickerDialog(
    initial: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
    onClear: () -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.toEpochDay() * 86_400_000L
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = state.selectedDateMillis ?: return@TextButton
                onConfirm(LocalDate.ofEpochDay(millis / 86_400_000L))
            }) { Text("OK") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onClear) { Text("Clear") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    ) {
        DatePicker(state = state)
    }
}
