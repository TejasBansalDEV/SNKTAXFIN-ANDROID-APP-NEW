package com.snktaxfin.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.snktaxfin.app.R
import com.snktaxfin.app.content.Certificate
import com.snktaxfin.app.design.SnkTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CertificatesPageTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `a certificate opens and closes`() {
        compose.setContent { SnkTheme { CertificatesPage(listOf(Certificate("LL.B", R.drawable.ic_mark))) {} } }
        compose.onNodeWithText("LL.B").performScrollTo().performClick()
        compose.onNodeWithText("Pinch or double-tap to look closer").assertIsDisplayed()
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Pinch or double-tap to look closer").assertDoesNotExist()
    }
}
