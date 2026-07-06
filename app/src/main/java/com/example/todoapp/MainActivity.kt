package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.todoapp.data.TodoRepository
import com.example.todoapp.ui.TodoViewModel
import com.example.todoapp.ui.TodoViewModelFactory
import com.example.todoapp.ui.theme.TodoappTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.example.todoapp.ui.components.TaskDetailSheet
import com.example.todoapp.ui.TaskListScreen
import com.example.todoapp.ui.CalendarScreen
import java.util.ArrayList

class MainActivity : ComponentActivity() {
    private val repository = TodoRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoappTheme {
                TodoApp(repository)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object List : Screen("list", "List", Icons.Default.List)
    object Calendar : Screen("calendar", "Calendar", Icons.Default.DateRange)
}

@Preview(showBackground = true)
@Composable
fun TodoAppPreview() {
    TodoappTheme {
        TodoApp(TodoRepository())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(repository: TodoRepository) {
    val viewModel: TodoViewModel = viewModel(factory = TodoViewModelFactory(repository))
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val sheetState = rememberModalBottomSheetState()

    var showSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.selectedTask) {
        showSheet = uiState.selectedTask != null
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val items = ArrayList<Screen>()
                items.add(Screen.List)
                items.add(Screen.Calendar)
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.List.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.List.route) {
                TaskListScreen(
                    tasks = uiState.tasks,
                    onTaskClick = { viewModel.onTaskClick(it) },
                    onToggleCompletion = { viewModel.toggleTaskCompletion(it) }
                )
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    tasks = uiState.tasks,
                    onTaskClick = { viewModel.onTaskClick(it) },
                    onToggleCompletion = { viewModel.toggleTaskCompletion(it) }
                )
            }
        }

        if (showSheet && uiState.selectedTask != null) {
            ModalBottomSheet(
                onDismissRequest = {
                    viewModel.onDismissTaskDetail()
                },
                sheetState = sheetState
            ) {
                TaskDetailSheet(task = uiState.selectedTask!!)
            }
        }
    }
}
