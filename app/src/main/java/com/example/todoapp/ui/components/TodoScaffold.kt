package com.example.todoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.SortCriterion
import com.example.todoapp.data.SortOrder
import com.example.todoapp.ui.GroupingOrder
import com.example.todoapp.ui.theme.LightSurface
import com.example.todoapp.ui.theme.TodoappTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScaffold(
    sortCriteria: List<SortCriterion>,
    groupingOrder: GroupingOrder,
    filterCompleted: Boolean,
    onToggleSort: (SortOrder) -> Unit,
    onUpdateGrouping: (GroupingOrder) -> Unit,
    onToggleFilter: () -> Unit,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showControlSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = topBar,
        bottomBar = bottomBar,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            content(innerPadding)
            
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = innerPadding.calculateBottomPadding() + 8.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingGlassBar(
                    sortCriteria = sortCriteria,
                    filterCompleted = filterCompleted,
                    onToggleSort = onToggleSort,
                    onToggleFilter = onToggleFilter,
                    onTuneClick = { showControlSheet = true },
                    modifier = Modifier.weight(1f)
                )

                Box(modifier = Modifier.size(56.dp)) {
                    floatingActionButton()
                }
            }
        }

        if (showControlSheet) {
            ModalBottomSheet(
                onDismissRequest = { showControlSheet = false },
                sheetState = sheetState
            ) {
                ControlBottomSheet(
                    sortCriteria = sortCriteria,
                    groupingOrder = groupingOrder,
                    filterCompleted = filterCompleted,
                    onToggleSort = onToggleSort,
                    onUpdateGrouping = onUpdateGrouping,
                    onToggleFilter = onToggleFilter
                )
            }
        }
    }
}