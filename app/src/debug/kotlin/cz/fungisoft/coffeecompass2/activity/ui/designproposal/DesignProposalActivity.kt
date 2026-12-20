package cz.fungisoft.coffeecompass2.activity.ui.designproposal

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

import cz.fungisoft.coffeecompass2.R

/** Debug-only, local review catalogue. It never uses services, accounts or repositories. */
class DesignProposalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent {
            var xml by rememberSaveable { mutableStateOf(intent.getBooleanExtra("xml", false)) }
            var forms by rememberSaveable { mutableStateOf(intent.getBooleanExtra("forms", false)) }
            ProposalTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.windowInsetsPadding(WindowInsets.systemBars).imePadding()) {
                        Text(stringResource(R.string.proposal_title),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                        Row(Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(!xml, { xml = false }, modifier = Modifier.weight(1f),
                                label = { Text(stringResource(R.string.proposal_compose)) })
                            FilterChip(xml, { xml = true }, modifier = Modifier.weight(1f),
                                label = { Text(stringResource(R.string.proposal_xml)) })
                        }
                        Row(Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(!forms, { forms = false }, modifier = Modifier.weight(1f),
                                label = { Text(stringResource(R.string.proposal_actions)) })
                            FilterChip(forms, { forms = true }, modifier = Modifier.weight(1f),
                                label = { Text(stringResource(R.string.proposal_forms)) })
                        }
                        ProposalPage(xml, forms, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
