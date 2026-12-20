package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

import cz.fungisoft.coffeecompass2.R

/** Filled tonal action with the same shape and colors as the XML FAB. */
@Composable
internal fun CoffeeCompassFab(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick, enabled = enabled,
        shape = RoundedCornerShape(dimensionResource(R.dimen.modern_fab_corner)),
        color = colorResource(if (enabled) R.color.modern_primary_container
            else R.color.modern_disabled_container),
        contentColor = colorResource(if (enabled) R.color.modern_on_primary_container
            else R.color.modern_disabled_content),
        modifier = modifier.size(56.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), description, Modifier.size(24.dp))
        }
    }
}

@Composable
internal fun CoffeeCompassIconAction(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    destructive: Boolean = false
) {
    IconButton(
        onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = colorResource(if (destructive) R.color.modern_error else R.color.modern_on_surface_variant),
            disabledContentColor = colorResource(R.color.modern_on_surface).copy(alpha = 0.38f)
        )
    ) {
        Icon(painterResource(icon), description, Modifier.size(24.dp))
    }
}
