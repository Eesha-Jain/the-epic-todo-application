package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.todoapp.ui.theme.SectionLabel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Category
import com.example.todoapp.data.Priority
import com.example.todoapp.data.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    categories: List<Category>,
    onSave: (Task) -> Unit,
    onManageCategories: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now()) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM dd, yyyy") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Create Task", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("What needs to be done?") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Priority", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            Priority.entries.forEach { p ->
                Chip(
                    text = p.name,
                    containerColor = getPriorityColor(p).copy(alpha = 0.3f),
                    selected = priority == p,
                    onClick = { priority = p },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Category", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onManageCategories) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Manage")
            }
        }
        LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
            items(categories) { category ->
                Chip(
                    text = category.name,
                    containerColor = Color(category.color).copy(alpha = 0.3f),
                    selected = selectedCategoryId == category.id,
                    onClick = { selectedCategoryId = category.id },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Duration", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
                onClick = { startDate = startDate.plusDays(1) }, // Simple cycle for demo
                label = { Text("Start: ${startDate.format(dateFormatter)}") },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick = { endDate = endDate.plusDays(1) }, // Simple cycle for demo
                label = { Text("End: ${endDate.format(dateFormatter)}") },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Notes (Markdown)", style = MaterialTheme.typography.titleSmall, color = SectionLabel)
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = { Text("Add some details...") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onSave(
                        Task(
                            title = title,
                            priority = priority,
                            categoryId = selectedCategoryId,
                            startDate = startDate,
                            endDate = endDate,
                            notes = notes
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Create Task", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
