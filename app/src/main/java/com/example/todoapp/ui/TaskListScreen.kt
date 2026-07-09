package com.example.todoapp.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.todoapp.ui.theme.CompletedGreen
import com.example.todoapp.ui.theme.DeleteSwipeBackground
import com.example.todoapp.ui.theme.OnColoredSurface
import com.example.todoapp.ui.theme.SectionLabel
import com.example.todoapp.ui.theme.SubtleGray
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Category
import com.example.todoapp.data.Task
import com.example.todoapp.ui.components.Chip
import com.example.todoapp.ui.components.getPriorityColor
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    tasks: List<Task>,
    groupedTasks: Map<String, List<Task>>,
    groupingOrder: GroupingOrder,
    categoryMap: Map<String, Category>,
    onTaskClick: (Task) -> Unit,
    onToggleCompletion: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        if (groupingOrder == GroupingOrder.NONE) {
            items(tasks, key = { it.id }) { task ->
                SwipeableTaskItem(
                    task = task,
                    category = categoryMap[task.categoryId],
                    onClick = { onTaskClick(task) },
                    onToggleCompletion = { onToggleCompletion(task) },
                    onDelete = { onDeleteTask(task) }
                )
            }
        } else {
            groupedTasks.forEach { (header, tasksInGroup) ->
                stickyHeader {
                    HeaderItem(header)
                }
                items(tasksInGroup, key = { it.id }) { task ->
                    SwipeableTaskItem(
                        task = task,
                        category = categoryMap[task.categoryId],
                        onClick = { onTaskClick(task) },
                        onToggleCompletion = { onToggleCompletion(task) },
                        onDelete = { onDeleteTask(task) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableTaskItem(
    task: Task,
    category: Category?,
    onClick: () -> Unit,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit
) {
    // If user swipes left far enough, delete task
    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
        }
    }

    // Swipeable element
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.EndToStart -> DeleteSwipeBackground.copy(alpha = 0.8f)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = OnColoredSurface
                )
            }
        }
    ) {
        Column {
            TaskItem(
                task = task,
                category = category,
                onClick = onClick,
                onToggleCompletion = onToggleCompletion
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = SubtleGray.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
fun HeaderItem(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TaskItem(
    task: Task,
    category: Category?,
    onClick: () -> Unit,
    onToggleCompletion: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d") }

    // Show "Jun 3" for same-day tasks, "Jun 3 – Jun 8" for ranges
    val dateRangeText = remember(task.startDate, task.endDate) {
        val start = task.startDate.format(dateFormatter)
        if (task.startDate == task.endDate) start
        else "$start – ${task.endDate.format(dateFormatter)}"
    }

    val dimmedColor    = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    val subtitleColor  = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Completion toggle ─────────────────────────────────────────────────
        IconButton(onClick = onToggleCompletion, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = "Toggle Completion",
                tint = if (task.isCompleted) CompletedGreen else SectionLabel,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // ── Priority flag ─────────────────────────────────────────────────────
        Icon(
            imageVector = Icons.Default.Flag,
            contentDescription = "Priority",
            tint = getPriorityColor(task.priority),
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // ── Title + date row + subtask row ────────────────────────────────────
        Column(modifier = Modifier.weight(1f)) {

            // Title
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                ),
                color = if (task.isCompleted) dimmedColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Date range + optional subtask count
            Row(
                modifier = Modifier.padding(top = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Calendar icon
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = if (task.isCompleted) dimmedColor else subtitleColor
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Date range text
                Text(
                    text = dateRangeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (task.isCompleted) dimmedColor else subtitleColor
                )

                // Vertical divider + subtask count (only when subtasks exist)
                if (task.subTasks.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))

                    // Thin vertical line
                    Box(
                        modifier = Modifier
                            .height(12.dp)
                            .width(1.dp)
                            .background(
                                color = subtitleColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(1.dp)
                            )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val completedCount = task.subTasks.count { it.isCompleted }
                    Text(
                        text = "$completedCount/${task.subTasks.size} subtasks",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (task.isCompleted) dimmedColor else subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // ── Category chip (right side) ────────────────────────────────────────
        category?.let { cat ->
            Spacer(modifier = Modifier.width(8.dp))
            Chip(
                text = cat.name,
                containerColor = Color(cat.color).copy(alpha = 0.3f)
            )
        }
    }
}
