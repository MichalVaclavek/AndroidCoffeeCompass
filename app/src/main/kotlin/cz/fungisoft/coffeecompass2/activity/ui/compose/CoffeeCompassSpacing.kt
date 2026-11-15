package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import cz.fungisoft.coffeecompass2.R

/** Resource-backed spacing used by screen content and shared controls. */
internal object CoffeeCompassSpacing {
    val horizontal @Composable get() = dimensionResource(R.dimen.activity_horizontal_margin)
    val vertical @Composable get() = dimensionResource(R.dimen.activity_vertical_margin)
    val contentGap @Composable get() = dimensionResource(R.dimen.content_gap)
    val sectionGap @Composable get() = dimensionResource(R.dimen.section_gap)
    val controlMinHeight @Composable get() = dimensionResource(R.dimen.control_min_height)
}
