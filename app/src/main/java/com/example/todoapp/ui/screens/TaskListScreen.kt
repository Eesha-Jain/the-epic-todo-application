package com.example.todoapp.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todoapp.data.db.entities.TaskEntity
import com.example.todoapp.ui.components.ScalingBottomSheet
import com.example.todoapp.ui.components.TaskDetailSheet
import com.example.todoapp.ui.theme.Motion
import com.example.todoapp.ui.theme.SwipeCompleteGreen
import com.example.todoapp.ui.theme.SwipePushOrange
import com.example.todoapp.ui.viewmodel.TaskDetailViewModel
import com.example.todoapp.ui.viewmodel.TaskListEvent
import com.example.todoapp.ui.viewmodel.TaskListViewModel
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// Derives accent color from world name — mirrors OrganizeScreen mapping
private fun taskAccentColor(worldName: String?): Color = when {
    worldName == null -> Color(0xFF9E9E9E)
    worldName.contains("school", ignoreCase = true) -> Color(0xFF5C6BC0)
    worldName.contains("personal", ignoreCase = true) -> Color(0xFF26A69A)
    worldName.contains("work", ignoreCase = true) -> Color(0xFFFFA726)
    else -> Color(0xFF9E9E9E)
}

@Composable
fun TaskListScreen(
    onOpenScratchPad: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenOrganize: () -> Unit,
    onOpenWork: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenImport: () -> Unit = {},
    vm: TaskListViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val detailVm: TaskDetailViewModel = hiltViewModel()

    LaunchedEffect(uiState.selectedTaskId) {
        uiState.selectedTaskId?.let { detailVm.loadTask(it) }
    }
    LaunchedEffect(Unit) {
        vm.events.collectLatest { event ->
            if (event is TaskListEvent.PeakMomentTriggered) triggerHeavyHaptic(context)
        }
    }

    ScalingBottomSheet(
        visible = uiState.selectedTaskId != null,
        onDismiss = { vm.dismissSheet() },
        content = {
            TaskDetailSheet(
                vm = detailVm,
                onOpenFullDetail = { id ->
                    vm.dismissSheet()
                    onOpenDetail(id)
                },
                onDeleteTask = {
                    detailVm.deleteTask()
                    vm.dismissSheet()
                }
            )
        },
        behindContent = {
            Scaffold(
                topBar = {
                    TaskListTopBar(
                        onOpenOrganize = onOpenOrganize,
                        onOpenImport = onOpenImport,
                        onOpenScratchPad = onOpenScratchPad
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { vm.addNewTask() },
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add task")
                    }
                },
                // Bottom nav is handled globally by AppNavGraph — no local bar needed
            ) { padding ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .pointerInput(uiState.pendingNewTaskId) {
                            detectTapGestures { vm.cancelPendingNew() }
                        }
                ) {
                    ProgressRingHeader(done = vm.ringDone, total = vm.ringTotal)

                    val listState = rememberLazyListState()
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "opening_task") { OpeningTaskRow() }

                        items(uiState.visibleTasks, key = { it.id }) { task ->
                            // Resolve category/world for this task
                            val cat = uiState.categories.find { it.id == task.categoryId }
                            val world = if (cat != null)
                                uiState.worlds.find { it.id == cat.worldId }
                            else
                                uiState.worlds.find { it.id == task.worldId }
                            val categoryLabel = cat?.name ?: world?.name
                            val accentColor = taskAccentColor(world?.name)

                            AnimatedVisibility(
                                visible = true,
                                enter = slideInVertically(animationSpec = Motion.snappy()) { -it } + fadeIn()
                            ) {
                                SwipeableTaskRow(
                                    task = task,
                                    today = uiState.today,
                                    isEditing = uiState.editingTaskId == task.id,
                                    isPendingNew = uiState.pendingNewTaskId == task.id,
                                    categoryLabel = categoryLabel,
                                    accentColor = accentColor,
                                    onComplete = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        vm.complete(task)
                                    },
                                    onPush = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vm.push(task)
                                    },
                                    onTapTitle = { vm.startEditing(task.id) },
                                    onLongPress = { vm.selectTask(task.id) },
                                    onOpenDetails = { vm.selectTask(task.id) },
                                    onTitleCommit = { vm.commitEdit(task, it) },
                                    onTitleNext = { vm.submitAndAddNext(task, it) }
                                )
                            }
                        }

                        item(key = "hidden_header") {
                            HiddenTasksHeader(
                                showTomorrow = uiState.showTomorrow,
                                showAll = uiState.showAllHidden,
                                onToggleTomorrow = { vm.toggleShowTomorrow() },
                                onToggleAll = { vm.toggleShowAllHidden() }
                            )
                        }

                        if (uiState.showTomorrow) {
                            items(uiState.tomorrowTasks, key = { "tmr_${it.id}" }) {
                                HiddenTaskRow(task = it, today = uiState.today)
                            }
                        }
                        if (uiState.showAllHidden) {
                            items(uiState.allHiddenTasks, key = { "hid_${it.id}" }) {
                                HiddenTaskRow(task = it, today = uiState.today)
                            }
                        }

                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }

                if (uiState.showPeakMoment) {
                    PeakMomentOverlay(onDismiss = { vm.dismissPeakMoment() })
                }
            }
        }
    )
}

