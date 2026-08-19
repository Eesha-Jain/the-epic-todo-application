package com.example.todoapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val FallbackLight = lightColorScheme(
    primary   = Color(0xFF26A69A),
    secondary = Color(0xFF5C6BC0),
)
private val FallbackDark = darkColorScheme(
    primary   = Color(0xFF26A69A),
    secondary = Color(0xFF5C6BC0),
)

@Composable
fun AppTheme(
    useDynamicColor: Boolean = true,
    primaryColorIndex: Int = -1,
    secondaryColorIndex: Int = -1,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val base = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> FallbackDark
        else      -> FallbackLight
    }

    val resolved = base.let { scheme ->
        val primary = ColorPalette.getOrNull(primaryColorIndex)
            ?.takeIf { it != Color.Unspecified } ?: scheme.primary
        val secondary = ColorPalette.getOrNull(secondaryColorIndex)
            ?.takeIf { it != Color.Unspecified } ?: scheme.secondary
        scheme.copy(primary = primary, secondary = secondary)
    }

    MaterialTheme(
        colorScheme = resolved,
        shapes      = AppShapes,
        content     = content
    )
}
