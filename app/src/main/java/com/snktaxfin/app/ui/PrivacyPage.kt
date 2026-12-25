package com.snktaxfin.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.snktaxfin.app.R
import com.snktaxfin.app.content.disclaimerText
import com.snktaxfin.app.content.privacyText
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space

@Composable
fun PrivacyPage(onBack: () -> Unit) {
    SubPage(stringResource(R.string.privacy), onBack) {
        Sections(privacyText)
        SectionTitle(stringResource(R.string.disclaimer))
        Sections(disclaimerText)
    }
}

@Composable
private fun Sections(sections: List<Pair<String, String>>) = sections.forEachIndexed { i, (title, body) ->
    Text(
        title,
        Modifier.padding(top = if (i == 0) Space.x1 else Space.x6).semantics { heading() },
        style = SnkType.heading,
        color = Snk.colors.ink,
    )
    Text(body, Modifier.padding(top = Space.x1), style = SnkType.body, color = Snk.colors.inkSoft)
}
