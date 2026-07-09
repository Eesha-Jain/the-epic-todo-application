package com.example.todoapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.Category
import com.example.todoapp.data.SubTask
import com.example.todoapp.data.Task
import com.example.todoapp.ui.components.*
import com.example.todoapp.ui.theme.*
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
    onToggleSubtaskCompletion: (taskId: String, subTaskId: String) -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    LazyColumn(
        modifier            = Modifier.fillMaxSize(),
        contentPadding      = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (groupingOrder == GroupingOrder.NONE) {
            items(tasks, key = { it.id }) { task ->
                SwipeableTaskCard(
                    task                      = task,
                    category                  = categoryMap[task.categoryId],
                    onClick                   = { onTaskClick(task) },
                    onToggleCompletion        = { onToggleCompletion(task) },
                    onToggleSubtaskCompletion = onToggleSubtaskCompletion,
                    onDelete                  = { onDeleteTask(task) }
                )
            }
        } else {
            groupedTasks.forEach { (header, tasksInGroup) ->
                stickyHeader {
                    HeaderItem(header)
                }
                items(tasksInGroup, key = { it.id }) { task ->
                    SwipeableTaskCard(
                        task                      = task,
                        category                  = categoryMap[task.categoryId],
                        onClick                   = { onTaskClick(task) },
                        onToggleCompletion        = { onToggleCompletion(task) },
                        onToggleSubtaskCompletion = onToggleSubtaskCompletion,
                        onDelete                  = { onDeleteTask(task) }
                    )
                }
            }
        }
    }
}

// ── Swipe-to-delete wrapper ───────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableTaskCard(
    task: Task,
    category: Category?,
    onClick: () -> Unit,
    onToggleCompletion: () -> Unit,
    onToggleSubtaskCompletion: (taskId: String, subTaskId: String) -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) onDelete()
    }
    SwipeToDismissBox(
        state                       = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color = if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart)
                DeleteSwipeBackground.copy(alpha = 0.85f) else Color.Transparent
            Box(
                Modifier
                    .fillMaxSize()
                    .background(color, RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, "Delete", tint = OnColoredSurface)
            }
        }
    ) {
        TaskCard(
            task                      = task,
            category                  = category,
            onClick                   = onClick,
            onToggleCompletion        = onToggleCompletion,
            onToggleSubtaskCompletion = onToggleSubtaskCompletion
        )
    }
}

// ── Main task card ────────────────────────────────────────────────────────────

@Composable
fun TaskCard(
    task: Task,
    category: Category?,
    onClick: () -> Unit,
    onToggleCompletion: () -> Unit,
    onToggleSubtaskCompletion: (taskId: String, subTaskId: String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val tintColor  = category?.let { Color(it.color) } ?: Color(0xFF9E9E9E)
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d") }
    val dateRangeText = remember(task.startDate, task.endDate) {
        val s = task.startDate.format(dateFormatter)
        if (task.startDate == task.endDate) s else "$s – ${task.endDate.format(dateFormatter)}"
    }
    val isCompleted  = task.isCompleted
    val dimmed       = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    val contentColor = if (isCompleted) dimmed else MaterialTheme.colorScheme.onSurface
    val metaColor    = if (isCompleted) dimmed else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape    = RoundedCornerShape(20.dp),
        color    = tintColor.copy(alpha = 0.09f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {

            // ── Title row ─────────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                OrganicCheckCircle(
                    checked  = isCompleted,
                    onToggle = onToggleCompletion,
                    size     = 24.dp
                )
                Spacer(Modifier.width(12.dp))
                task.icon?.let {
                    Text(it, fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                }
                Text(
                    text     = task.title,
                    style    = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight     = FontWeight.SemiBold,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null
                    ),
                    color    = contentColor,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                PriorityDot(task.priority)
            }

            // ── Metadata row ──────────────────────────────────────────────────
            Spacer(Modifier.height(6.dp))
            Row(
                modifier          = Modifier.padding(start = 36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.CalendarToday, null,
                    Modifier.size(11.dp), tint = metaColor.copy(alpha = 0.6f))
                Spacer(Modifier.width(4.dp))
                Text(dateRangeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = metaColor.copy(alpha = 0.7f))

                category?.let {
                    Spacer(Modifier.width(8.dp))
                    CategoryBadge(it)
                }

                val sortedSubs = task.subTasks.sortedBy { it.sortIndex }
                if (sortedSubs.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .height(11.dp)
                            .width(1.dp)
                            .background(metaColor.copy(alpha = 0.25f), RoundedCornerShape(1.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication        = null,
                                onClick           = { isExpanded = !isExpanded }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val done = sortedSubs.count { it.isCompleted }
                        Text("$done/${sortedSubs.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = metaColor.copy(alpha = 0.7f))
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown
                                          else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint     = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            // ── Inline subtask block ───────────────────────────────────────────
            val sortedSubs = task.subTasks.sortedBy { it.sortIndex }
            AnimatedVisibility(
                visible = isExpanded && sortedSubs.isNotEmpty(),
                enter   = expandVertically(),
                exit    = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color     = tintColor.copy(alpha = 0.22f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sortedSubs.forEach { sub ->
                            SubtaskNestCard(
                                sub      = sub,
                                onToggle = { onToggleSubtaskCompletion(task.id, sub.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Nested subtask card (inside parent card) ──────────────────────────────────

@Composable
private fun SubtaskNestCard(sub: SubTask, onToggle: () -> Unit) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d") }
    val isCompleted   = sub.isCompleted
    val dimmed        = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    val contentColor  = if (isCompleted) dimmed else MaterialTheme.colorScheme.onSurface
    val descColor     = if (isCompleted) dimmed
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val dateText = remember(sub.startDate, sub.endDate) {
        when {
            sub.startDate == null -> null
            sub.endDate == null || sub.startDate == sub.endDate -> sub.startDate.format(dateFormatter)
            else -> "${sub.startDate.format(dateFormatter)} – ${sub.endDate.format(dateFormatter)}"
        }
    }

    Surface(
        shape    = RoundedCornerShape(12.dp),
        color    = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            OrganicCheckCircle(
                checked  = isCompleted,
                onToggle = onToggle,
                size     = 20.dp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = sub.title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight     = FontWeight.SemiBold,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null
                    ),
                    color    = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (sub.description.isNotEmpty()) {
                    Text(
                        text     = sub.description,
                        style    = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                        color    = descColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                dateText?.let {
                    Spacer(Modifier.height(4.dp))
                    DatePill(it)
                }
            }
        }
    }
}

// ── Group header ──────────────────────────────────────────────────────────────

@Composable
fun HeaderItem(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Text(
            text       = text,
            style      = MaterialTheme.typography.titleSmall,
            color      = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}
