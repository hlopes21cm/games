package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Unicórnio nas Nuvens`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Unicórnio nas Nuvens", context.getString(R.string.app_name))
    }

    @Test
    fun `home screen navigates to customize and gameplay and pause menu works`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("play_button").assertIsDisplayed()
        composeRule.onNodeWithTag("customize_button").assertIsDisplayed()
        composeRule.onNodeWithTag("sound_toggle_button").assertIsDisplayed()

        // Navigate to Customize and equip/unlock item
        composeRule.onNodeWithTag("customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ATELIÊ DO UNICÓRNIO").assertIsDisplayed()
        composeRule.onNodeWithTag("item_body_pink").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("customize_back_button").performClick()
        composeRule.waitForIdle()

        // Pause autoAdvance while active 60fps game loop is running, step frames, then pause
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("play_button").performClick()
        repeat(10) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithTag("pause_button").assertIsDisplayed().performClick()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        composeRule.onNodeWithText("JOGO PAUSADO").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("play_button").assertIsDisplayed()
    }
}
