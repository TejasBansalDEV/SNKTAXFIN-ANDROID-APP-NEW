package com.snktaxfin.app.preview

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.snktaxfin.app.design.SnkTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w400dp-h3600dp-xhdpi")
class StyleBoardPictures {
    @get:Rule val compose = createComposeRule()

    private fun shoot(name: String, dark: Boolean, open: Boolean) {
        compose.setContent { SnkTheme(dark) { StyleBoard(Modifier.fillMaxWidth(), workingOpen = open) } }
        val file = File("build/pictures/$name.png").apply { parentFile?.mkdirs() }
        file.outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun light() = shoot("board-light", dark = false, open = false)

    @Test fun lightOpen() = shoot("board-light-open", dark = false, open = true)

    @Test fun dark() = shoot("board-dark", dark = true, open = true)
}
