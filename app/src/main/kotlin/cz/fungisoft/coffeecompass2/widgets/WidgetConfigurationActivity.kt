package cz.fungisoft.coffeecompass2.widgets

import android.content.Intent
import android.os.Bundle

import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import cz.fungisoft.coffeecompass2.activity.BaseActivity
import cz.fungisoft.coffeecompass2.activity.data.WidgetSettingsPreferenceHelper
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTheme

/** Configures the widget's search distance using the existing preference store. */
class WidgetConfigurationActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = WidgetSettingsPreferenceHelper(this)

        setContent {
            // Metres are stable across app versions; the old XML radio IDs are not.
            // Preferences also restore the selection after activity/process recreation.
            var selectedDistance by remember { mutableIntStateOf(preferences.searchDistance) }

            CoffeeCompassTheme {
                WidgetConfigurationScreen(
                    selectedDistance = selectedDistance,
                    onDistanceSelected = { distance ->
                        preferences.putSearchDistance(distance)
                        selectedDistance = distance
                    },
                    onClose = ::closeSettings
                )
            }
        }
    }

    private fun closeSettings() {
        MainAppWidgetProvider.updateCoffeeSiteWidget(this, null, true)
        setResult(RESULT_OK, Intent())
        finish()
    }
}
