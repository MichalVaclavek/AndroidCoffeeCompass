package cz.fungisoft.coffeecompass2.activity.ui.comments

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import cz.fungisoft.coffeecompass2.R
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTopAppBar
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassFab
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassIconAction
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassCard
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassSpacing
import cz.fungisoft.coffeecompass2.entity.Comment

/** Rendering only: permissions, loading and mutations come from the existing ViewModel. */
@Composable
internal fun CommentsScreen(
    state: CommentsUiState,
    siteName: String,
    onNavigateUp: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier.fillMaxSize()) {
        Column {
            CoffeeCompassTopAppBar(
                title = stringResource(R.string.comments_title),
                subtitle = siteName,
                onNavigateUp = onNavigateUp
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    state = rememberLazyListState(),
                    modifier = Modifier.fillMaxSize().testTag("comments-list"),
                    contentPadding = PaddingValues(
                        start = CoffeeCompassSpacing.horizontal,
                        end = CoffeeCompassSpacing.horizontal,
                        top = CoffeeCompassSpacing.contentGap,
                        bottom = if (state.isOffline) CoffeeCompassSpacing.contentGap else 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(CoffeeCompassSpacing.contentGap)
                ) {
                    items(state.comments, key = { it.id }) { comment ->
                        CommentRow(comment, state.canModify(comment), !state.isBusy,
                            onEdit = { onEdit(comment.id) }, onDelete = { onDelete(comment.id) })
                    }
                    if (state.status == CommentsUiState.Status.EMPTY) {
                        item("empty") { CommentsMessage(stringResource(R.string.no_comments_available)) }
                    } else if (state.status == CommentsUiState.Status.ERROR && state.comments.isEmpty()) {
                        item("error") {
                            CommentsMessage(state.error ?: stringResource(R.string.comments_load_failed), error = true)
                        }
                    }
                }
                if (!state.isOffline) {
                    CoffeeCompassFab(R.drawable.ic_action_add_24,
                        description = stringResource(R.string.new_comment),
                        onClick = onAdd, enabled = !state.isBusy,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp))
                }
                if (state.isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center).size(48.dp)
                            .testTag("comments-progress"),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentsMessage(message: String, error: Boolean = false) {
    CoffeeCompassCard(Modifier.fillMaxWidth()) {
        Text(message, modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.modern_card_padding)),
            style = MaterialTheme.typography.bodyLarge,
            color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun CommentRow(
    comment: Comment,
    canModify: Boolean,
    enabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    CoffeeCompassCard(
        modifier = Modifier.fillMaxWidth().testTag("comment-row-${comment.id}")
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.modern_card_padding))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (!canModify) {
                        Text(comment.userName.orEmpty(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium)
                    }
                    Text(comment.createdOnString.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (canModify) FontWeight.Medium else FontWeight.Normal)
                }
                if (canModify) {
                    CoffeeCompassIconAction(R.drawable.ic_baseline_edit_32,
                        stringResource(R.string.edit_comment_description), onEdit, enabled)
                    CoffeeCompassIconAction(R.drawable.ic_baseline_delete_outline_36,
                        stringResource(R.string.delete_comment), onDelete, enabled, destructive = true)
                }
            }
            val rating = comment.starsFromUser.coerceIn(0, 5)
            val ratingDescription = stringResource(R.string.comment_rating_accessibility, rating)
            Row(
                modifier = Modifier.padding(top = 4.dp)
                    .clearAndSetSemantics { contentDescription = ratingDescription },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.car_label_rating), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                repeat(5) { index ->
                    Image(
                        painterResource(if (index < rating) R.drawable.cup_rating_grey_full_5
                            else R.drawable.cup_rating_empty_4),
                        contentDescription = null,
                        modifier = Modifier.padding(start = 4.dp).size(18.dp)
                    )
                }
            }
            Text(comment.text.orEmpty(), modifier = Modifier.padding(top = CoffeeCompassSpacing.contentGap),
                style = MaterialTheme.typography.bodyLarge)
        }
    }
}
