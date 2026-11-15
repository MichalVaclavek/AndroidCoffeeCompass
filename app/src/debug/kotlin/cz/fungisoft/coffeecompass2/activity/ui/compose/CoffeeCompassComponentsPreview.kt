package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview

import cz.fungisoft.coffeecompass2.R

/** Preview catalogue only; no entry point or demo content in production screens. */
@Preview(name = "Shared components", widthDp = 360, heightDp = 760, locale = "cs")
@Preview(name = "Shared components - large Czech text", widthDp = 320, heightDp = 1000,
    fontScale = 1.5f, locale = "cs")
@Composable
private fun CoffeeCompassComponentsPreview() {
    CoffeeCompassTheme {
        Surface {
            Column {
                CoffeeCompassTopAppBar(
                    title = stringResource(R.string.preview_long_title),
                    subtitle = stringResource(R.string.preview_long_subtitle),
                    onNavigateUp = {}
                )
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                        .padding(CoffeeCompassSpacing.horizontal),
                    verticalArrangement = Arrangement.spacedBy(CoffeeCompassSpacing.contentGap)
                ) {
                    CoffeeCompassPrimaryButton(
                        text = stringResource(R.string.action_close),
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                    CoffeeCompassPrimaryButton(
                        text = stringResource(R.string.preview_primary_action),
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                    CoffeeCompassPrimaryButton(
                        text = stringResource(R.string.preview_primary_action),
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false
                    )
                    CoffeeCompassSecondaryButton(
                        text = stringResource(R.string.preview_secondary_action),
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                    CoffeeCompassSecondaryButton(
                        text = stringResource(R.string.preview_secondary_action),
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false
                    )
                }
            }
        }
    }
}
