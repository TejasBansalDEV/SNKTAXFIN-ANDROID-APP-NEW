package com.snktaxfin.app.sheets

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.insert
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.calculators.indianCommaPositions
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.design.isTight

/** What a [FigureField] holds, which decides its keyboard, symbols and allowed characters. */
enum class FigureKind { Rupees, Percent, Months }

/** A labelled figure that can be typed exactly. [problem] replaces nothing silently: it says what to enter. */
@Composable
fun FigureField(
    state: TextFieldState,
    kind: FigureKind,
    label: String,
    problem: String?,
    modifier: Modifier = Modifier,
    unit: String? = null,
) {
    val colors = Snk.colors
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val tight = isTight()
    Column(modifier.fillMaxWidth()) {
        if (tight) Text(label, Modifier.padding(bottom = Space.x2), style = SnkType.body, color = colors.ink)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!tight) Text(label, Modifier.weight(1f).padding(end = Space.x3), style = SnkType.body, color = colors.ink)
            BasicTextField(
                state = state,
                // Wide enough for the largest amount the calculator takes.
                modifier = (if (tight) Modifier.fillMaxWidth() else Modifier.width(176.dp * LocalDensity.current.fontScale)).semantics {
                    contentDescription = label
                    if (problem != null) error(problem)
                },
                inputTransformation = remember(kind) { onlyFigures(kind) },
                outputTransformation = remember(kind) { shownAs(kind) },
                textStyle = SnkType.figure.copy(color = colors.ink, textAlign = TextAlign.End),
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (kind == FigureKind.Percent) KeyboardType.Decimal else KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                interactionSource = source,
                cursorBrush = SolidColor(colors.ink),
                decorator = { field ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (focused || problem != null) 2.dp else 1.dp,
                                color = if (problem != null) colors.coral else if (focused) colors.ink else colors.fieldLine,
                                shape = RoundedCornerShape(Space.corner),
                            )
                            .heightIn(min = Space.touch)
                            .padding(horizontal = Space.x3, vertical = Space.x2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.weight(1f), propagateMinConstraints = true) { field() }
                        if (unit != null) {
                            Text(unit, Modifier.padding(start = Space.x1), style = SnkType.body, color = colors.inkSoft)
                        }
                    }
                },
            )
        }
        if (problem != null) {
            Text(problem, Modifier.padding(top = Space.x1), style = SnkType.small, color = colors.ink)
        }
    }
}

private fun onlyFigures(kind: FigureKind) = InputTransformation {
    val typed = asCharSequence().toString()
    val ok = when (kind) {
        FigureKind.Rupees -> typed.length <= 10 && typed.all(Char::isAsciiDigit)
        FigureKind.Months -> typed.length <= 3 && typed.all(Char::isAsciiDigit)
        FigureKind.Percent -> typed.length <= 5 && typed.count { it == '.' } <= 1 && typed.all { it.isAsciiDigit() || it == '.' }
    }
    if (!ok) revertAllChanges()
}

private fun Char.isAsciiDigit() = this in '0'..'9'

private fun shownAs(kind: FigureKind) = OutputTransformation {
    when (kind) {
        FigureKind.Rupees -> {
            indianCommaPositions(length).forEach { insert(it, ",") }
            insert(0, "₹")
        }
        FigureKind.Percent -> insert(length, "%")
        FigureKind.Months -> Unit
    }
}
