package cz.fungisoft.coffeecompass2.activity.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview

import cz.fungisoft.coffeecompass2.R

/** Debug-only build and IDE preview check using the shared components. */
@Preview(name = "Compose setup", showBackground = true, widthDp = 360)
@Composable
private fun ComposeSetupPreview() {
    CoffeeCompassTheme {
        Surface {
            Column(
                modifier = Modifier.fillMaxWidth().padding(CoffeeCompassSpacing.horizontal),
                verticalArrangement = Arrangement.spacedBy(CoffeeCompassSpacing.vertical)
            ) {
                Text(stringResource(R.string.app_name))
                CoffeeCompassPrimaryButton(stringResource(R.string.action_close), onClick = {})
            }
        }
    }
}
