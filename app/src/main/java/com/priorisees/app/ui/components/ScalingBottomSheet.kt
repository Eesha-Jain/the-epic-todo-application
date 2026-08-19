package com.example.todoapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.example.todoapp.ui.theme.Motion

/**
 * Bottom sheet that scales and rounds the content behind it as it rises —
 * matching the iOS feel described in CDR-311-MOT.
 *
 * Progress 0f = sheet hidden. Progress 1f = sheet fully open.
 * The content behind scales from 100% → 96% and gains a 28dp corner radius.
 */
@Composable
fun ScalingBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    behindContent: @Composable () -> Unit
) {
    // Animate progress 0f ↔ 1f
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = Motion.smooth(),
        label = "sheet_progress"
    )

    Box(Modifier.fillMaxSize()) {
        // ── Content behind sheet (scales + gains corner radius) ──────────────
        val scale = 1f - (0.04f * progress)
        val cornerRadius = (28 * progress).dp

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    // Clip to rounded rect as sheet rises
                    shape = RoundedCornerShape(cornerRadius)
                    clip = true
                }
        ) {
            behindContent()
        }

        // ── Scrim ─────────────────────────────────────────────────────────────
        if (progress > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f * progress))
                    .pointerInput(visible) {
                        detectTapGestures { if (visible) onDismiss() }
                    }
            )
        }

        // ── Sheet surface ─────────────────────────────────────────────────────
        if (progress > 0f) {
            val density = LocalDensity.current
            var sheetHeightPx by remember { mutableIntStateOf(0) }

            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Translate the sheet in/out from the bottom
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            translationY = sheetHeightPx * (1f - progress)
                        }
                        .onSizeChanged { sheetHeightPx = it.height },
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    tonalElevation = 4.dp
                ) {
                    Column {
                        // Drag handle
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier
                                    .size(width = 36.dp, height = 4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                            )
                        }
                        content()
                        // IME inset padding
                        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.ime))
                    }
                }
            }
        }
    }
}
