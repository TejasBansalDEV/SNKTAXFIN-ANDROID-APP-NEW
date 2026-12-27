package com.snktaxfin.app.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.snktaxfin.app.R
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.content.serviceFor
import com.snktaxfin.app.content.services
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.published.Documents
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.TabBar
import com.snktaxfin.app.sheets.TabItem
import java.time.ZonedDateTime

/** A place in the app, written as text so it survives the phone closing the app in the background. */
@JvmInline
value class Route(val key: String) {
    val service: Mark? get() = key.removePrefix(SERVICE).takeIf { key.startsWith(SERVICE) }?.let(Mark::valueOf)

    /** The service the papers are for, if the client came from a service page. */
    val papersFor: Mark? get() = key.removePrefix(DOCUMENTS).takeIf { key.startsWith(DOCUMENTS) && it.isNotEmpty() }?.let(Mark::valueOf)

    companion object {
        private const val SERVICE = "service/"
        private const val DOCUMENTS = "documents/"
        val Home = Route("home")
        val Services = Route("services")
        val Gst = Route("gst")
        val Contact = Route("contact")

        /** The GST calculator again, but opened from the GST service, so Back returns there. */
        val GstFromService = Route("gst-from-service")
        val Published = Route("published")
        val Owner = Route("owner")
        val Clients = Route("clients")
        val PractiseClients = Route("clients-practice")

        /** One client's own documents, opened with a code. */
        val Yours = Route("yours")
        val Privacy = Route("privacy")
        val tabs = listOf(Home, Services, Gst, Contact)
        fun service(mark: Mark) = Route(SERVICE + mark.name)
        fun documents(about: Mark? = null) = Route(DOCUMENTS + about?.name.orEmpty())
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun App(
    start: Route = Route.Home,
    published: (Context) -> Documents = Documents::of,
    clock: () -> ZonedDateTime = ZonedDateTime::now,
) {
    val context = LocalContext.current
    val contact = remember(context) { Contact(context) }
    val documents = remember(context) { published(context) }
    var stack by rememberSaveable(stateSaver = listSaver({ it.map(Route::key) }, { it.map(::Route) })) {
        mutableStateOf(if (start == Route.Home) listOf(Route.Home) else listOf(Route.Home, start))
    }
    val here = stack.last()
    val go = { to: Route -> stack = if (to in Route.tabs) listOf(Route.Home, to).distinct() else stack + to }
    val pages = rememberSaveableStateHolder()
    // A page starts fresh next time, so files chosen for one visit are not still waiting on the next.
    val back = {
        pages.removeState(here.key)
        stack = stack.dropLast(1)
    }
    BackHandler(enabled = stack.size > 1, onBack = back)

    Column(Modifier.fillMaxSize().background(Snk.colors.paper)) {
        SharedTransitionLayout(Modifier.weight(1f)) {
            AnimatedContent(
                targetState = here,
                transitionSpec = {
                    (fadeIn(tween(220, delayMillis = 60)) + slideInVertically(Motion.sheet()) { it / 24 })
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "page",
            ) { route ->
                CompositionLocalProvider(LocalSharing provides this@SharedTransitionLayout, LocalPage provides this) {
                    pages.SaveableStateProvider(route.key) {
                        Box(Modifier.fillMaxSize()) { Page(route, contact, documents, clock, go, back) }
                    }
                }
            }
        }
        if (here in Route.tabs) {
            TabBar(
                tabs = listOf(
                    TabItem(Mark.HomeTab, stringResource(R.string.tab_home)),
                    TabItem(Mark.ServicesTab, stringResource(R.string.tab_services)),
                    TabItem(Mark.GstTab, stringResource(R.string.tab_gst)),
                    TabItem(Mark.ContactTab, stringResource(R.string.tab_contact)),
                ),
                selected = Route.tabs.indexOf(here),
                onSelect = { if (Route.tabs[it] != here) go(Route.tabs[it]) },
            )
        }
    }
}

@Composable
private fun Page(
    route: Route,
    contact: Contact,
    documents: Documents,
    clock: () -> ZonedDateTime,
    go: (Route) -> Unit,
    back: () -> Unit,
) {
    val service = route.service
    when {
        service != null -> ServicePage(serviceFor(service), contact, back, go)
        route.key.startsWith(Route.documents().key) -> DocumentsPage(route.papersFor, contact, back)
        route == Route.Published -> PublishedPage(documents.published, contact, back) { go(Route.Owner) }
        route == Route.Owner -> OwnerPage(documents, back) { practice -> go(if (practice) Route.PractiseClients else Route.Clients) }
        route == Route.Clients -> ClientsPage(documents, contact, practice = false, back)
        route == Route.PractiseClients -> ClientsPage(documents, contact, practice = true, back)
        route == Route.Yours -> YoursPage(documents, contact, back)
        route == Route.Privacy -> PrivacyPage(contact, back)
        route == Route.Services -> ServicesPage(go)
        route == Route.Gst -> TabPage(stringResource(R.string.gst_title), stringResource(R.string.gst_summary)) {
            Column(Modifier.padding(top = Space.x6)) { GstCalculator() }
        }
        route == Route.GstFromService -> SubPage(stringResource(R.string.gst_title), back) { GstCalculator() }
        route == Route.Contact -> ContactPage(contact, clock)
        else -> HomePage(contact, go, clock)
    }
}

@Composable
private fun ServicesPage(go: (Route) -> Unit) = TabPage(stringResource(R.string.tab_services), stringResource(R.string.services_note)) {
    Column(Modifier.padding(top = Space.x4)) {
        services.forEach { MarkRow(it.mark, it.name, it.summary, last = it == services.last()) { go(Route.service(it.mark)) } }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
private val LocalSharing = compositionLocalOf<SharedTransitionScope?> { null }
private val LocalPage = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Lets a mark travel from the place it was tapped to its place on the next page. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.travels(mark: Mark): Modifier {
    val sharing = LocalSharing.current ?: return this
    val page = LocalPage.current ?: return this
    return with(sharing) { this@travels.sharedElement(rememberSharedContentState(mark), page) }
}
