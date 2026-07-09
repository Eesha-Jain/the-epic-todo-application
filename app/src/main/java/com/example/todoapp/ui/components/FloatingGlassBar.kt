package com.example.todoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.SortCriterion
import com.example.todoapp.data.SortOrder
import com.example.todoapp.ui.theme.LightSurface
import com.example.todoapp.ui.theme.TodoappTheme

@Composable
fun FloatingGlassBar(
    sortCriteria: List<SortCriterion>,
    filterCompleted: Boolean,
    onToggleSort: (SortOrder) -> Unit,
    onToggleFilter: () -> Unit,
    onTuneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(vertical = 8.dp)
            .height(56.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        tonalElevation = 8.dp,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onTuneClick,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Icon(Icons.Default.Tune, contentDescription = "Settings", tint = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (sortCriteria.isEmpty() && !filterCompleted) {
                Text(
                    text = "No active filters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (filterCompleted) {
                        item {
                            GlassChip(
                                label = "Hidden",
                                onClick = onToggleFilter
                            )
                        }
                    }
                    items(sortCriteria) { criterion ->
                        GlassChip(
                            label = criterion.order.displayName +
                                    if (criterion.ascending) " ↑" else " ↓",
                            onClick = { onToggleSort(criterion.order) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlassChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                Icons.Default.Close,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview
@Composable
fun FloatingGlassBarPreview() {
    TodoappTheme {
        Box(modifier = Modifier.fillMaxSize().background(LightSurface)) {
            FloatingGlassBar(
                sortCriteria = listOf(SortCriterion(SortOrder.START_DATE), SortCriterion(SortOrder.PRIORITY, ascending = false)),
                filterCompleted = true,
                onToggleSort = {},
                onToggleFilter = {},
                onTuneClick = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
