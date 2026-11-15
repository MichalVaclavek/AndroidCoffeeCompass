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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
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
    val context = LocalContext.current
    val density = LocalDensity.current
    val singleLineHeight = remember(context, density) {
        val attributes = context.obtainStyledAttributes(intArrayOf(androidx.appcompat.R.attr.actionBarSize))
        try {
            with(density) { attributes.getDimension(0, 56 * density.density).toDp() }
        } finally {
            attributes.recycle()
        }
    }
    TopAppBar(
        modifier = modifier,
        title = {
            Column(Modifier.padding(start = CoffeeCompassSpacing.horizontal)) {
                Text(title, style = MaterialTheme.typography.titleLarge,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.background,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack,
                    stringResource(androidx.appcompat.R.string.abc_action_bar_up_description))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            titleContentColor = MaterialTheme.colorScheme.onTertiary,
            navigationIconContentColor = MaterialTheme.colorScheme.onTertiary
        ),
        expandedHeight = if (subtitle == null) singleLineHeight
            else dimensionResource(R.dimen.toolbar_with_subtitle_height),
        windowInsets = WindowInsets(0, 0, 0, 0)
    )
}
