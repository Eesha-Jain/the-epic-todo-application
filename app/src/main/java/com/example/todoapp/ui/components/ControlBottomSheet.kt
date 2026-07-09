package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.SortCriterion
import com.example.todoapp.data.SortOrder
import com.example.todoapp.ui.GroupingOrder

/** Maps enum values to human-readable labels used across the UI. */
fun sortOrderLabel(order: SortOrder): String = when (order) {
    SortOrder.START_DATE  -> "Start Date"
    SortOrder.END_DATE    -> "End Date"
    SortOrder.PRIORITY    -> "Priority"
    SortOrder.CATEGORY    -> "Category"
    SortOrder.TITLE       -> "Title"
}

fun groupingOrderLabel(order: GroupingOrder): String = when (order) {
    GroupingOrder.NONE       -> "None"
    GroupingOrder.CATEGORY   -> "Category"
    GroupingOrder.START_DATE -> "Start Date"
    GroupingOrder.END_DATE   -> "End Date"
    GroupingOrder.PRIORITY   -> "Priority"
}

@Composable
fun ControlBottomSheet(
    sortCriteria: List<SortCriterion>,
    groupingOrder: GroupingOrder,
    filterCompleted: Boolean,
    onToggleSort: (SortOrder) -> Unit,
    onUpdateGrouping: (GroupingOrder) -> Unit,
    onToggleFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            "Sort & Group",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // ── Filter ────────────────────────────────────────────────────────────
        Text(
            "Filter",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = filterCompleted,
                    onClick = { onToggleFilter() },
                    role = Role.Switch
                )
                .padding(vertical = 8.dp)
        ) {
            Text("Hide Completed Tasks", modifier = Modifier.weight(1f))
            Switch(checked = filterCompleted, onCheckedChange = null)
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

        // ── Sort ──────────────────────────────────────────────────────────────
        Text(
            "Sort By",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Text(
            "Tap once to sort ascending (↑), again for descending (↓), again to remove.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SortOrder.entries.forEach { order ->
                val criterion = sortCriteria.find { it.order == order }
                val isSelected = criterion != null
                FilterChip(
                    selected = isSelected,
                    onClick = { onToggleSort(order) },
                    label = { Text(sortOrderLabel(order)) },
                    leadingIcon = if (isSelected) {
                        {
                            val index = sortCriteria.indexOf(criterion) + 1
                            Badge { Text(index.toString()) }
                        }
                    } else null,
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = if (criterion.ascending) Icons.Default.ArrowUpward
                                              else Icons.Default.ArrowDownward,
                                contentDescription = if (criterion.ascending) "Ascending" else "Descending",
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else null
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

        // ── Group ─────────────────────────────────────────────────────────────
        Text(
            "Group By",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Column(Modifier.selectableGroup()) {
            GroupingOrder.entries.forEach { group ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (groupingOrder == group),
                            onClick = { onUpdateGrouping(group) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = (groupingOrder == group),
                        onClick = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(text = groupingOrderLabel(group))
                }
            }
        }
    }
}
