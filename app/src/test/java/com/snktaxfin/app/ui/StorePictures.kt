package com.snktaxfin.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.R
import com.snktaxfin.app.content.INDIA
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkTheme
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.MarkArt
import com.snktaxfin.app.sheets.SnkMark
import java.time.ZonedDateTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

const val STORE = "store"
const val STORE_PHONE = "w432dp-h768dp-400dpi" // 1080 x 1920
private const val STORE_TABLET = "w810dp-h1440dp-320dpi" // 1620 x 2880

/** The three screens of folding phones, in the shapes that Google asks for. */
private const val FOLD_SQUARE = "w760dp-h760dp-320dpi" // 1520 x 1520, unfolded
private const val FOLD_WIDE = "w960dp-h720dp-320dpi" // 1920 x 1440, unfolded and wide
private const val FOLD_OUTER = "w400dp-h640dp-480dpi" // 1200 x 1920, folded

/** Saves the icon, banner and screenshots for Google Play to app/build/store. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = STORE_PHONE)
class StorePictures {
    @get:Rule val compose = createComposeRule()

    private fun shoot(name: String, route: Route, dark: Boolean = false, first: () -> Unit = {}) {
        val monday = ZonedDateTime.of(2026, 12, 21, 11, 0, 0, 0, INDIA)
        compose.setContent { SnkTheme(dark) { App(route) { monday } } }
        first()
        compose.savePicture(name, STORE)
    }

    private val itr = Route.service(Mark.IncomeTax)

    @Test fun home() = shoot("phone-1-home", Route.Home)
    @Test fun papers() = shoot("phone-2-papers-to-bring", itr) {
        compose.onNodeWithText("Proof of the deductions you claim").performScrollTo()
        listOf("PAN card", "Aadhaar card", "Form 16 from your employer").forEach { compose.onNodeWithText(it).performClick() }
    }
    @Test fun gst() = shoot("phone-4-gst", Route.Gst)
    @Test fun working() = shoot("phone-5-gst-working", Route.Gst) { compose.onNodeWithText("See the working").performClick() }
    @Test fun services() = shoot("phone-6-services", Route.Services)
    @Test fun contact() = shoot("phone-7-contact", Route.Contact)
    @Test fun dark() = shoot("phone-8-dark", Route.Home, dark = true)

    @Config(qualifiers = STORE_TABLET) @Test fun homeTablet() = shoot("tablet-1-home", Route.Home)
    @Config(qualifiers = STORE_TABLET) @Test fun serviceTablet() = shoot("tablet-2-service", itr)
    @Config(qualifiers = STORE_TABLET) @Test fun gstTablet() = shoot("tablet-3-gst", Route.Gst)
    @Config(qualifiers = STORE_TABLET) @Test fun contactTablet() = shoot("tablet-4-contact", Route.Contact)

    @Config(qualifiers = FOLD_SQUARE) @Test fun homeSquare() = shoot("fold-1-square-home", Route.Home)
    @Config(qualifiers = FOLD_SQUARE) @Test fun gstSquare() = shoot("fold-2-square-gst", Route.Gst)
    @Config(qualifiers = FOLD_WIDE) @Test fun homeWide() = shoot("fold-3-wide-home", Route.Home)
    @Config(qualifiers = FOLD_WIDE) @Test fun servicesWide() = shoot("fold-4-wide-services", Route.Services)
    @Config(qualifiers = FOLD_OUTER) @Test fun homeOuter() = shoot("fold-5-tall-home", Route.Home)
    @Config(qualifiers = FOLD_OUTER) @Test fun contactOuter() = shoot("fold-6-tall-contact", Route.Contact)

    /** The middle 72 of the launcher icon's 108 units, which is the part a phone shows. */
    @Config(qualifiers = "w256dp-h256dp-xhdpi") @Test fun icon() {
        compose.setContent {
            Box(Modifier.fillMaxSize().background(Color.White), Alignment.Center) {
                Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.requiredSize(384.dp))
            }
        }
        compose.savePicture("icon-512", STORE)
    }

    @Config(qualifiers = "w512dp-h250dp-xhdpi") @Test fun banner() {
        val marks = listOf(
            listOf(Mark.IncomeTax, Mark.Gst, Mark.Company),
            listOf(Mark.Legal, Mark.Documents, Mark.GstTab),
        )
        compose.setContent {
            SnkTheme(dark = false) {
                Row(Modifier.fillMaxSize().background(Snk.colors.paper).padding(horizontal = 32.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column {
                        SnkMark(Modifier.width(176.dp))
                        Text("Tax and\nlegal help", Modifier.padding(top = 20.dp), style = SnkType.title, color = Snk.colors.ink)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        marks.forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { row.forEach { MarkArt(it, Modifier.size(72.dp)) } } }
                    }
                }
            }
        }
        compose.savePicture("banner-1024x500", STORE)
    }
}
