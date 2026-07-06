package com.example.todoapp.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.Task
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*
import java.util.ArrayList
import kotlin.math.max
import kotlin.math.min

@Composable
fun CalendarScreen(
    tasks: List<Task>,
    onTaskClick: (Task) -> Unit,
    onToggleCompletion: (Task) -> Unit
) {
    val today = remember { LocalDate.now() }
    val days = remember { 
        val list = ArrayList<LocalDate>()
        for (i in 0..6) {
            list.add(today.plusDays(i.toLong()))
        }
        list
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Next 7 Days",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            days.forEach { day ->
                val isToday = day == today
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isToday) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            shape = MaterialTheme.shapes.small
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            GanttChart(
                tasks = tasks,
                startDate = today,
                daysCount = 7,
                onTaskClick = onTaskClick,
                onToggleCompletion = onToggleCompletion
            )
        }
    }
}

@Composable
fun GanttChart(
    tasks: List<Task>,
    startDate: LocalDate,
    daysCount: Int,
    onTaskClick: (Task) -> Unit,
    onToggleCompletion: (Task) -> Unit
) {
    val rowHeight = 60.dp
    val chartHeight = rowHeight * Math.max(tasks.size, 10)
    
    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animationProgress.animateTo(1f, animationSpec = tween(1000, easing = FastOutSlowInEasing))
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight)
            .pointerInput(tasks) {
                detectTapGestures { offset ->
                    val rowIndex = (offset.y / rowHeight.toPx()).toInt()
                    if (rowIndex >= 0 && rowIndex < tasks.size) {
                        val task = tasks[rowIndex]
                        if (offset.x < 100f) {
                            onToggleCompletion(task)
                        } else {
                            onTaskClick(task)
                        }
                    }
                }
            }
    ) {
        val widthPerDay = size.width / daysCount
        val rowHeightPx = rowHeight.toPx()

        for (i in 1 until daysCount) {
            val x = i * widthPerDay
            drawLine(
                color = Color.LightGray.copy(alpha = 0.5f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }

        for (index in 0 until tasks.size) {
            val task = tasks[index]
            val y = index * rowHeightPx + rowHeightPx / 4
            val barHeight = rowHeightPx / 2
            
            val startOffsetDays = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(startDate, task.startDate).toInt())
            val durationDays = java.time.temporal.ChronoUnit.DAYS.between(task.startDate, task.endDate).toInt() + 1
            
            val actualStart = Math.max(0, startOffsetDays)
            val actualEnd = Math.min(daysCount, startOffsetDays + durationDays)
            
            if (actualStart < daysCount && actualEnd > 0) {
                val startX = actualStart * widthPerDay
                val endX = actualEnd * widthPerDay
                val barWidth = (endX - startX) * animationProgress.value

                val color = getPriorityColor(task.priority).copy(alpha = if (task.isCompleted) 0.3f else 0.8f)

                drawRoundRect(
                    color = color,
                    topLeft = Offset(startX + 4.dp.toPx(), y),
                    size = Size(Math.max(barWidth - 8.dp.toPx(), 20f), barHeight),
                    cornerRadius = CornerRadius(16f, 16f)
                )

                drawIntoCanvas { canvas ->
                    val paint = android.graphics.Paint().apply {
                        this.color = android.graphics.Color.BLACK
                        this.textSize = 14.sp.toPx()
                        this.isAntiAlias = true
                        this.alpha = if (task.isCompleted) 100 else 255
                    }
                    canvas.nativeCanvas.drawText(
                        task.title,
                        startX + 12.dp.toPx(),
                        y + barHeight / 2 + 5.dp.toPx(),
                        paint
                    )
                }
            }
            
            val indicatorColor = if (task.isCompleted) Color(0xFF4CAF50) else Color.Gray
            drawCircle(
                color = indicatorColor,
                radius = 8.dp.toPx(),
                center = Offset(20.dp.toPx(), y + barHeight / 2)
            )
        }
    }
}
