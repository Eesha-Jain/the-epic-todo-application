package com.example.todoapp.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Category
import com.example.todoapp.data.SubTask
import com.example.todoapp.data.Task
import com.example.todoapp.ui.theme.*
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

// ── Sealed display-row types ──────────────────────────────────────────────────

private sealed class GanttRow {
    data class Parent(val task: Task, val hasSubsWithDates: Boolean) : GanttRow()
    data class Child(val subTask: SubTask, val parentTask: Task, val barColor: Color) : GanttRow()
}

// ── CalendarScreen ────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    tasks: List<Task>,
    categories: Map<String, Category>,
    daysCount: Int,
    onDaysCountChange: (Int) -> Unit,
    onTaskClick: (Task) -> Unit
) {
    val today   = remember { LocalDate.now() }
    val locale     = LocalConfiguration.current.locales[0]
    var startDate by remember { mutableStateOf(today) }
    val days      = remember(startDate, daysCount) {
        (0 until daysCount).map { startDate.plusDays(it.toLong()) }
    }
    var expandedTaskIds by remember { mutableStateOf(emptySet<String>()) }

    Column(modifier = Modifier.fillMaxSize()) {
        // ── Controls ──────────────────────────────────────────────────────────
        Row(
            modifier          = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { startDate = startDate.minusDays(daysCount.toLong()) }) {
                Text("‹", style = MaterialTheme.typography.titleLarge)
            }
            Text(
                "${startDate.month.getDisplayName(TextStyle.SHORT, locale)} ${startDate.year}",
                style      = MaterialTheme.typography.titleSmall,
                modifier   = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { startDate = startDate.plusDays(daysCount.toLong()) }) {
                Text("›", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(8.dp))
            listOf(5, 7, 14).forEach { n ->
                FilterChip(
                    selected = daysCount == n,
                    onClick  = { onDaysCountChange(n) },
                    label    = { Text("${n}d") },
                    modifier = Modifier.padding(start = 4.dp).height(32.dp)
                )
            }
        }

        // ── Day headers ───────────────────────────────────────────────────────
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Spacer(Modifier.width(40.dp))
            days.forEach { day ->
                val isToday = day == today
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .run {
                            if (isToday) background(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                RoundedCornerShape(8.dp)
                            ) else this
                        }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        day.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday) MaterialTheme.colorScheme.primary else SectionLabel
                    )
                    Text(
                        day.dayOfMonth.toString(),
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color      = if (isToday) MaterialTheme.colorScheme.primary
                                     else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = SubtleGray.copy(alpha = 0.5f))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            GanttChart(
                tasks           = tasks,
                categories      = categories,
                startDate       = startDate,
                daysCount       = daysCount,
                expandedTaskIds = expandedTaskIds,
                onToggleExpand  = { id ->
                    expandedTaskIds = if (id in expandedTaskIds) expandedTaskIds - id
                                     else expandedTaskIds + id
                },
                onTaskClick     = onTaskClick
            )
        }
    }
}

// ── GanttChart ────────────────────────────────────────────────────────────────

