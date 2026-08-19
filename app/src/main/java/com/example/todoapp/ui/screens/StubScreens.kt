package com.example.todoapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// TaskListScreen, OnboardingScreen, ScratchPadScreen are in their own files.
// These stubs cover beats not yet implemented.

@Composable
fun TaskDetailScreen(taskId: String, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Task Detail $taskId — TODO-405-DET")
    }
}

@Composable
fun WorkScreen(onBack: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Work — TODO-408-WRK")
    }
}

@Composable
fun ReviewScreen(onBack: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Review — TODO-409-RVW")
    }
}
