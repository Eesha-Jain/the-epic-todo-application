package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Category
import com.example.todoapp.data.Task
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import androidx.compose.ui.tooling.preview.Preview
import com.example.todoapp.data.Priority
import com.example.todoapp.ui.theme.TodoappTheme
import java.time.LocalDate

@Composable
fun TaskDetailSheet(task: Task, category: Category?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Chip(
                text = task.priority.name,
                containerColor = getPriorityColor(task.priority).copy(alpha = 0.3f)
            )
            category?.let { cat ->
                Spacer(modifier = Modifier.width(8.dp))
                Chip(
                    text = cat.name,
                    containerColor = Color(cat.color).copy(alpha = 0.3f)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Notes",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (task.notes.isNotEmpty()) {
            Markdown(
                content = task.notes,
                modifier = Modifier.fillMaxWidth(),
                typography = markdownTypography(
                    h1 = MaterialTheme.typography.headlineMedium,
                    h2 = MaterialTheme.typography.headlineSmall,
                    h3 = MaterialTheme.typography.titleLarge,
                    text = MaterialTheme.typography.bodyLarge
                )
            )
        } else {
            Text(
                text = "No notes provided.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}