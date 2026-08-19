package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todoapp.ui.navigation.AppNavGraph
import com.example.todoapp.ui.navigation.Routes
import com.example.todoapp.ui.theme.AppTheme
import com.example.todoapp.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Widget tap can pass EXTRA_OPEN_ROUTE to navigate directly to a route.
        val openRoute = intent.getStringExtra("EXTRA_OPEN_ROUTE")

        setContent {
            val vm: MainViewModel = hiltViewModel()
            val useDynamic by vm.useDynamicColor.collectAsState(initial = true)
            val primaryIdx by vm.primaryColorIndex.collectAsState(initial = -1)
            val secondaryIdx by vm.secondaryColorIndex.collectAsState(initial = -1)
            val onboardingDone by vm.onboardingCompleted.collectAsState(initial = true)

            AppTheme(
                useDynamicColor   = useDynamic,
                primaryColorIndex = primaryIdx,
                secondaryColorIndex = secondaryIdx
            ) {
                val startRoute = when {
                    openRoute != null -> openRoute
                    !onboardingDone   -> Routes.ONBOARDING
                    else              -> Routes.TASK_LIST
                }
                AppNavGraph(startRoute = startRoute)
            }
        }
    }
}
