package com.snktaxfin.app.ui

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
import com.snktaxfin.app.content.Calculator
import com.snktaxfin.app.content.serviceFor
import com.snktaxfin.app.content.services
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.TabBar
import com.snktaxfin.app.sheets.TabItem
import java.time.ZonedDateTime

/** A place in the app, written as text so it survives the phone closing the app in the background. */
@JvmInline
value class Route(val key: String) {
    val service: Mark? get() = key.removePrefix(SERVICE).takeIf { key.startsWith(SERVICE) }?.let(Mark::valueOf)
    val calculator: Calculator? get() = key.removePrefix(TOOL).takeIf { key.startsWith(TOOL) }?.let(Calculator::valueOf)

    /** The service the papers are for, if the client came from a service page. */
    val papersFor: Mark? get() = key.removePrefix(DOCUMENTS).takeIf { key.startsWith(DOCUMENTS) && it.isNotEmpty() }?.let(Mark::valueOf)

    companion object {
        private const val SERVICE = "service/"
        private const val TOOL = "tool/"
        private const val DOCUMENTS = "documents/"
        val Home = Route("home")
        val Services = Route("services")
        val Tools = Route("tools")
        val Contact = Route("contact")
        val Certificates = Route("certificates")
        val Privacy = Route("privacy")
        val tabs = listOf(Home, Services, Tools, Contact)
        fun service(mark: Mark) = Route(SERVICE + mark.name)
        fun calculator(calculator: Calculator) = Route(TOOL + calculator.name)
        fun documents(about: Mark? = null) = Route(DOCUMENTS + about?.name.orEmpty())
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun App(start: Route = Route.Home, clock: () -> ZonedDateTime = ZonedDateTime::now) {
    val context = LocalContext.current
    val contact = remember(context) { Contact(context) }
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
                        Box(Modifier.fillMaxSize()) { Page(route, contact, clock, go, back) }
                    }
                }
            }
        }
        if (here in Route.tabs) {
            TabBar(
                tabs = listOf(
                    TabItem(Mark.HomeTab, stringResource(R.string.tab_home)),
                    TabItem(Mark.ServicesTab, stringResource(R.string.tab_services)),
                    TabItem(Mark.ToolsTab, stringResource(R.string.tab_tools)),
                    TabItem(Mark.ContactTab, stringResource(R.string.tab_contact)),
                ),
                selected = Route.tabs.indexOf(here),
                onSelect = { if (Route.tabs[it] != here) go(Route.tabs[it]) },
            )
        }
    }
}

@Composable
private fun Page(route: Route, contact: Contact, clock: () -> ZonedDateTime, go: (Route) -> Unit, back: () -> Unit) {
    val service = route.service
    val calculator = route.calculator
    when {
        service != null -> ServicePage(serviceFor(service), contact, back, go)
        calculator != null -> CalculatorPage(calculator, back)
        route.key.startsWith(Route.documents().key) -> DocumentsPage(route.papersFor, contact, back)
        route == Route.Certificates -> CertificatesPage(back)
        route == Route.Privacy -> PrivacyPage(back)
        route == Route.Services -> ServicesPage(go)
        route == Route.Tools -> ToolsPage(go)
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

@Composable
private fun ToolsPage(go: (Route) -> Unit) = TabPage(stringResource(R.string.home_calculators), stringResource(R.string.tools_note)) {
    Column(Modifier.padding(top = Space.x4)) {
        Calculator.entries.forEach {
            MarkRow(it.mark, stringResource(it.title), stringResource(it.summary), last = it == Calculator.entries.last()) {
                go(Route.calculator(it))
            }
        }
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
