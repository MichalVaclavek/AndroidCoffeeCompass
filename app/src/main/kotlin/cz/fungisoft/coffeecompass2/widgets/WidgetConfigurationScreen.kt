package cz.fungisoft.coffeecompass2.widgets

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role

import cz.fungisoft.coffeecompass2.R
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassPrimaryButton
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassSpacing
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTopAppBar

private data class DistanceOption(
    val metres: Int,
    @param:StringRes @get:StringRes val label: Int
)

private val distanceOptions = listOf(
    DistanceOption(200, R.string.widget_distance_200),
    DistanceOption(500, R.string.widget_distance_500),
    DistanceOption(1000, R.string.widget_distance_1000),
    DistanceOption(2000, R.string.widget_distance_2000)
)

/** Stateless content: the activity owns persistence and completion. */
@Composable
internal fun WidgetConfigurationScreen(
    selectedDistance: Int,
    onDistanceSelected: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column {
            CoffeeCompassTopAppBar(
                title = stringResource(R.string.widget_settings_title),
                onNavigateUp = onClose
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = CoffeeCompassSpacing.horizontal,
                        vertical = CoffeeCompassSpacing.vertical
                    )
            ) {
                Text(
                    text = stringResource(R.string.widget_search_distance_label),
                    modifier = Modifier.padding(bottom = CoffeeCompassSpacing.contentGap),
                    style = MaterialTheme.typography.titleMedium
                )

                Column(modifier = Modifier.selectableGroup()) {
                    distanceOptions.forEach { option ->
                        val selected = option.metres == selectedDistance
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = CoffeeCompassSpacing.controlMinHeight)
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { onDistanceSelected(option.metres) }
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                modifier = Modifier.padding(end = CoffeeCompassSpacing.contentGap),
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colorResource(R.color.modern_primary),
                                    unselectedColor = colorResource(R.color.modern_on_surface_variant)
                                )
                            )
                            Text(
                                text = stringResource(option.label),
                                color = colorResource(R.color.modern_on_surface),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                CoffeeCompassPrimaryButton(
                    text = stringResource(R.string.action_close),
                    onClick = onClose,
                    modifier = Modifier.padding(top = CoffeeCompassSpacing.sectionGap).fillMaxWidth()
                )
            }
        }
    }
}
