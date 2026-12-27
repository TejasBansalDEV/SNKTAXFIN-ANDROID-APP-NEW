package com.snktaxfin.app.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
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
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.actions.fileSize
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Pair
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.published.PublishedDocuments
import com.snktaxfin.app.published.PublishedFile
import com.snktaxfin.app.published.drawPage
import com.snktaxfin.app.published.pagesIn
import com.snktaxfin.app.sheets.Cross
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.MarkArt
import com.snktaxfin.app.sheets.SheetButton
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Larger files are not downloaded until the client opens them, to save mobile data. */
private const val PREVIEW_LIMIT = 5_000_000

/** The certificates and other documents that the owner has published. */
@Composable
fun PublishedPage(folder: PublishedDocuments, contact: Contact, onBack: () -> Unit, onOwner: () -> Unit) =
    FolderPage(stringResource(R.string.published), folder, contact, onBack) {
        Column(Modifier.padding(top = Space.x12)) {
            LinkRow(stringResource(R.string.published_owner, Business.OWNER), stringResource(R.string.published_change), last = true, onClick = onOwner)
        }
    }

/**
 * Documents to read. [gone] is what to say when the whole folder has been taken away; its copies are then deleted from
 * this phone. If the client may [keep] a document, it can always be opened in another app and saved from there.
 */
@Composable
fun FolderPage(
    title: String,
    folder: PublishedDocuments,
    contact: Contact,
    onBack: () -> Unit,
    @StringRes gone: Int? = null,
    keep: Boolean = false,
    below: @Composable () -> Unit,
) {
    val colors = Snk.colors
    var files by remember { mutableStateOf<List<PublishedFile>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var missing by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var fetching by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val elsewhere = { file: PublishedFile ->
        if (fetching == null) {
            fetching = file.file
            scope.launch {
                val copy = load { folder.forOtherApp(file) }
                fetching = null
                if (copy != null) contact.view(copy) else Toast.makeText(context, R.string.published_failed, Toast.LENGTH_LONG).show()
            }
        }
    }
    LaunchedEffect(attempt) {
        failed = false
        if (files == null) files = withContext(Dispatchers.IO) { folder.saved() }
        try {
            files = withContext(Dispatchers.IO) { folder.refresh() }
        } catch (e: IOException) {
            if (gone != null && e is FileNotFoundException) {
                withContext(Dispatchers.IO) { folder.forget() }
                files = emptyList()
                missing = true
            } else {
                failed = true
            }
        }
    }
    val shown = files
    SubPage(title, onBack) {
        val message = when {
            missing -> gone
            failed && shown == null -> R.string.published_failed
            failed -> R.string.published_offline
            shown == null -> R.string.published_loading
            shown.isEmpty() -> R.string.published_none
            else -> null
        }
        if (message != null) Text(stringResource(message), style = SnkType.body, color = colors.inkSoft)
        if (failed) {
            SheetButton(stringResource(R.string.published_again), { attempt++ }, Modifier.padding(top = Space.x4).fillMaxWidth())
        }
        shown.orEmpty().forEachIndexed { i, file ->
            key(file.file) {
                val gap = Modifier.padding(top = if (i == 0 && message == null) Space.x2 else Space.x8)
                if (file.opensHere) {
                    DocumentCard(folder, file, gap) { opened = file.file }
                } else {
                    val note = if (fetching == file.file) stringResource(R.string.published_loading) else details(file)
                    Box(gap) { MarkRow(Mark.Documents, file.title, note, last = true) { elsewhere(file) } }
                }
            }
        }
        below()
    }
    shown?.find { it.file == opened }?.let { file ->
        Viewer(folder, file, keep, { elsewhere(file) }) { opened = null }
    }
}

@Composable
fun details(file: PublishedFile): String =
    if (file.size > 0) stringResource(R.string.published_details, file.kind, fileSize(file.size)) else file.kind

/** The top of the first page, with its name below. */
@Composable
private fun DocumentCard(folder: PublishedDocuments, file: PublishedFile, modifier: Modifier, onOpen: () -> Unit) {
    val colors = Snk.colors
    var seen by remember { mutableStateOf(false) }
    val preview by produceState<Bitmap?>(null, file, seen) {
        if (seen && file.size <= PREVIEW_LIMIT) value = load { drawPage(file, folder.download(file), 0, 900) }
    }
    val shape = RoundedCornerShape(Space.corner)
    Column(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { if (!it.boundsInWindow().isEmpty) seen = true }
            .clip(shape)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.published_open), onClick = onOpen)
            .semantics(mergeDescendants = true) {},
    ) {
        val frame = Modifier.fillMaxWidth().height(240.dp).clip(shape)
        val picture = preview
        if (picture == null) {
            Box(frame.background(colors.aquaWash), Alignment.Center) { MarkArt(Mark.Documents, Modifier.size(72.dp)) }
        } else {
            Image(
                picture.asImageBitmap(), null,
                frame.border(1.dp, colors.line, shape),
                alignment = Alignment.TopCenter,
                contentScale = ContentScale.Crop,
            )
        }
        Text(file.title, Modifier.padding(top = Space.x3), style = SnkType.heading, color = colors.ink)
        Text(details(file), Modifier.padding(bottom = Space.x2), style = SnkType.small, color = colors.inkSoft)
    }
}

