package com.example.todoapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todoapp.data.db.entities.CategoryEntity
import com.example.todoapp.data.db.entities.WorldEntity
import com.example.todoapp.ui.theme.ColorPalette
import com.example.todoapp.ui.theme.Motion
import com.example.todoapp.ui.viewmodel.OrganizeViewModel
import com.example.todoapp.ui.viewmodel.WorldWithCategories

// World accent colors derived at UI layer — no DB change needed.
// Stable mapping: keyed on world name (seed data always uses these names).
private fun worldAccentColor(world: WorldEntity): Color = when {
    world.name.contains("school", ignoreCase = true) -> Color(0xFF5C6BC0)  // Indigo
    world.name.contains("personal", ignoreCase = true) -> Color(0xFF26A69A) // Teal
    world.name.contains("work", ignoreCase = true) -> Color(0xFFFFA726)     // Amber
    else -> ColorPalette.getOrNull(world.sortOrder % 11 + 1) ?: Color(0xFF5C6BC0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizeScreen(
    onBack: () -> Unit,
    onOpenImport: () -> Unit,
    vm: OrganizeViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsState()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Organize",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Section header
            item {
                Text(
                    "Worlds",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }

            // World cards — staggered entry via index
            itemsIndexed(
                state.worldsWithCategories,
                key = { _, wc -> wc.world.id },
            ) { index, worldWithCats ->
                WorldCard(
                    worldWithCats = worldWithCats,
                    accentColor = worldAccentColor(worldWithCats.world),
                    isAddingCategory = state.addingCategoryForWorldId == worldWithCats.world.id,
                    newCategoryName = if (state.addingCategoryForWorldId == worldWithCats.world.id)
                        state.newCategoryName else "",
                    onStartAddCategory = { vm.startAddingCategory(worldWithCats.world.id) },
                    onNewCategoryNameChange = vm::updateNewCategoryName,
                    onConfirmAddCategory = { vm.confirmAddCategory(worldWithCats.world.id) },
                    onCancelAddCategory = vm::cancelAddCategory,
                    onDeleteCategory = { catId ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        vm.deleteCategory(catId)
                    },
                    onDeleteWorld = if (!worldWithCats.world.isDefault) {
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            vm.deleteWorld(worldWithCats.world.id)
                        }
                    } else null,
                    animationIndex = index,
                )
            }

            // Import banner
            item {
                Spacer(Modifier.height(8.dp))
                ImportBanner(onClick = onOpenImport)
            }
        }
    }
}

// ── World Card ────────────────────────────────────────────────────────────────

@Composable
private fun WorldCard(
    worldWithCats: WorldWithCategories,
    accentColor: Color,
    isAddingCategory: Boolean,
    newCategoryName: String,
    onStartAddCategory: () -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onConfirmAddCategory: () -> Unit,
    onCancelAddCategory: () -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDeleteWorld: (() -> Unit)?,
    animationIndex: Int,
) {
    // Subtle press lift
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = Motion.snappy(),
        label = "world_card_scale",
    )

    Box(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    }
                )
            },
    ) {
        // Gradient wash from world accent color
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.18f),
                            Color.Transparent,
                        )
                    )
                )
        )

        Column(modifier = Modifier.padding(20.dp)) {
            // World name row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Color dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentColor)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = worldWithCats.world.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                // Delete world (non-default only)
                if (onDeleteWorld != null) {
                    IconButton(
                        onClick = onDeleteWorld,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Delete world",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Category chips
            if (worldWithCats.categories.isNotEmpty() || isAddingCategory) {
                Spacer(Modifier.height(14.dp))
                CategoryChipsRow(
                    categories = worldWithCats.categories,
                    isAddingCategory = isAddingCategory,
                    newCategoryName = newCategoryName,
                    onNewCategoryNameChange = onNewCategoryNameChange,
                    onConfirmAddCategory = onConfirmAddCategory,
                    onCancelAddCategory = onCancelAddCategory,
                    onDeleteCategory = onDeleteCategory,
                    accentColor = accentColor,
                )
            }

            // + Add category button
            Spacer(Modifier.height(12.dp))
            AnimatedVisibility(
                visible = !isAddingCategory,
                enter = fadeIn(Motion.snappy()),
                exit = fadeOut(Motion.snappy()),
            ) {
                TextButton(
                    onClick = onStartAddCategory,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = accentColor,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Add category",
                        style = MaterialTheme.typography.bodySmall,
                        color = accentColor,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

// ── Category Chips Row ────────────────────────────────────────────────────────

@Composable
private fun CategoryChipsRow(
    categories: List<CategoryEntity>,
    isAddingCategory: Boolean,
    newCategoryName: String,
    onNewCategoryNameChange: (String) -> Unit,
    onConfirmAddCategory: () -> Unit,
    onCancelAddCategory: () -> Unit,
    onDeleteCategory: (String) -> Unit,
    accentColor: Color,
) {
    // Wrapping chip layout using FlowRow-like approach with lazy row
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Existing chips in a wrapped row
        if (categories.isNotEmpty()) {
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { cat ->
                    CategoryChip(
                        name = cat.name,
                        accentColor = accentColor,
                        onDelete = { onDeleteCategory(cat.id) },
                    )
                }
            }
        }

        // Inline add field
        AnimatedVisibility(
            visible = isAddingCategory,
            enter = expandVertically(Motion.snappy()) + fadeIn(Motion.snappy()),
            exit = shrinkVertically(Motion.snappy()) + fadeOut(Motion.snappy()),
        ) {
            InlineCategoryField(
                value = newCategoryName,
                onValueChange = onNewCategoryNameChange,
                onConfirm = onConfirmAddCategory,
                onCancel = onCancelAddCategory,
                accentColor = accentColor,
            )
        }
    }
}

@Composable
private fun CategoryChip(
    name: String,
    accentColor: Color,
    onDelete: () -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = Motion.snappy(),
        label = "chip_scale",
    )

    Row(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(MaterialTheme.shapes.small)
            .background(accentColor.copy(alpha = 0.12f))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onLongPress = { onDelete() },
                )
            }
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            color = accentColor,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(50))
                .pointerInput(Unit) { detectTapGestures(onTap = { onDelete() }) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Delete category",
                tint = accentColor.copy(alpha = 0.6f),
                modifier = Modifier.size(10.dp),
            )
        }
    }
}

@Composable
private fun InlineCategoryField(
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    accentColor: Color,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(accentColor.copy(alpha = 0.10f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            textStyle = TextStyle(
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = SolidColor(accentColor),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onConfirm() }),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        "Category name…",
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        ),
                    )
                }
                inner()
            },
        )
        IconButton(onClick = onConfirm, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Confirm",
                tint = accentColor,
                modifier = Modifier.size(16.dp),
            )
        }
        IconButton(onClick = onCancel, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Cancel",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

// ── Import Banner ─────────────────────────────────────────────────────────────

@Composable
private fun ImportBanner(onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = Motion.snappy(),
        label = "import_banner_scale",
    )
    val elevation by animateFloatAsState(
        targetValue = if (pressed) 0f else 2f,
        animationSpec = Motion.snappy(),
        label = "import_banner_elevation",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() },
                )
            },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = elevation.dp,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Import tasks",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Canvas, Notion, or plain text",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