// ─── Progress Ring ───────────────────────────────────────────────────────────

@Composable
private fun ProgressRingHeader(done: Int, total: Int) {
    val progress = if (total > 0) done.toFloat() / total else 1f
    val animProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = Motion.bouncy(),
        label = "ring"
    )
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { animProgress },
                modifier = Modifier.size(52.dp),
                strokeWidth = 4.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text("$done/$total", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = if (progress >= 1f) "All done! 🎉" else "Today's tasks",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = LocalDate.now().let {
                    "${it.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())}, " +
                    "${it.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${it.dayOfMonth}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─── Synthetic opening task ───────────────────────────────────────────────────

@Composable
private fun OpeningTaskRow() {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            "Review today's list ✓",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textDecoration = TextDecoration.LineThrough
        )
    }
}

// ─── Swipeable task row ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTaskRow(
    task: TaskEntity,
    today: LocalDate,
    isEditing: Boolean,
    isPendingNew: Boolean,
    categoryLabel: String?,
    accentColor: Color,
    onComplete: () -> Unit,
    onPush: () -> Unit,
    onTapTitle: () -> Unit,
    onLongPress: () -> Unit,
    onOpenDetails: () -> Unit,
    onTitleCommit: (String) -> Unit,
    onTitleNext: (String) -> Unit
) {
    val fmt = DateTimeFormatter.ISO_LOCAL_DATE
    val todayStr = today.format(fmt)
    val isPastDue = task.dueDate != null && task.dueDate < todayStr
    val isDueToday = task.dueDate == todayStr

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> { onComplete(); true }
                SwipeToDismissBoxValue.EndToStart -> { onPush(); false }
                else -> false
            }
        },
        positionalThreshold = { it * 0.38f }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = { SwipeBackground(dismissState.dismissDirection) },
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true
    ) {
        TaskRowContent(
            task = task,
            isEditing = isEditing,
            isPendingNew = isPendingNew,
            isPastDue = isPastDue,
            isDueToday = isDueToday,
            categoryLabel = categoryLabel,
            accentColor = accentColor,
            onTapTitle = onTapTitle,
            onLongPress = onLongPress,
            onOpenDetails = onOpenDetails,
            onTitleCommit = onTitleCommit,
            onTitleNext = onTitleNext
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeBackground(direction: SwipeToDismissBoxValue?) {
    val color = when (direction) {
        SwipeToDismissBoxValue.StartToEnd -> SwipeCompleteGreen
        SwipeToDismissBoxValue.EndToStart -> SwipePushOrange
        else -> Color.Transparent
    }
    val icon = when (direction) {
        SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Check
        SwipeToDismissBoxValue.EndToStart -> Icons.Default.KeyboardArrowRight
        else -> null
    }
    val alignment = if (direction == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd

    Box(
        Modifier.fillMaxSize().clip(MaterialTheme.shapes.medium).background(color).padding(horizontal = 20.dp),
        contentAlignment = alignment
    ) {
        if (icon != null) Icon(icon, null, tint = Color.White)
    }
}

@Composable
private fun TaskRowContent(
    task: TaskEntity,
    isEditing: Boolean,
    isPendingNew: Boolean,
    isPastDue: Boolean,
    isDueToday: Boolean,
    categoryLabel: String?,
    accentColor: Color,
    onTapTitle: () -> Unit,
    onLongPress: () -> Unit,
    onOpenDetails: () -> Unit,
    onTitleCommit: (String) -> Unit,
    onTitleNext: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var editText by remember(task.id, isEditing) { mutableStateOf(task.title) }

    LaunchedEffect(isEditing) { if (isEditing) focusRequester.requestFocus() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { if (!isEditing) onTapTitle() },
                        onLongPress = { onLongPress() }
                    )
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (task.priority.ordinal > 0) {
                    val dotColor = when (task.priority.name) {
                        "HIGH"   -> MaterialTheme.colorScheme.error
                        "MEDIUM" -> SwipePushOrange
                        else     -> MaterialTheme.colorScheme.primary
                    }
                    Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                    Spacer(Modifier.width(8.dp))
                }

                Column(Modifier.weight(1f)) {
                    if (isEditing) {
                        TextField(
                            value = editText,
                            onValueChange = { editText = it },
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor   = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor   = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { onTitleNext(editText) }),
                            singleLine = true,
                            placeholder = { Text("Task name…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        )
                        // "+ details" affordance — only on the brand-new pending row
                        if (isPendingNew) {
                            TextButton(
                                onClick = { onTitleCommit(editText); onOpenDetails() },
                                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                            ) {
                                Text(
                                    "+ details",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                )
                            }
                        }
                    } else {
                        Text(
                            text = task.title.ifBlank { "New task" },
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isPastDue) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    // Metadata row: category badge + date
                    MetadataRow(
                        categoryLabel = categoryLabel,
                        accentColor = accentColor,
                        startDate = task.startDate,
                        dueDate = task.dueDate,
                        isPastDue = isPastDue,
                        isDueToday = isDueToday,
                    )
                }

                // Right side: warning icon OR subtle › detail affordance
                Spacer(Modifier.width(8.dp))
                if (isPastDue) {
                    Icon(Icons.Default.Warning, "Past due", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                } else if (!isEditing) {
                    // Subtle tap zone — teaches the long-press gesture
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(MaterialTheme.shapes.small)
                            .pointerInput(Unit) {
                                detectTapGestures(onTap = { onOpenDetails() })
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Edit details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataRow(
    categoryLabel: String?,
    accentColor: Color,
    startDate: String?,
    dueDate: String?,
    isPastDue: Boolean,
    isDueToday: Boolean,
) {
    val hasDate = dueDate != null || startDate != null
    if (categoryLabel == null && !hasDate) return

    val fmt = DateTimeFormatter.ofPattern("MMM d")
    val dateColor = when {
        isPastDue || isDueToday -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val dateText = buildString {
        if (startDate != null && dueDate != null) {
            append("◎ ${LocalDate.parse(startDate).format(fmt)} ··· ${LocalDate.parse(dueDate).format(fmt)}")
        } else if (dueDate != null) {
            append("Due ${LocalDate.parse(dueDate).format(fmt)}")
        }
    }

    Spacer(Modifier.height(4.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Category pill — quiet, accent-tinted
        if (categoryLabel != null) {
            Text(
                text = categoryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accentColor.copy(alpha = 0.10f))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
        // Date
        if (dateText.isNotEmpty()) {
            Text(
                text = dateText,
                style = MaterialTheme.typography.labelSmall,
                color = dateColor,
            )
        }
    }
}

// ─── Hidden tasks ─────────────────────────────────────────────────────────────

@Composable
private fun HiddenTasksHeader(
    showTomorrow: Boolean, showAll: Boolean,
    onToggleTomorrow: () -> Unit, onToggleAll: () -> Unit
) {
    Column(Modifier.padding(top = 8.dp)) {
        TextButton(onClick = onToggleTomorrow, modifier = Modifier.fillMaxWidth()) {
            Icon(if (showTomorrow) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("See tomorrow's tasks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = onToggleAll, modifier = Modifier.fillMaxWidth()) {
            Icon(if (showAll) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("See all hidden tasks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HiddenTaskRow(task: TaskEntity, today: LocalDate) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(task.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.weight(1f))
            task.dueDate?.let {
                Text(LocalDate.parse(it).format(DateTimeFormatter.ofPattern("MMM d")), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }
    }
}

// ─── Peak moment ──────────────────────────────────────────────────────────────

@Composable
private fun PeakMomentOverlay(onDismiss: () -> Unit) {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(2500); visible = false; onDismiss() }

    AnimatedVisibility(visible, enter = scaleIn(Motion.bouncy()) + fadeIn(), exit = scaleOut(Motion.smooth()) + fadeOut()) {
        Box(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)).pointerInput(Unit) { detectTapGestures { onDismiss() } },
            contentAlignment = Alignment.Center
        ) {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primary, tonalElevation = 8.dp) {
                Column(Modifier.padding(horizontal = 40.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎉", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("All done!", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    Text("You cleared today's list.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                }
            }
        }
    }
}

// ─── Top bar ──────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskListTopBar(
    onOpenOrganize: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenScratchPad: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    TopAppBar(
        title = { Text("PrioriSees", fontWeight = FontWeight.SemiBold) },
        actions = {
            IconButton(onClick = onOpenScratchPad) { Icon(Icons.Default.EditNote, "Scratch pad") }
            IconButton(onClick = { menuExpanded = true }) { Icon(Icons.Default.MoreVert, "More") }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("Organize") },
                    onClick = { menuExpanded = false; onOpenOrganize() },
                    leadingIcon = { Icon(Icons.Default.Tune, null) },
                )
                DropdownMenuItem(
                    text = { Text("Import tasks") },
                    onClick = { menuExpanded = false; onOpenImport() },
                    leadingIcon = { Icon(Icons.Default.FileUpload, null) },
                )
            }
        }
    )
}

// ─── Haptics ──────────────────────────────────────────────────────────────────

private fun triggerHeavyHaptic(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vm.defaultVibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
    } else {
        @Suppress("DEPRECATION")
        val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(80, 255))
        }
    }
}
