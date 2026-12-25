package com.snktaxfin.app.design

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.snktaxfin.app.R

/** Anek is a variable font: one file gives every weight and width used here. */
@OptIn(ExperimentalTextApi::class)
private fun anek(weight: Int, width: Float) = FontFamily(
    Font(
        resId = R.font.anek_latin,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight), FontVariation.width(width)),
    ),
)

private fun style(size: Int, line: Int, weight: Int, width: Float, tracking: Float = 0f, features: String? = null) =
    TextStyle(
        fontFamily = anek(weight, width),
        fontWeight = FontWeight(weight),
        fontSize = size.sp,
        lineHeight = line.sp,
        letterSpacing = tracking.em,
        fontFeatureSettings = features,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )

@Immutable
object SnkType {
    /** One per screen at most. */
    val display = style(size = 38, line = 42, weight = 700, width = 112f, tracking = -0.02f)
    val title = style(size = 25, line = 31, weight = 650, width = 108f, tracking = -0.012f)
    val heading = style(size = 19, line = 25, weight = 620, width = 104f)
    val body = style(size = 17, line = 26, weight = 420, width = 100f)
    val label = style(size = 16, line = 22, weight = 600, width = 102f)
    val small = style(size = 14, line = 20, weight = 450, width = 100f)

    val tab = style(size = 13, line = 17, weight = 600, width = 100f)

    /** Money. "tnum" keeps every digit the same width, so amounts line up and do not jitter as they roll. */
    val figureLarge = style(size = 46, line = 50, weight = 680, width = 108f, tracking = -0.02f, features = "tnum")
    val figure = style(size = 19, line = 25, weight = 600, width = 100f, features = "tnum")
}
