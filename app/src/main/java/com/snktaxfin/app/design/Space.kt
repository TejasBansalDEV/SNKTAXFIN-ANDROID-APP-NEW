package com.snktaxfin.app.design

import androidx.compose.ui.unit.dp

/** The only spacing values screens may use. Nothing else in the app picks its own numbers. */
object Space {
    val x1 = 4.dp
    val x2 = 8.dp
    val x3 = 12.dp
    val x4 = 16.dp
    val x6 = 24.dp
    val x8 = 32.dp
    val x12 = 48.dp

    /** Left and right margin of every screen. */
    val margin = 20.dp

    /** Smallest allowed touch target. */
    val touch = 48.dp

    /** Corner of every sheet. */
    val corner = 14.dp
}
