package com.example.todoapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.SortCriterion
import com.example.todoapp.data.SortOrder
import com.example.todoapp.ui.components.groupingOrderLabel
import com.example.todoapp.ui.components.sortOrderLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    // Calendar settings
    calendarDaysCount: Int,
    onUpdateDaysCount: (Int) -> Unit,
    // Task list defaults
    sortCriteria: List<SortCriterion>,
    groupingOrder: GroupingOrder,
    filterCompleted: Boolean,
    onToggleSort: (SortOrder) -> Unit,
    onUpdateGrouping: (GroupingOrder) -> Unit,
    onToggleFilter: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ── Task List Defaults ────────────────────────────────────────────
            Text(
                "Task List Defaults",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Saved automatically — applied every time you open the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Filter
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Filter",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = filterCompleted,
                                onClick = onToggleFilter,
                                role = Role.Switch
                            )
                            .padding(vertical = 8.dp)
                    ) {
                        Text("Hide Completed Tasks", modifier = Modifier.weight(1f))
                        Switch(checked = filterCompleted, onCheckedChange = null)
                    }
                }
            }

            // Sort order
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Sort By",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Tap once to sort ascending (↑), again for descending (↓), again to remove.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                }
            }

            // Grouping
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Group By",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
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

            HorizontalDivider()

            // ── Calendar View Settings ────────────────────────────────────────
            Text(
                "Calendar View Settings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Visible Days", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "$calendarDaysCount days",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Slider(
                        value = calendarDaysCount.toFloat(),
                        onValueChange = { onUpdateDaysCount(it.toInt()) },
                        valueRange = 1f..14f,
                        steps = 13
                    )

                    Text(
                        "Adjust how many days are visible at once in the Timeline view.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
