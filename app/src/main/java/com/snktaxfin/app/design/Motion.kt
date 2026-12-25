package com.snktaxfin.app.design

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

/**
 * Sheets move like something with a little weight. These are springs, so an interrupted movement carries on
 * from where it is. Compose drops all of them to instant when the phone's "remove animations" setting is on.
 */
object Motion {
    fun <T> sheet() = spring<T>(dampingRatio = 0.72f, stiffness = 260f)
    fun <T> press() = spring<T>(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)
    fun <T> figure() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 320f)
}
