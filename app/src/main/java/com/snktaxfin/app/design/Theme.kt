package com.snktaxfin.app.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalSnkColors = staticCompositionLocalOf { LightColors }

object Snk {
    val colors: SnkColors
        @Composable @ReadOnlyComposable
        get() = LocalSnkColors.current
}

@Composable
fun SnkTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) DarkColors else LightColors
    // Material is only used underneath for behaviour (sliders, ripples), so it just needs matching colours.
    val base = if (dark) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = base.copy(
            primary = c.overlap, onPrimary = c.onOverlap, background = c.paper, onBackground = c.ink,
            surface = c.paper, onSurface = c.ink, onSurfaceVariant = c.inkSoft, outline = c.line,
        ),
    ) {
        CompositionLocalProvider(LocalSnkColors provides c, content = content)
    }
}