/** Runs [work] in the background. Null when the file cannot be fetched or drawn, whatever is wrong with it. */
private suspend fun <T> load(work: () -> T): T? = withContext(Dispatchers.IO) { runCatching(work).getOrNull() }

/** One document on the whole screen, a page at a time. Pinch or double-tap to look closer. */
@Composable
private fun Viewer(folder: PublishedDocuments, file: PublishedFile, keep: Boolean, onOpenElsewhere: () -> Unit, onClose: () -> Unit) {
    val colors = Snk.colors
    val close = stringResource(R.string.close)
    var page by rememberSaveable(file.file) { mutableIntStateOf(0) }
    var pages by remember(file) { mutableIntStateOf(0) }
    var failed by remember(file) { mutableStateOf(false) }
    val copy by produceState<File?>(null, file) {
        value = load { folder.download(file).also { pages = pagesIn(file, it) } }
        failed = value == null
    }
    Dialog(onClose, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(colors.paper).safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(start = Space.margin, end = Space.x2, top = Space.x2), verticalAlignment = Alignment.CenterVertically) {
                Text(file.title, Modifier.weight(1f).padding(end = Space.x2), style = SnkType.title, color = colors.ink, maxLines = 2)
                Box(
                    Modifier
                        .size(Space.touch)
                        .clip(RoundedCornerShape(Space.corner))
                        .clickable(role = Role.Button, onClick = onClose)
                        .semantics { contentDescription = close },
                    contentAlignment = Alignment.Center,
                ) { Cross() }
            }
            key(page) {
                val picture by produceState<Bitmap?>(null, copy) {
                    val source = copy ?: return@produceState
                    value = load { drawPage(file, source, page, 2000) }
                    if (value == null) failed = true
                }
                Zoomable(Modifier.weight(1f).fillMaxWidth()) {
                    val drawn = picture
                    when {
                        drawn != null -> Image(
                            drawn.asImageBitmap(), file.title,
                            Modifier.fillMaxSize().padding(horizontal = Space.margin, vertical = Space.x4),
                            contentScale = ContentScale.Fit,
                        )
                        failed -> Text(
                            stringResource(R.string.published_cannot_show), Modifier.padding(Space.margin),
                            style = SnkType.body, color = colors.ink, textAlign = TextAlign.Center,
                        )
                        else -> MarkArt(Mark.Documents, Modifier.size(96.dp))
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = Space.margin, vertical = Space.x4), horizontalAlignment = Alignment.CenterHorizontally) {
                if (failed || keep) {
                    SheetButton(stringResource(R.string.published_elsewhere), onOpenElsewhere, Modifier.padding(bottom = Space.x3).fillMaxWidth())
                }
                if (!failed) {
                    if (pages > 1) {
                        Text(stringResource(R.string.published_page, page + 1, pages), style = SnkType.label, color = colors.ink)
                        Pair(
                            Space.x3,
                            Modifier.padding(vertical = Space.x3),
                            first = { SheetButton(stringResource(R.string.published_before), { if (page > 0) page-- }, it) },
                            second = { SheetButton(stringResource(R.string.published_after), { if (page < pages - 1) page++ }, it) },
                        )
                    }
                    Text(stringResource(R.string.published_zoom), style = SnkType.small, color = colors.inkSoft, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun Zoomable(modifier: Modifier, content: @Composable () -> Unit) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var shift by remember { mutableStateOf(Offset.Zero) }
    val glide = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val zoomLabel = stringResource(R.string.published_zoom_action)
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
