package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.CalendarMonth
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
import com.example.todoapp.data.Category
import com.example.todoapp.data.SubTask
import com.example.todoapp.data.Task
import com.example.todoapp.ui.theme.CompletedGreen
import com.example.todoapp.ui.theme.SubtleGray
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import java.time.format.DateTimeFormatter

@Composable
fun TaskDetailSheet(
    task: Task,
    category: Category?,
    onEditClick: () -> Unit,
    onToggleSubtaskCompletion: (subTaskId: String) -> Unit
) {
    val tintColor      = category?.let { Color(it.color) } ?: Color(0xFF9E9E9E)
    val dateFmt        = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val shortFmt       = remember { DateTimeFormatter.ofPattern("MMM d") }
    val sortedSubs     = task.subTasks.sortedBy { it.sortIndex }
    val completedCount = sortedSubs.count { it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {

        // ── Header: icon circle + title + edit pill ───────────────────────────
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TaskIconCircle(icon = task.icon, tintColor = tintColor)
            Spacer(Modifier.width(14.dp))
            Text(
                text       = task.title,
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier   = Modifier.weight(1f),
                maxLines   = 2,
                overflow   = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(10.dp))
            Surface(
                onClick  = onEditClick,
                shape    = RoundedCornerShape(50),
                color    = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                modifier = Modifier.height(36.dp)
            ) {
                Row(
                    modifier          = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Edit, "Edit",
                        Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(5.dp))
                    Text("Edit",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Date card ─────────────────────────────────────────────────────────
        Surface(
            shape    = RoundedCornerShape(16.dp),
            color    = tintColor.copy(alpha = 0.07f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.CalendarMonth, null,
                    Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                Spacer(Modifier.width(10.dp))
                if (task.startDate == task.endDate) {
                    Text(task.startDate.format(dateFmt), style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text("${task.startDate.format(dateFmt)}  →  ${task.endDate.format(dateFmt)}",
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Priority + category chips ──────────────────────────────────────────
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(task.priority.name, getPriorityColor(task.priority).copy(alpha = 0.3f))
            category?.let {
                val label = buildString {
                    it.icon?.let { e -> append(e); append(" ") }
                    append(it.name)
                }
                Chip(label, Color(it.color).copy(alpha = 0.3f))
            }
        }

        // ── Subtasks section ───────────────────────────────────────────────────
        if (sortedSubs.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = SubtleGray.copy(alpha = 0.25f))
            Spacer(Modifier.height(20.dp))

            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Subtasks  $completedCount / ${sortedSubs.size}",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier   = Modifier.weight(1f))
                LinearProgressIndicator(
                    progress   = { completedCount.toFloat() / sortedSubs.size },
                    modifier   = Modifier.width(52.dp).height(4.dp),
                    color      = CompletedGreen,
                    trackColor = SubtleGray.copy(alpha = 0.3f)
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Edit, null,
                    Modifier.size(11.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                Spacer(Modifier.width(4.dp))
                Text("To add, reorder or break off subtasks, tap Edit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f))
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sortedSubs.forEach { sub ->
                    SubtaskReadOnlyCard(
                        sub                = sub,
                        tintColor          = tintColor,
                        shortFmt           = shortFmt,
                        onToggleCompletion = { onToggleSubtaskCompletion(sub.id) }
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = SubtleGray.copy(alpha = 0.25f))
        Spacer(Modifier.height(20.dp))

        // ── Notes ─────────────────────────────────────────────────────────────
        Text("Notes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        if (task.notes.isNotEmpty()) {
            Markdown(
                content    = task.notes,
                modifier   = Modifier.fillMaxWidth(),
                typography = markdownTypography(
                    h1   = MaterialTheme.typography.headlineMedium,
                    h2   = MaterialTheme.typography.headlineSmall,
                    h3   = MaterialTheme.typography.titleLarge,
                    text = MaterialTheme.typography.bodyLarge
                )
            )
        } else {
            Text("No notes provided.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(40.dp))
    }
}

// ── Read-only subtask card ────────────────────────────────────────────────────

@Composable
private fun SubtaskReadOnlyCard(
    sub: SubTask,
    tintColor: Color,
    shortFmt: DateTimeFormatter,
    onToggleCompletion: () -> Unit
) {
    val isCompleted  = sub.isCompleted
    val dimmed       = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    val contentColor = if (isCompleted) dimmed else MaterialTheme.colorScheme.onSurface
    val descColor    = if (isCompleted) dimmed
                       else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
    val dateText = remember(sub.startDate, sub.endDate) {
        when {
            sub.startDate == null -> null
            sub.endDate == null || sub.startDate == sub.endDate -> sub.startDate.format(shortFmt)
            else -> "${sub.startDate.format(shortFmt)} – ${sub.endDate.format(shortFmt)}"
        }
    }

    Surface(
        shape    = RoundedCornerShape(18.dp),
        color    = tintColor.copy(alpha = 0.09f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            OrganicCheckCircle(
                checked  = isCompleted,
                onToggle = onToggleCompletion,
                size     = 22.dp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = sub.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight     = FontWeight.SemiBold,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null
                    ),
                    color    = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (sub.description.isNotEmpty()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text     = sub.description,
                        style    = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color    = descColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                dateText?.let {
                    Spacer(Modifier.height(8.dp))
                    DatePill(it)
                }
            }
        }
    }
}
