package cz.fungisoft.coffeecompass2.activity.ui.designproposal

import androidx.compose.runtime.Composable

import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTheme

/** The comparison catalogue now uses the same theme as the production Compose screens. */
@Composable
internal fun ProposalTheme(content: @Composable () -> Unit) {
    CoffeeCompassTheme(content)
}
