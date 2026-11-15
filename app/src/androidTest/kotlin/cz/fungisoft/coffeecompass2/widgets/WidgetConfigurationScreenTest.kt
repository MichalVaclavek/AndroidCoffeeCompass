package cz.fungisoft.coffeecompass2.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry

import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

import cz.fungisoft.coffeecompass2.R
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTheme

@RunWith(AndroidJUnit4::class)
class WidgetConfigurationScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun choicesAndCloseRemainReachableOnASmallScreenWithLargeText() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        var closed = false
        composeRule.setContent {
            val density = LocalDensity.current
            // Confine this change to the composition, preserving the phone's font setting.
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                Box(modifier = Modifier.requiredSize(320.dp, 400.dp)) {
                    var selectedDistance by remember { mutableIntStateOf(1000) }
                    CoffeeCompassTheme {
                        WidgetConfigurationScreen(
                            selectedDistance = selectedDistance,
                            onDistanceSelected = { selectedDistance = it },
                            onClose = { closed = true }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.widget_distance_2000))
            .performScrollTo().assertIsDisplayed().performClick().assertIsSelected()
        composeRule.onNodeWithText(
            context.getString(R.string.action_close)
                .uppercase(context.resources.configuration.locales[0])
        ).performScrollTo().assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(closed) }
    }
}
