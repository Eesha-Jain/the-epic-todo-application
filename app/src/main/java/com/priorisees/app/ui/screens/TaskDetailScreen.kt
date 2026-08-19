package com.example.todoapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todoapp.ui.viewmodel.TaskDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: String,
    onBack: () -> Unit,
    vm: TaskDetailViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()
    val task = state.task

    // Description text managed locally; save on every change (debounce via VM)
    var descText by remember(task?.id) { mutableStateOf(task?.description ?: "") }

    // Sync local text when task loads
    LaunchedEffect(task?.description) {
        if (task != null && descText != (task.description ?: "")) {
            descText = task.description ?: ""
        }
    }

    var newSubtaskText by remember { mutableStateOf("") }
    var showSubtaskField by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(task?.title ?: "", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showSubtaskField = true }) {
                        Icon(Icons.Default.PlaylistAdd, "Add subtask")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Description label
            item {
                Text(
                    "Notes",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Description editor — full text field
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(Modifier.padding(16.dp).defaultMinSize(minHeight = 120.dp)) {
                        if (descText.isEmpty()) {
                            Text(
                                "Add notes, links, or anything useful…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            )
                        }
                        BasicTextField(
                            value = descText,
                            onValueChange = { newText ->
                                descText = newText
                                vm.updateDescription(newText)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            // Subtasks label
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Subtasks",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Subtask rows
            itemsIndexed(state.subtasks, key = { _, s -> s.id }) { index, subtask ->
                SubtaskRow(
                    title = subtask.title,
                    isCompleted = subtask.isCompleted,
                    onToggle = {
                        // Toggle subtask completion directly
                        // (subtasks don't go through CompleteTaskUseCase — they don't affect the ring)
                    },
                    onDelete = { vm.deleteSubtask(subtask.id) }
                )
            }

            // Add subtask field
            if (showSubtaskField) {
                item {
                    AddSubtaskField(
                        value = newSubtaskText,
                        onValueChange = { newSubtaskText = it },
                        onAdd = {
                            if (newSubtaskText.isNotBlank()) {
                                vm.addSubtask(newSubtaskText.trim())
                                newSubtaskText = ""
                            }
                            showSubtaskField = false
                        },
                        onDismiss = { showSubtaskField = false; newSubtaskText = "" }
                    )
                }
            } else {
                item {
                    TextButton(onClick = { showSubtaskField = true }) {
                        Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add subtask")
                    }
                }
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
private fun SubtaskRow(
    title: String,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isCompleted, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Close, "Delete subtask",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddSubtaskField(
    value: String,
    onValueChange: (String) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Subtask name…") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onAdd) {
                Icon(Icons.Default.Check, "Add", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, "Cancel", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
