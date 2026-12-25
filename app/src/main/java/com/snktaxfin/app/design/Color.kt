package com.snktaxfin.app.design

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Two clear sheets, coral and aqua, and the colour they make together.
 *
 * On white, overlapping sheets behave like ink and go dark. On the dark theme they behave like light
 * and go pale. [overlap] is therefore always the strongest colour on screen, and marks what matters most.
 */
@Immutable
data class SnkColors(
    val paper: Color,
    val ink: Color,
    val inkSoft: Color,
    val coral: Color,
    val aqua: Color,
    val coralWash: Color,
    val aquaWash: Color,
    val overlap: Color,
    val onOverlap: Color,
    val line: Color,
    val isDark: Boolean,
)

val LightColors = SnkColors(
    paper = Color(0xFFFFFFFF),
    ink = Color(0xFF35103D),
    inkSoft = Color(0xFF6E5575),
    coral = Color(0xFFFF6B5E),
    aqua = Color(0xFF43CAD2),
    coralWash = Color(0xFFFFE9E5),
    aquaWash = Color(0xFFDFF5F6),
    overlap = Color(0xFF35103D),
    onOverlap = Color(0xFFFFFFFF),
    line = Color(0xFFE9E1EB),
    isDark = false,
)

val DarkColors = SnkColors(
    paper = Color(0xFF1C0822),
    ink = Color(0xFFFFF3EE),
    inkSoft = Color(0xFFCBB6D0),
    coral = Color(0xFFFF7A6D),
    aqua = Color(0xFF4FD3DA),
    coralWash = Color(0xFF431A2F),
    aquaWash = Color(0xFF243140),
    overlap = Color(0xFFFFF3EE),
    onOverlap = Color(0xFF1C0822),
    line = Color(0xFF41264A),
    isDark = true,
)