@Composable
private fun GanttChart(
    tasks: List<Task>,
    categories: Map<String, Category>,
    startDate: LocalDate,
    daysCount: Int,
    expandedTaskIds: Set<String>,
    onToggleExpand: (String) -> Unit,
    onTaskClick: (Task) -> Unit
) {
    val parentRowHeightDp = 64.dp
    val childRowHeightDp  = 48.dp
    val textMeasurer      = rememberTextMeasurer()
    val labelStyle        = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
    val labelSmall        = MaterialTheme.typography.labelSmall
    val onSurface         = MaterialTheme.colorScheme.onSurface
    val primaryColor      = MaterialTheme.colorScheme.primary
    val connectorColor    = onSurface.copy(alpha = 0.18f)

    val displayRows: List<GanttRow> = remember(tasks, expandedTaskIds, categories) {
        buildList {
            tasks.forEach { task ->
                val subsWithDates = task.subTasks.filter { it.startDate != null }
                    .sortedBy { it.sortIndex }
                add(GanttRow.Parent(task, subsWithDates.isNotEmpty()))
                if (task.id in expandedTaskIds) {
                    val barColor = categories[task.categoryId]?.let { Color(it.color) } ?: SectionLabel
                    subsWithDates.forEach { sub -> add(GanttRow.Child(sub, task, barColor)) }
                }
            }
        }
    }

    val totalHeightDp = remember(displayRows) {
        displayRows.fold(0.dp) { acc, row ->
            acc + if (row is GanttRow.Parent) parentRowHeightDp else childRowHeightDp
        }.coerceAtLeast(parentRowHeightDp * 8)
    }

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(tasks, startDate, daysCount) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeightDp)
            .pointerInput(displayRows, startDate, daysCount) {
                detectTapGestures { offset ->
                    val railPx   = 40.dp.toPx()
                    val parentPx = parentRowHeightDp.toPx()
                    val childPx  = childRowHeightDp.toPx()
                    var y = 0f
                    for (row in displayRows) {
                        val rowH = if (row is GanttRow.Parent) parentPx else childPx
                        if (offset.y in y..(y + rowH)) {
                            when (row) {
                                is GanttRow.Parent ->
                                    if (offset.x < railPx && row.hasSubsWithDates)
                                        onToggleExpand(row.task.id)
                                    else onTaskClick(row.task)
                                is GanttRow.Child  -> onTaskClick(row.parentTask)
                            }
                            break
                        }
                        y += rowH
                    }
                }
            }
    ) {
        val railW    = 40.dp.toPx()
        val colW     = (size.width - railW) / daysCount
        val parentPx = parentRowHeightDp.toPx()
        val childPx  = childRowHeightDp.toPx()
        val padH     = 12.dp.toPx()

        // Grid lines
        for (i in 0..daysCount) {
            drawLine(SubtleGray.copy(alpha = 0.18f),
                Offset(railW + i * colW, 0f), Offset(railW + i * colW, size.height), 1.dp.toPx())
        }

        var currentY = 0f

        displayRows.forEach { row ->
            when (row) {
                is GanttRow.Parent -> {
                    val task  = row.task
                    val rowH  = parentPx
                    val barH  = rowH * 0.50f
                    val barY  = currentY + rowH * 0.25f
                    val color = categories[task.categoryId]?.let { Color(it.color) } ?: SectionLabel
                    val alpha = if (task.isCompleted) 0.18f else 0.80f

                    val dFrom = ChronoUnit.DAYS.between(startDate, task.startDate).toInt()
                    val dur   = ChronoUnit.DAYS.between(task.startDate, task.endDate).toInt() + 1
                    val vS    = 0.coerceAtLeast(dFrom)
                    val vE    = daysCount.coerceAtMost(dFrom + dur)

                    if (dFrom + dur > 0 && dFrom < daysCount) {
                        val sx = railW + vS * colW
                        val bw = ((railW + vE * colW - sx) * animProgress.value - 8.dp.toPx()).coerceAtLeast(24.dp.toPx())
                        drawRoundRect(
                            color = color.copy(alpha = alpha),
                            topLeft = Offset(sx + 4.dp.toPx(), barY),
                            size    = Size(bw, barH),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                        val titleH = textMeasurer.measure("A", labelStyle).size.height.toFloat()
                        val avail  = bw - padH * 2
                        if (avail > 40f) {
                            drawText(
                                textMeasurer = textMeasurer,
                                text         = task.icon?.let { "$it  ${task.title}" } ?: task.title,
                                style        = labelStyle.copy(color = onSurface.copy(alpha = if (task.isCompleted) 0.24f else 0.78f)),
                                topLeft      = Offset(sx + padH, barY + (barH - titleH) / 2f),
                                size         = Size(avail, barH),
                                overflow     = TextOverflow.Ellipsis,
                                maxLines     = 1
                            )
                        }
                    }

                    // Rail indicator
                    val cx = 20.dp.toPx(); val cy = currentY + rowH / 2f
                    if (row.hasSubsWithDates) {
                        val isExp = task.id in expandedTaskIds
                        val sz    = 5.dp.toPx()
                        if (isExp) {
                            drawLine(primaryColor.copy(alpha = 0.8f), Offset(cx - sz, cy - sz * 0.4f), Offset(cx, cy + sz * 0.6f), 2.dp.toPx())
                            drawLine(primaryColor.copy(alpha = 0.8f), Offset(cx + sz, cy - sz * 0.4f), Offset(cx, cy + sz * 0.6f), 2.dp.toPx())
                        } else {
                            drawLine(primaryColor.copy(alpha = 0.8f), Offset(cx - sz * 0.4f, cy - sz), Offset(cx + sz * 0.6f, cy), 2.dp.toPx())
                            drawLine(primaryColor.copy(alpha = 0.8f), Offset(cx - sz * 0.4f, cy + sz), Offset(cx + sz * 0.6f, cy), 2.dp.toPx())
                        }
                    } else {
                        drawCircle(
                            color  = if (task.isCompleted) CompletedGreen else SubtleGray,
                            radius = 8.dp.toPx(), center = Offset(cx, cy),
                            style  = if (task.isCompleted) Fill else Stroke(2.dp.toPx())
                        )
                    }
                    currentY += rowH
                }

                is GanttRow.Child -> {
                    val sub    = row.subTask
                    val rowH   = childPx
                    val barH   = rowH * 0.45f
                    val barY   = currentY + rowH * 0.275f
                    val indent = 8.dp.toPx()
                    val cx     = 20.dp.toPx()
                    val cy     = currentY + rowH / 2f

                    // Find parent centre Y by re-scanning
                    var parentCY = 0f; var scanY = 0f
                    for (r in displayRows) {
                        val rh = if (r is GanttRow.Parent) parentPx else childPx
                        if (r is GanttRow.Parent && r.task.id == row.parentTask.id) {
                            parentCY = scanY + rh / 2f; break
                        }
                        scanY += rh
                    }
                    drawLine(connectorColor, Offset(cx, parentCY), Offset(cx, cy), 1.5.dp.toPx())

                    val dFrom = ChronoUnit.DAYS.between(startDate, sub.startDate!!).toInt()
                    val dur   = ChronoUnit.DAYS.between(sub.startDate, sub.endDate ?: sub.startDate).toInt() + 1
                    val vS    = 0.coerceAtLeast(dFrom)
                    val vE    = daysCount.coerceAtMost(dFrom + dur)

                    if (dFrom + dur > 0 && dFrom < daysCount) {
                        val sx = railW + vS * colW + indent
                        drawLine(connectorColor, Offset(cx, cy), Offset(sx + 4.dp.toPx(), cy), 1.5.dp.toPx())
                        val bw = ((railW + vE * colW - sx) * animProgress.value - 4.dp.toPx()).coerceAtLeast(20.dp.toPx())
                        drawRoundRect(
                            color = row.barColor.copy(alpha = if (sub.isCompleted) 0.18f else 0.55f),
                            topLeft = Offset(sx + 4.dp.toPx(), barY),
                            size    = Size(bw, barH),
                            cornerRadius = CornerRadius(8.dp.toPx())
                        )
                        val textH = textMeasurer.measure("A", labelSmall).size.height.toFloat()
                        val avail = bw - 8.dp.toPx() * 2
                        if (avail > 28f) {
                            drawText(
                                textMeasurer = textMeasurer,
                                text         = sub.title,
                                style        = labelSmall.copy(color = onSurface.copy(alpha = if (sub.isCompleted) 0.24f else 0.70f)),
                                topLeft      = Offset(sx + 8.dp.toPx() + 4.dp.toPx(), barY + (barH - textH) / 2f),
                                size         = Size(avail, barH),
                                overflow     = TextOverflow.Ellipsis,
                                maxLines     = 1
                            )
                        }
                    }
                    drawCircle(
                        color  = if (sub.isCompleted) CompletedGreen else SubtleGray.copy(alpha = 0.6f),
                        radius = 5.dp.toPx(), center = Offset(cx, cy),
                        style  = if (sub.isCompleted) Fill else Stroke(1.5.dp.toPx())
                    )
                    currentY += rowH
                }
            }
        }
    }
}
