package com.snktaxfin.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.snktaxfin.app.R
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.content.Certificate
import com.snktaxfin.app.content.certificates
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.design.isTight
import com.snktaxfin.app.sheets.Cross
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.MarkArt
import kotlinx.coroutines.launch

@Composable
fun CertificatesPage(onBack: () -> Unit) {
    var opened by rememberSaveable { mutableStateOf<Int?>(null) }
    SubPage(Business.OWNER, onBack) {
        Text("${Business.OWNER_ROLE}. ${Business.EXPERIENCE}.", style = SnkType.body, color = Snk.colors.inkSoft)
        Text(stringResource(R.string.certificates_note), Modifier.padding(top = Space.x2), style = SnkType.body, color = Snk.colors.inkSoft)
        Column(Modifier.padding(top = Space.x8), Arrangement.spacedBy(Space.x8)) {
            certificates.forEachIndexed { index, certificate ->
                val open = stringResource(R.string.certificates_open, certificate.name)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Space.corner))
                        .clickable(role = Role.Button, onClickLabel = open) { opened = index }
                        .semantics(mergeDescendants = true) {},
                ) {
                    Paper(certificate, Modifier.fillMaxWidth())
                    Text(certificate.name, Modifier.padding(vertical = Space.x3), style = SnkType.heading, color = Snk.colors.ink)
                }
            }
        }
    }
    opened?.let { Viewer(certificates[it]) { opened = null } }
}

/** The scan, lying flat and undecorated. Until there is one, an obvious sample. */
@Composable
private fun Paper(certificate: Certificate, modifier: Modifier) {
    val colors = Snk.colors
    if (certificate.scan != null) {
        Image(
            painterResource(certificate.scan), certificate.name,
            modifier.border(1.dp, colors.line, RoundedCornerShape(Space.corner)).clip(RoundedCornerShape(Space.corner)),
            contentScale = ContentScale.FillWidth,
        )
        return
    }
    Column(
        modifier
            .then(if (isTight()) Modifier else Modifier.aspectRatio(1.414f))
            .background(colors.aquaWash, RoundedCornerShape(Space.corner))
            .padding(Space.x6),
        Arrangement.spacedBy(Space.x3, Alignment.CenterVertically),
        Alignment.CenterHorizontally,
    ) {
        MarkArt(Mark.Documents, Modifier.size(64.dp))
        Text(stringResource(R.string.certificates_sample), style = SnkType.heading, color = colors.ink, textAlign = TextAlign.Center)
        Text(stringResource(R.string.certificates_sample_note), style = SnkType.small, color = colors.ink, textAlign = TextAlign.Center)
    }
}

/** One certificate on the whole screen. Pinch or double-tap to look closer. */
@Composable
private fun Viewer(certificate: Certificate, onClose: () -> Unit) {
    val colors = Snk.colors
    val close = stringResource(R.string.close)
    Dialog(onClose, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(colors.paper).safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(start = Space.margin, end = Space.x2, top = Space.x2), verticalAlignment = Alignment.CenterVertically) {
                Text(certificate.name, Modifier.weight(1f).padding(end = Space.x2), style = SnkType.title, color = colors.ink)
                Box(
                    Modifier
                        .size(Space.touch)
                        .clip(RoundedCornerShape(Space.corner))
                        .clickable(role = Role.Button, onClick = onClose)
                        .semantics { contentDescription = close },
                    contentAlignment = Alignment.Center,
                ) { Cross() }
            }
            Zoomable(Modifier.weight(1f).fillMaxWidth()) { Paper(certificate, Modifier.fillMaxWidth().padding(Space.margin)) }
            Text(
                stringResource(R.string.certificates_zoom),
                Modifier.fillMaxWidth().padding(Space.x4),
                style = SnkType.small,
                color = colors.inkSoft,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Zoomable(modifier: Modifier, content: @Composable () -> Unit) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var shift by remember { mutableStateOf(Offset.Zero) }
    val glide = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val zoomLabel = stringResource(R.string.certificates_zoom_action)
    fun toggle() {
        scope.launch {
            glide.snapTo(zoom)
            val to = if (zoom > 1.01f) 1f else 2.5f
            val from = shift
            glide.animateTo(to, Motion.sheet()) {
                zoom = value.coerceAtLeast(1f)
                if (to == 1f) shift = from * ((zoom - 1f).coerceIn(0f, 1f))
            }
            if (to == 1f) shift = Offset.Zero
        }
    }
    Box(
        modifier
            .clipToBounds()
            .pointerInput(Unit) { detectTapGestures(onDoubleTap = { toggle() }) }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, change, _ ->
                    zoom = (zoom * change).coerceIn(1f, 5f)
                    // The page can be moved only as far as its own edges.
                    val reach = Offset(size.width * (zoom - 1f) / 2, size.height * (zoom - 1f) / 2)
                    val next = shift + pan
                    shift = Offset(next.x.coerceIn(-reach.x, reach.x), next.y.coerceIn(-reach.y, reach.y))
                }
            }
            .semantics { onClick(zoomLabel) { toggle(); true } },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.graphicsLayer {
                scaleX = zoom
                scaleY = zoom
                translationX = shift.x
                translationY = shift.y
            },
        ) { content() }
    }
}
