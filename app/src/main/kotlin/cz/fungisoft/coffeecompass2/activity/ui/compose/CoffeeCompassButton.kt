package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import cz.fungisoft.coffeecompass2.R

/** Main action; the XML selectors also supply Compose's disabled colors. */
@Composable
internal fun CoffeeCompassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    LocalConfiguration.current
    val background = AppCompatResources.getColorStateList(context, R.color.button_primary_background)
    val foreground = AppCompatResources.getColorStateList(context, R.color.button_primary_text)
    val enabledState = intArrayOf(android.R.attr.state_enabled)
    CoffeeCompassButton(text, onClick, modifier, enabled, ButtonDefaults.buttonColors(
        containerColor = Color(background.getColorForState(enabledState, background.defaultColor)),
        contentColor = Color(foreground.getColorForState(enabledState, foreground.defaultColor)),
        disabledContainerColor = Color(background.getColorForState(intArrayOf(), background.defaultColor)),
        disabledContentColor = Color(foreground.getColorForState(intArrayOf(), foreground.defaultColor))
    ))
}

/** Matches CoffeeCompass.Button.Secondary, including its existing disabled palette. */
@Composable
internal fun CoffeeCompassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    CoffeeCompassButton(text, onClick, modifier, enabled, ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        disabledContentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ))
}

@Composable
private fun CoffeeCompassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: ButtonColors
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(
            minWidth = dimensionResource(R.dimen.button_min_width),
            minHeight = CoffeeCompassSpacing.controlMinHeight
        ),
        shape = RoundedCornerShape(dimensionResource(R.dimen.button_corner_radius)),
        contentPadding = PaddingValues(dimensionResource(R.dimen.button_content_padding)),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 8.dp),
        colors = colors
    ) {
        Text(
            text = text.uppercase(LocalConfiguration.current.locales[0]),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center
        )
    }
}
