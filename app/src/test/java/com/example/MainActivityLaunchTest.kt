package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xhdpi")
class MainActivityLaunchTest {

    @Before
    fun initFirebaseForTest() {
        val context = RuntimeEnvironment.getApplication()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:87821412617:android:8a93e5173e85e9e81f4bd8")
                    .setProjectId("gen-lang-client-0713321835")
                    .setApiKey("fake-test-key")
                    .build()
            )
        }
    }

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesDirectlyIntoAnalyzeScreenAsGuest() {
        composeRule.onNodeWithTag("topbar_plan_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("topbar_login_button").assertIsDisplayed()
        composeRule.onNodeWithTag("upload_chart_card").assertIsDisplayed()
        composeRule.onNodeWithTag("pick_screenshot_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_bullish_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_bearish_btn").assertIsDisplayed()

        // Open Plan screen and return via back button
        composeRule.onNodeWithTag("topbar_plan_pill").performClick()
        composeRule.onNodeWithTag("plan_back_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("pick_screenshot_button").assertIsDisplayed()

        // Open optional Login screen and return as guest
        composeRule.onNodeWithTag("topbar_login_button").performClick()
        composeRule.onNodeWithTag("continue_guest_button").performClick()
        composeRule.onNodeWithTag("pick_screenshot_button").assertIsDisplayed()

        // Navigate across bottom tabs
        composeRule.onNodeWithTag("nav_learn").performClick()
        composeRule.onNodeWithTag("nav_journal").performClick()
        composeRule.onNodeWithTag("nav_analyze").performClick()
        composeRule.onNodeWithTag("pick_screenshot_button").assertIsDisplayed()
    }
}
