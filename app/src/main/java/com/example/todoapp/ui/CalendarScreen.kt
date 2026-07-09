package com.example.todoapp.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.todoapp.ui.theme.CompletedGreen
import com.example.todoapp.ui.theme.OnColoredSurface
import com.example.todoapp.ui.theme.SectionLabel
import com.example.todoapp.ui.theme.SubtleGray
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Category
import com.example.todoapp.data.Task
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import com.example.todoapp.data.Priority
import com.example.todoapp.ui.theme.TodoappTheme
import java.util.ArrayList

@Composable
fun CalendarScreen(
    tasks: List<Task>,
    categories: Map<String, Category>,
    defaultDaysCount: Int,
    onTaskClick: (Task) -> Unit,
    onToggleCompletion: (Task) -> Unit
) {
    val today = remember { LocalDate.now() }
    
    // Zoom state
    var zoomDate by remember { mutableStateOf<LocalDate?>(null) }
    
    val effectiveDaysCount = if (zoomDate != null) 3 else defaultDaysCount
    val effectiveStartDate = zoomDate?.minusDays(1) ?: today

    val days = remember(effectiveStartDate, effectiveDaysCount) { 
        val list = ArrayList<LocalDate>()
        for (i in 0 until effectiveDaysCount) {
            list.add(effectiveStartDate.plusDays(i.toLong()))
        }
        list
    }

    // Keep only tasks that overlap the visible window; preserve the ViewModel's sort/filter order.
    val visibleTasks = remember(tasks, effectiveStartDate, effectiveDaysCount) {
        val windowEnd = effectiveStartDate.plusDays(effectiveDaysCount.toLong() - 1)
        tasks.filter { task ->
            !task.startDate.isAfter(windowEnd) && !task.endDate.isBefore(effectiveStartDate)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (zoomDate != null) {
                IconButton(onClick = { zoomDate = null }, modifier = Modifier.padding(end = 8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Reset Zoom")
                }
            }
            Text(
                text = if (zoomDate != null) "Daily Focus" else "$defaultDaysCount-Day Timeline",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            // Left rail spacer
            Spacer(modifier = Modifier.width(40.dp))
            
            days.forEach { day ->
                val isToday = day == today
                val isZoomed = day == zoomDate
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isZoomed -> MaterialTheme.colorScheme.primaryContainer
                                isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                else -> Color.Transparent
                            }
                        )
                        .clickable {
                            zoomDate = if (zoomDate == day) null else day
                        }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, LocalConfiguration.current.locales[0]),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday || isZoomed) MaterialTheme.colorScheme.primary else SectionLabel
                    )
                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isToday || isZoomed) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday || isZoomed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 4.dp), thickness = 0.5.dp, color = SubtleGray.copy(alpha = 0.5f))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            GanttChart(
                tasks = visibleTasks,
                categories = categories,
                startDate = effectiveStartDate,
                daysCount = effectiveDaysCount,
                onTaskClick = onTaskClick,
                onToggleCompletion = onToggleCompletion
            )
        }
    }
}

