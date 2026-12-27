package com.snktaxfin.app.sheets

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space

/** A labelled line of text. A [secret] is shown as dots and is not learnt by the keyboard. A [code] is in capitals and is never corrected. */
@Composable
fun TextEntry(state: TextFieldState, label: String, modifier: Modifier = Modifier, secret: Boolean = false, code: Boolean = false) {
    val colors = Snk.colors
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val style = (if (code) SnkType.figure else SnkType.body).copy(color = colors.ink)
    val field = Modifier.fillMaxWidth().semantics { contentDescription = label }
    val frame = TextFieldDecorator { inner ->
        Box(
            Modifier
                .fillMaxWidth()
                .border(if (focused) 2.dp else 1.dp, if (focused) colors.ink else colors.fieldLine, RoundedCornerShape(Space.corner))
                .heightIn(min = Space.touch)
                .padding(horizontal = Space.x3, vertical = Space.x3),
            contentAlignment = Alignment.CenterStart,
        ) { inner() }
    }
    Column(modifier.fillMaxWidth()) {
        Text(label, Modifier.padding(bottom = Space.x2), style = SnkType.label, color = colors.ink)
        if (secret) {
            BasicSecureTextField(state, field, textStyle = style, interactionSource = source, cursorBrush = SolidColor(colors.ink), decorator = frame)
        } else {
            BasicTextField(
                state, field, textStyle = style, interactionSource = source, cursorBrush = SolidColor(colors.ink),
                lineLimits = TextFieldLineLimits.SingleLine, decorator = frame,
                keyboardOptions = if (code) CODE_KEYBOARD else KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        }
    }
}

private val CODE_KEYBOARD = KeyboardOptions(KeyboardCapitalization.Characters, autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii)
