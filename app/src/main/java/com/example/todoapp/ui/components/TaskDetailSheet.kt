package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.Task
import com.mikepenz.markdown.m3.Markdown

@Composable
fun TaskDetailSheet(task: Task) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            SuggestionChip(
                onClick = { },
                label = { Text(task.priority.name) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            SuggestionChip(
                onClick = { },
                label = { Text(task.category.name) }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Notes",
            style = MaterialTheme.typography.titleLarge,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (task.notes.isNotEmpty()) {
            Markdown(
                content = task.notes,
                modifier = Modifier.fillMaxWidth()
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
