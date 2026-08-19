package com.example.todoapp.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todoapp.ui.screens.ImportScreen
import com.example.todoapp.ui.screens.OnboardingScreen
import com.example.todoapp.ui.screens.OrganizeScreen
import com.example.todoapp.ui.screens.ReviewScreen
import com.example.todoapp.ui.screens.ScratchPadScreen
import com.example.todoapp.ui.screens.TaskDetailScreen
import com.example.todoapp.ui.screens.TaskListScreen
import com.example.todoapp.ui.screens.WorkScreen
import com.example.todoapp.ui.theme.Motion

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val bottomTabs = listOf(
    BottomTab(Routes.TASK_LIST, "Today", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
    BottomTab(Routes.WORK,      "Work",  Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomTab(Routes.REVIEW,    "Review", Icons.Filled.History, Icons.Outlined.History),
)

// Routes where the bottom nav should be hidden
private val noNavBarRoutes = setOf(
    Routes.ONBOARDING,
    Routes.SCRATCH_PAD,
    Routes.TASK_DETAIL.substringBefore("{"),  // "task_detail/"
    Routes.ORGANIZE,
    Routes.IMPORT,
)

@Composable
fun AppNavGraph(startRoute: String = Routes.TASK_LIST) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Show bottom nav only on the 3 tab routes
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                GlassBottomNav(
                    tabs = bottomTabs,
                    currentRoute = currentRoute,
                    onTabSelected = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(Routes.TASK_LIST) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onFinished = {
                        navController.navigate(Routes.TASK_LIST) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.TASK_LIST) {
                TaskListScreen(
                    onOpenScratchPad = { navController.navigate(Routes.SCRATCH_PAD) },
                    onOpenDetail = { taskId -> navController.navigate(Routes.taskDetail(taskId)) },
                    onOpenOrganize = { navController.navigate(Routes.ORGANIZE) },
                    onOpenWork = { navController.navigate(Routes.WORK) },
                    onOpenReview = { navController.navigate(Routes.REVIEW) },
                    onOpenImport = { navController.navigate(Routes.IMPORT) },
                )
            }
            composable(Routes.SCRATCH_PAD) {
                ScratchPadScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.TASK_DETAIL,
                arguments = listOf(navArgument("taskId") { type = NavType.StringType })
            ) { backStack ->
                val taskId = backStack.arguments?.getString("taskId") ?: return@composable
                TaskDetailScreen(taskId = taskId, onBack = { navController.popBackStack() })
            }
            composable(Routes.ORGANIZE) {
                OrganizeScreen(
                    onBack = { navController.popBackStack() },
                    onOpenImport = { navController.navigate(Routes.IMPORT) },
                )
            }
            composable(Routes.IMPORT) {
                ImportScreen(
                    onBack = { navController.popBackStack() },
                    onImportComplete = {
                        navController.navigate(Routes.TASK_LIST) {
                            popUpTo(Routes.TASK_LIST) { inclusive = false }
                        }
                    },
                )
            }
            composable(Routes.WORK) {
                WorkScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.REVIEW) {
                ReviewScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

// ── Glass Bottom Navigation Bar ───────────────────────────────────────────────

@Composable
private fun GlassBottomNav(
    tabs: List<BottomTab>,
    currentRoute: String?,
    onTabSelected: (String) -> Unit,
) {
    // Outer shadow that casts upward onto the content
    Box(
        modifier = Modifier.shadow(
            elevation = 16.dp,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            ambientColor = Color.Black.copy(alpha = 0.08f),
            spotColor = Color.Black.copy(alpha = 0.12f),
        )
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            tonalElevation = 0.dp,  // suppress Material tonal tint — keep pure glass
        ) {
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                modifier = Modifier.navigationBarsPadding(),
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route

                    // Scale-only active indicator (no pill)
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.18f else 1f,
                        animationSpec = Motion.snappy(),
                        label = "tab_icon_scale_${tab.label}",
                    )
                    val labelAlpha by animateFloatAsState(
                        targetValue = if (selected) 1f else 0.55f,
                        animationSpec = Motion.snappy(),
                        label = "tab_label_alpha_${tab.label}",
                    )

                    NavigationBarItem(
                        selected = selected,
                        onClick = { onTabSelected(tab.route) },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                                tint = if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        label = {
                            Text(
                                tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.graphicsLayer { alpha = labelAlpha },
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent,  // no pill
                        ),
                    )
                }
            }
        }
    }
}
