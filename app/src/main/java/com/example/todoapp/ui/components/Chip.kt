package com.example.todoapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.todoapp.ui.theme.SubtleGray
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Priority
import com.example.todoapp.ui.theme.PriorityHigh
import com.example.todoapp.ui.theme.PriorityLow
import com.example.todoapp.ui.theme.PriorityMedium

@Composable
fun Chip(
    text: String,
    containerColor: Color,
    modifier: Modifier = Modifier,
    selected: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val isSelectable = onClick != null
    
    Surface(
        color = if (selected) containerColor else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        border = if (isSelectable && !selected) BorderStroke(1.dp, SubtleGray.copy(alpha = 0.5f)) else null,
        modifier = modifier.then(
            if (isSelectable) Modifier.clickable { onClick.invoke() } else Modifier
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
    }
}

fun getPriorityColor(priority: Priority): Color {
    return when (priority) {
        Priority.HIGH -> PriorityHigh
        Priority.MEDIUM -> PriorityMedium
        Priority.LOW -> PriorityLow
    }
}
