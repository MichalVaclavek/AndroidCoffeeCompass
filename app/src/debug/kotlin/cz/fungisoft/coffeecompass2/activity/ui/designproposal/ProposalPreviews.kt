package cz.fungisoft.coffeecompass2.activity.ui.designproposal

import android.view.LayoutInflater
import androidx.appcompat.view.ContextThemeWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.material.textfield.TextInputLayout

import cz.fungisoft.coffeecompass2.R

@Composable
internal fun ProposalPage(xml: Boolean, forms: Boolean, modifier: Modifier = Modifier) {
    if (xml) {
        key(forms) {
            AndroidView(modifier = modifier.fillMaxSize().clipToBounds(), factory = { context ->
                val themed = ContextThemeWrapper(context, R.style.Theme_CoffeeCompass_Proposal)
                LayoutInflater.from(themed).inflate(
                    if (forms) R.layout.proposal_forms else R.layout.proposal_actions, null
                ).also { view ->
                    view.findViewById<TextInputLayout>(R.id.proposal_name_input)?.error =
                        themed.getString(R.string.proposal_required)
                }
            })
        }
    } else {
        if (forms) FormsPage(modifier) else ActionsPage(modifier)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionsPage(modifier: Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopAppBar(
            title = {
                Column {
                    Text(stringResource(R.string.proposal_screen_title), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.proposal_subtitle), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = { IconButton({}) { Icon(Icons.AutoMirrored.Filled.ArrowBack,
                stringResource(androidx.appcompat.R.string.abc_action_bar_up_description)) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            windowInsets = WindowInsets(0, 0, 0, 0)
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({}, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = CircleShape, contentPadding = PaddingValues(24.dp, 12.dp)) {
                Text(stringResource(R.string.proposal_save))
            }
            OutlinedButton({}, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)) {
                Text(stringResource(R.string.proposal_cancel))
            }
            OutlinedButton({}, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = CircleShape, border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text(stringResource(R.string.proposal_delete))
            }
            Button({}, enabled = false, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = colorResource(R.color.modern_disabled_container),
                    disabledContentColor = colorResource(R.color.modern_disabled_content))) {
                Text(stringResource(R.string.proposal_disabled))
            }
            Spacer(Modifier.size(8.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.proposal_card_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.proposal_card_metadata), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary)
                    Text(stringResource(R.string.proposal_card_body), style = MaterialTheme.typography.bodyLarge)
                    TextButton({}, Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.proposal_card_detail))
                    }
                }
            }
            FloatingActionButton({}, modifier = Modifier.align(Alignment.End).padding(top = 16.dp).size(56.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
                Icon(painterResource(R.drawable.ic_action_add_24), stringResource(R.string.new_comment),
                    modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun FormsPage(modifier: Modifier) {
    var note by remember { mutableStateOf("") }
    var notifications by remember { mutableStateOf(true) }
    var offline by remember { mutableStateOf(true) }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.proposal_form_title), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField("", {}, modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.proposal_name)) }, isError = true,
            supportingText = { Text(stringResource(R.string.proposal_required)) }, shape = RoundedCornerShape(12.dp))
        OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.proposal_note)) },
            supportingText = { Text(stringResource(R.string.proposal_note_hint)) }, shape = RoundedCornerShape(12.dp))
        OutlinedTextField(stringResource(R.string.proposal_email_example), {}, enabled = false,
            modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.proposal_email)) },
            shape = RoundedCornerShape(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(notifications, { notifications = it })
            Text(stringResource(R.string.proposal_notifications), style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.proposal_offline), modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge)
            Switch(offline, { offline = it })
        }
        Text(stringResource(R.string.proposal_dialog_label),
            modifier = Modifier.padding(top = 16.dp), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.padding(24.dp)) {
                Text(stringResource(R.string.proposal_dialog_title), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.proposal_dialog_body), modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 18.sp, lineHeight = 26.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.End) {
                    TextButton({}, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)) {
                        Text(stringResource(R.string.proposal_cancel), fontSize = 16.sp)
                    }
                    TextButton({}, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                        Text(stringResource(R.string.proposal_dialog_delete), fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Preview(name = "M3 proposal - Compose actions", widthDp = 360, heightDp = 820, locale = "cs")
@Preview(name = "M3 proposal - Compose actions large", widthDp = 320, heightDp = 1100, fontScale = 1.5f, locale = "cs")
@Composable
private fun ComposeActionsPreview() { ProposalTheme { Surface { ProposalPage(false, false) } } }

@Preview(name = "M3 proposal - XML actions", widthDp = 360, heightDp = 820, locale = "cs")
@Preview(name = "M3 proposal - XML actions large", widthDp = 320, heightDp = 1100, fontScale = 1.5f, locale = "cs")
@Composable
private fun XmlActionsPreview() { ProposalTheme { Surface { ProposalPage(true, false) } } }

@Preview(name = "M3 proposal - Compose forms", widthDp = 360, heightDp = 1000, locale = "cs")
@Preview(name = "M3 proposal - Compose forms large", widthDp = 320, heightDp = 1350, fontScale = 1.5f, locale = "cs")
@Composable
private fun ComposeFormsPreview() { ProposalTheme { Surface { ProposalPage(false, true) } } }

@Preview(name = "M3 proposal - XML forms", widthDp = 360, heightDp = 1000, locale = "cs")
@Preview(name = "M3 proposal - XML forms large", widthDp = 320, heightDp = 1350, fontScale = 1.5f, locale = "cs")
@Composable
private fun XmlFormsPreview() { ProposalTheme { Surface { ProposalPage(true, true) } } }
