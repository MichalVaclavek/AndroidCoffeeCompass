package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow

import cz.fungisoft.coffeecompass2.R

/** Toolbar for BaseActivity, which already applies system-bar insets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CoffeeCompassTopAppBar(
    title: String,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val density = LocalDensity.current
    val minimumHeight = dimensionResource(R.dimen.modern_toolbar_height)
    val textHeight = with(density) { (if (subtitle == null) 28.sp else 48.sp).toDp() }
    val foreground = colorResource(R.color.modern_on_surface)
    TopAppBar(
        modifier = modifier,
        title = {
            Column(Modifier.padding(vertical = 8.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.titleSmall,
                        color = colorResource(R.color.modern_on_surface_variant),
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigateUp, colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Transparent, contentColor = foreground)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack,
                    stringResource(androidx.appcompat.R.string.abc_action_bar_up_description))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(R.color.modern_surface),
            titleContentColor = foreground,
            navigationIconContentColor = foreground
        ),
        expandedHeight = maxOf(minimumHeight, textHeight + 16.dp),
        windowInsets = WindowInsets(0, 0, 0, 0)
    )
}