@Composable
fun GanttChart(
    tasks: List<Task>,
    categories: Map<String, Category>,
    startDate: LocalDate,
    daysCount: Int,
    onTaskClick: (Task) -> Unit,
    onToggleCompletion: (Task) -> Unit
) {
    val rowHeight = 64.dp
    val chartHeight = rowHeight * tasks.size.coerceAtLeast(12)
    
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
    val textColor = MaterialTheme.colorScheme.onSurface
    val textLayoutHeight = remember(textMeasurer, labelStyle) {
        textMeasurer.measure("A", labelStyle).size.height.toFloat()
    }

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(tasks, startDate, daysCount) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight)
            .pointerInput(tasks, startDate, daysCount) {
                detectTapGestures { offset ->
                    val rowIndex = (offset.y / rowHeight.toPx()).toInt()
                    if (rowIndex >= 0 && rowIndex < tasks.size) {
                        val task = tasks[rowIndex]
                        // Left rail hit test
                        if (offset.x < 40.dp.toPx()) {
                            onToggleCompletion(task)
                        } else {
                            onTaskClick(task)
                        }
                    }
                }
            }
    ) {
        val railWidth = 40.dp.toPx()
        val contentWidth = size.width - railWidth
        val widthPerDay = contentWidth / daysCount
        val rowHeightPx = rowHeight.toPx()

        // Draw vertical grid lines
        for (i in 0..daysCount) {
            val x = railWidth + i * widthPerDay
            drawLine(
                color = SubtleGray.copy(alpha = 0.2f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }

        for ((index, element) in tasks.withIndex()) {
            val task = element
            val category = categories[task.categoryId]
            val y = index * rowHeightPx + (rowHeightPx * 0.25f)
            val barHeight = rowHeightPx * 0.5f
            
            // Date logic
            val daysFromStart = ChronoUnit.DAYS.between(startDate, task.startDate).toInt()
            val totalDuration = ChronoUnit.DAYS.between(task.startDate, task.endDate).toInt() + 1
            
            val visibleStart = 0.coerceAtLeast(daysFromStart)
            val visibleEnd = daysCount.coerceAtMost(daysFromStart + totalDuration)
            
            // Check if task is at least partially visible
            if (daysFromStart + totalDuration > 0 && daysFromStart < daysCount) {
                val startX = railWidth + (visibleStart * widthPerDay)
                val endX = railWidth + (visibleEnd * widthPerDay)
                val barWidth = (endX - startX) * animationProgress.value

                val baseColor = category?.let { Color(it.color) } ?: SectionLabel
                val barColor = baseColor.copy(alpha = if (task.isCompleted) 0.15f else 0.8f)

                // UI Improvement: Ensure minimum width for visibility
                val minWidth = 32.dp.toPx()
                val actualBarWidth = (barWidth - 8.dp.toPx()).coerceAtLeast(minWidth)

                // Draw task bar
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(startX + 4.dp.toPx(), y),
                    size = Size(actualBarWidth, barHeight),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )

                // Draw Overflow Arrows
                if (daysFromStart < 0) {
                    val path = Path().apply {
                        moveTo(startX + 10.dp.toPx(), y + barHeight * 0.3f)
                        lineTo(startX + 4.dp.toPx(), y + barHeight * 0.5f)
                        lineTo(startX + 10.dp.toPx(), y + barHeight * 0.7f)
                    }
                    drawPath(path, color = OnColoredSurface.copy(alpha = 0.6f))
                }
                
                if (daysFromStart + totalDuration > daysCount) {
                    val path = Path().apply {
                        moveTo(endX - 10.dp.toPx(), y + barHeight * 0.3f)
                        lineTo(endX - 4.dp.toPx(), y + barHeight * 0.5f)
                        lineTo(endX - 10.dp.toPx(), y + barHeight * 0.7f)
                    }
                    drawPath(path, color = OnColoredSurface.copy(alpha = 0.6f))
                }

                // Title text
                val textPadding = 12.dp.toPx()
                val availableTextWidth = actualBarWidth - (textPadding * 2)

                if (availableTextWidth > 40f) {
                    drawText(
                        textMeasurer = textMeasurer,
                        text = task.title,
                        style = labelStyle.copy(
                            color = textColor.copy(alpha = if (task.isCompleted) 0.24f else 0.78f)
                        ),
                        topLeft = Offset(
                            x = startX + textPadding,
                            y = y + (barHeight - textLayoutHeight) / 2f
                        ),
                        size = Size(availableTextWidth, barHeight),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                } else {
                    // Dot indicator for bars too narrow for any text
                    drawCircle(
                        color = textColor.copy(alpha = 0.3f),
                        radius = 3.dp.toPx(),
                        center = Offset(startX + actualBarWidth / 2 + 4.dp.toPx(), y + barHeight / 2)
                    )
                }
            }
            
            // Completion indicator in the left rail
            val indicatorColor = if (task.isCompleted) CompletedGreen else SubtleGray
            drawCircle(
                color = indicatorColor,
                radius = 8.dp.toPx(),
                center = Offset(20.dp.toPx(), y + barHeight / 2),
                style = if (task.isCompleted) Fill else Stroke(2.dp.toPx())
            )
        }
    }
}