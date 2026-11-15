package cz.fungisoft.coffeecompass2.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTheme

@Preview(name = "Widget settings", widthDp = 360, heightDp = 640)
@Preview(name = "Widget settings - large text", widthDp = 320, heightDp = 480, fontScale = 1.5f)
@Composable
private fun WidgetConfigurationPreview() {
    CoffeeCompassTheme {
        WidgetConfigurationScreen(
            selectedDistance = 1000,
            onDistanceSelected = {},
            onClose = {}
        )
    }
}
