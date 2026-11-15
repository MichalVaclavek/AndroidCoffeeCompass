package cz.fungisoft.coffeecompass2.widgets

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.view.WindowManager

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

import java.io.File
import java.io.FileOutputStream

import cz.fungisoft.coffeecompass2.R
import cz.fungisoft.coffeecompass2.activity.data.WidgetSettingsPreferenceHelper

/** Integration coverage for persisted legacy settings and activity completion. */
@RunWith(AndroidJUnit4::class)
class WidgetConfigurationActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var preferences: SharedPreferences
    private var originalDistance: Int? = null
    private var originalRadio: Int? = null
    private var scenario: ActivityScenario<WidgetConfigurationActivity>? = null

    @Before
    fun preserveSettings() {
        preferences = context.getSharedPreferences("sharedWidgetPrefs", Activity.MODE_PRIVATE)
        originalDistance = if (preferences.contains(DISTANCE_KEY)) {
            preferences.getInt(DISTANCE_KEY, 1000)
        } else null
        originalRadio = if (preferences.contains(RADIO_KEY)) {
            preferences.getInt(RADIO_KEY, 4)
        } else null
    }

    @After
    fun restoreSettings() {
        scenario?.close()
        val editor = preferences.edit()
        originalDistance?.let { editor.putInt(DISTANCE_KEY, it) } ?: editor.remove(DISTANCE_KEY)
        originalRadio?.let { editor.putInt(RADIO_KEY, it) } ?: editor.remove(RADIO_KEY)
        assertTrue(editor.commit())
    }

    @Test
    fun firstOpenSelectsTheExistingDefaultDistance() {
        assertTrue(preferences.edit().remove(DISTANCE_KEY).remove(RADIO_KEY).commit())
        launchSettings()
        composeRule.onNodeWithText(context.getString(R.string.widget_distance_1000))
            .assertIsSelected()
        assertEquals(1000, WidgetSettingsPreferenceHelper(context).searchDistance)
    }

    @Test
    fun storedMetresTakePrecedenceOverAnObsoleteRadioId() {
        storeDistance(2000)
        assertTrue(preferences.edit().putInt(RADIO_KEY, Int.MAX_VALUE).commit())
        launchSettings()
        composeRule.onNodeWithText(context.getString(R.string.widget_distance_2000))
            .assertIsSelected()
        composeRule.onAllNodes(isSelectable() and isSelected()).assertCountEquals(1)
    }

    @Test
    fun everyDistanceIsSavedImmediatelyAndSurvivesRecreationAndReopening() {
        storeDistance(1000)
        launchSettings()
        val options = listOf(
            200 to R.string.widget_distance_200,
            500 to R.string.widget_distance_500,
            1000 to R.string.widget_distance_1000,
            2000 to R.string.widget_distance_2000
        )

        options.forEach { (distance, labelId) ->
            val label = context.getString(labelId)
            composeRule.onNodeWithText(label).performScrollTo().performClick().assertIsSelected()
            composeRule.runOnIdle {
                assertEquals(distance, WidgetSettingsPreferenceHelper(context).searchDistance)
            }
            scenario!!.recreate()
            composeRule.onNodeWithText(label).assertIsSelected()
            scenario!!.close()
            launchSettings()
            composeRule.onNodeWithText(label).assertIsSelected()
            composeRule.onAllNodes(isSelectable() and isSelected()).assertCountEquals(1)
        }
    }

    @Test
    fun closeButtonConfirmsTheSettings() {
        storeDistance(500)
        launchSettings()
        val label = context.getString(R.string.action_close)
            .uppercase(context.resources.configuration.locales[0])
        composeRule.onNodeWithText(label).performScrollTo().performClick()
        assertEquals(Activity.RESULT_OK, scenario!!.result.resultCode)
        assertEquals(500, WidgetSettingsPreferenceHelper(context).searchDistance)
    }

    @Test
    fun toolbarNavigationConfirmsTheSettings() {
        storeDistance(200)
        launchSettings()
        composeRule.onNodeWithContentDescription(
            context.getString(androidx.appcompat.R.string.abc_action_bar_up_description)
        ).performClick()
        assertEquals(Activity.RESULT_OK, scenario!!.result.resultCode)
    }

    @Test
    fun systemBackKeepsTheOldCancelledResultAndTheImmediatelySavedDistance() {
        storeDistance(1000)
        launchSettings()
        composeRule.onNodeWithText(context.getString(R.string.widget_distance_500))
            .performScrollTo().performClick()
        scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        assertEquals(Activity.RESULT_CANCELED, scenario!!.result.resultCode)
        assertEquals(500, WidgetSettingsPreferenceHelper(context).searchDistance)
    }

    @Test
    fun capturesThePilotForVisualReview() {
        storeDistance(1000)
        launchSettings()
        composeRule.onNodeWithText(context.getString(R.string.widget_distance_1000))
            .assertIsSelected()
        composeRule.waitForIdle()
        waitForWindowFocus()
        // Wait for platform window transitions as well as Compose's own frames.
        InstrumentationRegistry.getInstrumentation().uiAutomation.waitForIdle(500, 5_000)
        val rootBounds = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val labelBounds = composeRule.onNodeWithText(
            context.getString(R.string.widget_search_distance_label)
        ).fetchSemanticsNode().boundsInRoot
        File(context.getExternalFilesDir(null), "widget-settings-layout.txt").writeText(
            "root=$rootBounds\nlabel=$labelBounds\n" +
                "density=${context.resources.displayMetrics.density}\n" +
                "marginPx=${context.resources.getDimension(R.dimen.activity_horizontal_margin)}\n"
        )
        val screenshot = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        assertNotNull(screenshot)
        val file = File(context.getExternalFilesDir(null), "widget-settings-compose.png")
        FileOutputStream(file).use { output ->
            assertTrue(screenshot.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
        screenshot.recycle()
    }

    private fun launchSettings() {
        scenario = ActivityScenario.launchActivityForResult(
            Intent(context, WidgetConfigurationActivity::class.java)
        )
        scenario!!.onActivity {
            // Keep only the test window awake; do not change system screen settings.
            it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        waitForWindowFocus()
    }

    private fun waitForWindowFocus() {
        // Compose can be idle before Android finishes the activity transition.
        composeRule.waitUntil(timeoutMillis = 5_000) {
            var focused = false
            scenario!!.onActivity { focused = it.hasWindowFocus() }
            focused
        }
    }

    private fun storeDistance(distance: Int) {
        assertTrue(preferences.edit().putInt(DISTANCE_KEY, distance).commit())
    }

    private companion object {
        const val DISTANCE_KEY = "searchDistanceWidget"
        const val RADIO_KEY = "selectedDistanceRadioWidget"
    }
}
