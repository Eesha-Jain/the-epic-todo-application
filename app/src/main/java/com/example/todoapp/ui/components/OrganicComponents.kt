package com.example.todoapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.Category
import com.example.todoapp.data.Priority
import com.example.todoapp.ui.theme.CompletedGreen
import com.example.todoapp.ui.theme.SubtleGray

// ── OrganicCheckCircle ────────────────────────────────────────────────────────

/**
 * Replaces the boxy M3 [Checkbox] throughout the app.
 * Unchecked: a plain ring. Checked: filled [CompletedGreen] circle with a white ✓.
 */
@Composable
fun OrganicCheckCircle(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    val strokeColor = SubtleGray.copy(alpha = 0.55f)
    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (checked) drawCircle(color = CompletedGreen)
            else         drawCircle(color = strokeColor, style = Stroke(width = 1.6.dp.toPx()))
        }
        if (checked) {
            Icon(
                Icons.Default.Check, contentDescription = null,
                modifier = Modifier.size(size * 0.55f),
                tint     = Color.White
            )
        }
    }
}

// ── PriorityDot ───────────────────────────────────────────────────────────────

/** Small trailing filled dot in the priority colour — replaces the flag icon. */
@Composable
fun PriorityDot(priority: Priority, size: Dp = 9.dp) {
    Canvas(modifier = Modifier.size(size)) {
        drawCircle(color = getPriorityColor(priority))
    }
}

// ── CategoryBadge ─────────────────────────────────────────────────────────────

/** Emoji + NAME pill badge. Used in list card metadata rows. */
@Composable
fun CategoryBadge(category: Category, modifier: Modifier = Modifier) {
    val label = buildString {
        category.icon?.let { append(it); append(" ") }
        append(category.name)
    }
    Surface(
        color    = Color(category.color).copy(alpha = 0.35f),
        shape    = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text     = label,
            style    = MaterialTheme.typography.labelSmall,
            color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

// ── TaskIconCircle ────────────────────────────────────────────────────────────

/**
 * Category-tinted circle showing an optional emoji icon.
 * Used in the detail sheet header and the task card (when icon set).
 */
@Composable
fun TaskIconCircle(
    icon: String?,
    tintColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    Surface(
        shape    = CircleShape,
        color    = tintColor.copy(alpha = 0.22f),
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text     = icon ?: "✓",
                fontSize = (size.value * 0.42f).sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

// ── DatePill ──────────────────────────────────────────────────────────────────

/** Small pill badge for a date range. No outline — soft secondaryContainer tint. */
@Composable
fun DatePill(text: String, modifier: Modifier = Modifier) {
    Surface(
        color    = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        shape    = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text     = text,
            style    = MaterialTheme.typography.labelSmall,
            color    = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
