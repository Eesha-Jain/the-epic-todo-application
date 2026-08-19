package com.example.todoapp.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todoapp.ui.theme.Motion
import com.example.todoapp.ui.viewmodel.ImportSource
import com.example.todoapp.ui.viewmodel.ImportStep
import com.example.todoapp.ui.viewmodel.ImportViewModel
import com.example.todoapp.ui.viewmodel.ParsedTask

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    onBack: () -> Unit,
    onImportComplete: () -> Unit,
    vm: ImportViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsState()

    // Handle "Complete" step — notify caller to pop back to task list
    LaunchedEffect(state.step) {
        if (state.step is ImportStep.Complete) {
            onImportComplete()
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { vm.parseCsvFromUri(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (state.step) {
                            is ImportStep.SourceSelect -> "Import Tasks"
                            is ImportStep.DataEntry -> "Add Your Tasks"
                            is ImportStep.Preview -> "Review"
                            is ImportStep.Complete -> "Done"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            when (state.step) {
                                is ImportStep.SourceSelect -> onBack()
                                else -> vm.back()
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                (slideInHorizontally(animationSpec = Motion.smooth()) { it } + fadeIn(Motion.smooth())) togetherWith
                (slideOutHorizontally(animationSpec = Motion.smooth()) { -it } + fadeOut(Motion.smooth()))
            },
            label = "import_step",
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { step ->
            when (step) {
                is ImportStep.SourceSelect -> SourceSelectStep(
                    onSelectNotion = { vm.selectSource(ImportSource.NotionCsv) },
                    onSelectPlainText = { vm.selectSource(ImportSource.PlainText) },
                )
                is ImportStep.DataEntry -> DataEntryStep(
                    source = step.source,
                    pasteText = state.pasteText,
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onPasteTextChange = vm::updatePasteText,
                    onParsePlainText = vm::parsePlainText,
                    onPickFile = { fileLauncher.launch("text/*") },
                )
                is ImportStep.Preview -> PreviewStep(
                    tasks = step.tasks,
                    filename = step.filename,
                    isLoading = state.isLoading,
                    onConfirm = vm::confirmImport,
                )
                is ImportStep.Complete -> {
                    // Handled by LaunchedEffect — render nothing
                    Box(Modifier.fillMaxSize())
                }
            }
        }
    }
}

// ── Step 1: Source Select ─────────────────────────────────────────────────────

@Composable
private fun SourceSelectStep(
    onSelectNotion: () -> Unit,
    onSelectPlainText: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            "Where are your tasks?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))

        // Canvas — coming soon
        SourceTile(
            icon = { Icon(Icons.Default.Lock, null, modifier = Modifier.size(22.dp)) },
            title = "Canvas / LMS",
            subtitle = "Coming soon",
            badge = "Soon",
            enabled = false,
            onClick = {},
        )

        // Notion CSV
        SourceTile(
            icon = { Icon(Icons.Default.Description, null, modifier = Modifier.size(22.dp)) },
            title = "Notion CSV",
            subtitle = "Export your database as CSV and pick the file",
            enabled = true,
            onClick = onSelectNotion,
        )

        // Plain text
        SourceTile(
            icon = { Icon(Icons.AutoMirrored.Filled.Notes, null, modifier = Modifier.size(22.dp)) },
            title = "Plain text",
            subtitle = "Paste a list — one task per line",
            enabled = true,
            onClick = onSelectPlainText,
        )
    }
}

@Composable
private fun SourceTile(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    badge: String? = null,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            pressed -> 0.97f
            else -> 1f
        },
        animationSpec = Motion.snappy(),
        label = "source_tile_scale",
    )
    val alpha = if (enabled) 1f else 0.45f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                        onTap = { onClick() },
                    )
                }
            },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) { icon() }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

// ── Step 2: Data Entry ────────────────────────────────────────────────────────

@Composable
private fun DataEntryStep(
    source: ImportSource,
    pasteText: String,
    isLoading: Boolean,
    errorMessage: String?,
    onPasteTextChange: (String) -> Unit,
    onParsePlainText: () -> Unit,
    onPickFile: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        when (source) {
            is ImportSource.NotionCsv -> {
                Text(
                    "Export your Notion database as CSV, then tap below to pick the file.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "In Notion: ··· menu → Export → CSV format",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
                if (errorMessage != null) {
                    Text(
                        errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Spacer(Modifier.height(8.dp))
                ActionButton(
                    label = "Pick CSV file",
                    onClick = onPickFile,
                    isLoading = isLoading,
                )
            }
            is ImportSource.PlainText -> {
                Text(
                    "Paste your list below — one task per line.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // Text area
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 180.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    tonalElevation = 1.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        if (pasteText.isEmpty()) {
                            Text(
                                "Buy groceries\nEmail Professor Kim\nFinish reading chapter 4…",
                                style = TextStyle(
                                    fontSize = 15.sp,
                                    lineHeight = 24.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                ),
                            )
                        }
                        BasicTextField(
                            value = pasteText,
                            onValueChange = onPasteTextChange,
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
                if (errorMessage != null) {
                    Text(
                        errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                ActionButton(
                    label = "Preview tasks",
                    onClick = onParsePlainText,
                    isLoading = isLoading,
                    enabled = pasteText.isNotBlank(),
                )
            }
        }
    }
}

// ── Step 3: Preview ───────────────────────────────────────────────────────────

@Composable
private fun PreviewStep(
    tasks: List<ParsedTask>,
    filename: String?,
    isLoading: Boolean,
    onConfirm: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "${tasks.size} task${if (tasks.size == 1) "" else "s"} ready to import",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (filename != null) {
                Text(
                    filename,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "They'll appear in your list as they become due.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(12.dp))

        // Task preview list (max 50 shown)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(tasks.take(50)) { task ->
                PreviewTaskRow(task = task)
            }
            if (tasks.size > 50) {
                item {
                    Text(
                        "…and ${tasks.size - 50} more",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    )
                }
            }
        }

        // Confirm button
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .navigationBarsPadding(),
        ) {
            ActionButton(
                label = "Import ${tasks.size} tasks",
                onClick = onConfirm,
                isLoading = isLoading,
            )
        }
    }
}

@Composable
private fun PreviewTaskRow(task: ParsedTask) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (task.dueDate != null) {
                Text(
                    "Due ${task.dueDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ── Shared components ─────────────────────────────────────────────────────────

@Composable
private fun ActionButton(
    label: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    enabled: Boolean = true,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = Motion.snappy(),
        label = "action_btn_scale",
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .pointerInput(enabled) {
                if (enabled) detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                )
            },
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(0.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}
