package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    val background = AppCompatResources.getColorStateList(context, R.color.modern_primary_background)
    val foreground = AppCompatResources.getColorStateList(context, R.color.modern_primary_text)
    val enabledState = intArrayOf(android.R.attr.state_enabled)
    CoffeeCompassButton(text, onClick, modifier, enabled, ButtonDefaults.buttonColors(
        containerColor = Color(background.getColorForState(enabledState, background.defaultColor)),
        contentColor = Color(foreground.getColorForState(enabledState, foreground.defaultColor)),
        disabledContainerColor = Color(background.getColorForState(intArrayOf(), background.defaultColor)),
        disabledContentColor = Color(foreground.getColorForState(intArrayOf(), foreground.defaultColor))
    ))
}

/** Matches the XML outlined secondary action and its state colors. */
@Composable
internal fun CoffeeCompassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val foreground = AppCompatResources.getColorStateList(context, R.color.modern_secondary_text)
    val stroke = AppCompatResources.getColorStateList(context, R.color.modern_button_stroke)
    val enabledState = intArrayOf(android.R.attr.state_enabled)
    OutlinedButton(
        onClick = onClick, enabled = enabled,
        modifier = modifier.defaultMinSize(minWidth = dimensionResource(R.dimen.button_min_width),
            minHeight = CoffeeCompassSpacing.controlMinHeight),
        shape = CircleShape,
        contentPadding = actionPadding(),
        border = BorderStroke(1.dp, Color(stroke.getColorForState(
            if (enabled) enabledState else intArrayOf(), stroke.defaultColor))),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color(foreground.getColorForState(enabledState, foreground.defaultColor)),
            disabledContentColor = Color(foreground.getColorForState(intArrayOf(), foreground.defaultColor))
        )
    ) { ActionLabel(text) }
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
        shape = CircleShape,
        contentPadding = actionPadding(),
        elevation = null,
        colors = colors
    ) {
        ActionLabel(text)
    }
}

@Composable
private fun actionPadding() = PaddingValues(
    horizontal = dimensionResource(R.dimen.modern_button_horizontal_padding),
    vertical = dimensionResource(R.dimen.button_content_padding)
)

@Composable
private fun ActionLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
}
