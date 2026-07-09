package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.todoapp.data.PreferencesRepository
import com.example.todoapp.data.TodoRepository
import com.example.todoapp.ui.*
import com.example.todoapp.ui.theme.TodoappTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.todoapp.ui.components.TaskDetailSheet
import com.example.todoapp.ui.components.TaskEditorSheet
import com.example.todoapp.ui.components.CategoryManagerSheet
import com.example.todoapp.ui.components.TodoScaffold
import java.util.ArrayList

class MainActivity : ComponentActivity() {
    private val repository = TodoRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferencesRepository = PreferencesRepository(this)
        setContent {
            TodoappTheme {
                TodoApp(repository, preferencesRepository)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object List : Screen("list", "List", Icons.AutoMirrored.Filled.List)
    object Calendar : Screen("calendar", "Timeline", Icons.Default.DateRange)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

enum class SheetType {
    DETAIL, EDITOR, CATEGORIES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(repository: TodoRepository, preferencesRepository: PreferencesRepository) {
    val viewModel: TodoViewModel = viewModel(
        factory = TodoViewModelFactory(repository, preferencesRepository)
    )
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var currentSheet by remember { mutableStateOf<SheetType?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.selectedTask) {
        if (uiState.selectedTask != null) {
            currentSheet = SheetType.DETAIL
            showSheet = true
        }
    }

    TodoScaffold(
        sortCriteria = uiState.sortCriteria,
        groupingOrder = uiState.groupingOrder,
        filterCompleted = uiState.filterCompleted,
        onToggleSort = { viewModel.cycleSortCriterion(it) },
        onUpdateGrouping = { viewModel.updateGroupingOrder(it) },
        onToggleFilter = { viewModel.toggleFilterCompleted() },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PrioriSees", style = MaterialTheme.typography.headlineMedium) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    currentSheet = SheetType.EDITOR
                    showSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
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
                    groupedTasks = uiState.groupedTasks,
                    groupingOrder = uiState.groupingOrder,
                    categoryMap = uiState.categoryMap,
                    onTaskClick = { viewModel.onTaskClick(it) },
                    onToggleCompletion = { viewModel.toggleTaskCompletion(it) },
                    onDeleteTask = { viewModel.deleteTask(it.id) }
                )
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    tasks = uiState.tasks,
                    categories = uiState.categoryMap,
                    defaultDaysCount = uiState.calendarDaysCount,
                    onTaskClick = { viewModel.onTaskClick(it) },
                    onToggleCompletion = { viewModel.toggleTaskCompletion(it) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    calendarDaysCount    = uiState.calendarDaysCount,
                    onUpdateDaysCount    = { viewModel.updateCalendarDaysCount(it) },
                    sortCriteria         = uiState.sortCriteria,
                    groupingOrder        = uiState.groupingOrder,
                    filterCompleted      = uiState.filterCompleted,
                    onToggleSort         = { viewModel.cycleSortCriterion(it) },
                    onUpdateGrouping     = { viewModel.updateGroupingOrder(it) },
                    onToggleFilter       = { viewModel.toggleFilterCompleted() },
                    onBack               = { navController.popBackStack() }
                )
            }
        }

        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showSheet = false
                    if (currentSheet == SheetType.DETAIL) viewModel.onDismissTaskDetail()
                    currentSheet = null
                },
                sheetState = sheetState
            ) {
                when (currentSheet) {
                    SheetType.DETAIL -> {
                        uiState.selectedTask?.let { task ->
                            TaskDetailSheet(task = task, category = uiState.categoryMap[task.categoryId])
                        }
                    }
                    SheetType.EDITOR -> {
                        TaskEditorSheet(
                            categories = uiState.categories,
                            onSave = {
                                viewModel.addTask(it)
                                showSheet = false
                                currentSheet = null
                            },
                            onManageCategories = {
                                currentSheet = SheetType.CATEGORIES
                            }
                        )
                    }
                    SheetType.CATEGORIES -> {
                        CategoryManagerSheet(
                            categories = uiState.categories,
                            onAddCategory = { viewModel.addCategory(it) }
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}
