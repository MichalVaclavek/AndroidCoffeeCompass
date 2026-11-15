package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

import cz.fungisoft.coffeecompass2.R

/** Interaction and text-fit coverage for the reusable controls, without app preferences. */
@RunWith(AndroidJUnit4::class)
class CoffeeCompassComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun disabledButtonsIgnoreTouchAndEnabledButtonsInvokeTheirActions() {
        var primaryClicks = 0
        var secondaryClicks = 0
        val label = context.getString(R.string.action_close)
        composeRule.setContent {
            CoffeeCompassTheme {
                Column {
                    CoffeeCompassPrimaryButton(label, { primaryClicks++ },
                        Modifier.testTag("disabled-primary"), enabled = false)
                    CoffeeCompassSecondaryButton(label, { secondaryClicks++ },
                        Modifier.testTag("disabled-secondary"), enabled = false)
                    CoffeeCompassPrimaryButton(label, { primaryClicks++ }, Modifier.testTag("primary"))
                    CoffeeCompassSecondaryButton(label, { secondaryClicks++ }, Modifier.testTag("secondary"))
                }
            }
        }
        composeRule.onNodeWithTag("disabled-primary").assertIsNotEnabled().performTouchInput { click() }
        composeRule.onNodeWithTag("disabled-secondary").assertIsNotEnabled().performTouchInput { click() }
        composeRule.runOnIdle {
            assertEquals(0, primaryClicks)
            assertEquals(0, secondaryClicks)
        }
        composeRule.onNodeWithTag("primary").performClick()
        composeRule.onNodeWithTag("secondary").performClick()
        composeRule.runOnIdle {
            assertEquals(1, primaryClicks)
            assertEquals(1, secondaryClicks)
        }
    }

    @Test
    fun longCzechLabelsWrapWithoutClippingWithLargeText() {
        val primary = context.getString(R.string.preview_primary_action)
        val secondary = context.getString(R.string.preview_secondary_action)
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                CoffeeCompassTheme {
                    Surface {
                        Column(Modifier.requiredWidth(320.dp)) {
                            CoffeeCompassPrimaryButton(primary, {}, Modifier.fillMaxWidth())
                            CoffeeCompassSecondaryButton(secondary, {}, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
        for (label in listOf(primary, secondary)) {
            val results = mutableListOf<TextLayoutResult>()
            composeRule.onNodeWithText(label.uppercase(context.resources.configuration.locales[0]),
                useUnmergedTree = true).assertIsDisplayed()
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
            composeRule.runOnIdle {
                assertEquals(1, results.size)
                assertTrue(results.single().lineCount > 1)
                assertFalse(results.single().hasVisualOverflow)
            }
        }
    }

    @Test
    fun longToolbarTextKeepsNavigateUpAccessible() {
        var navigated = false
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                CoffeeCompassTheme {
                    CoffeeCompassTopAppBar(
                        title = context.getString(R.string.preview_long_title),
                        subtitle = context.getString(R.string.preview_long_subtitle),
                        onNavigateUp = { navigated = true },
                        modifier = Modifier.requiredWidth(320.dp)
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription(
            context.getString(androidx.appcompat.R.string.abc_action_bar_up_description)
        ).assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(navigated) }
    }
}
