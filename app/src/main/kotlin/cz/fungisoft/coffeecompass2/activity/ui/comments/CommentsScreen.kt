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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit

import cz.fungisoft.coffeecompass2.R
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTopAppBar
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
                    contentPadding = PaddingValues(top = 2.dp, bottom = if (state.isOffline) 2.dp else 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.comments, key = { it.id }) { comment ->
                        CommentRow(comment, state.canModify(comment), !state.isBusy,
                            onEdit = { onEdit(comment.id) }, onDelete = { onDelete(comment.id) })
                    }
                    if (state.status == CommentsUiState.Status.EMPTY) {
                        item("empty") { CommentsMessage(stringResource(R.string.no_comments_available)) }
                    } else if (state.status == CommentsUiState.Status.ERROR && state.comments.isEmpty()) {
                        item("error") {
                            CommentsMessage(state.error ?: stringResource(R.string.comments_load_failed))
                        }
                    }
                }
                if (!state.isOffline) {
                    // Same circular orange action as the XML FAB, including disabled interaction.
                    Surface(
                        onClick = onAdd,
                        enabled = !state.isBusy,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 6.dp,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painterResource(R.drawable.baseline_add_white_18dp),
                                contentDescription = stringResource(R.string.new_comment),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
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
private fun CommentsMessage(message: String) {
    Surface(color = colorResource(android.R.color.white), modifier = Modifier.fillMaxWidth()) {
        Text(message, modifier = Modifier.padding(12.dp),
            fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp,
            fontStyle = FontStyle.Italic, textAlign = TextAlign.Center)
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
    Surface(
        color = colorResource(android.R.color.white),
        modifier = Modifier.fillMaxWidth().testTag("comment-row-${comment.id}")
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val metadataStyle = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = TextUnit.Unspecified,
                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                )
                Column(Modifier.weight(1f)) {
                    // Keep the space formerly occupied by the hidden author's TextView.
                    Text(if (canModify) "" else comment.userName.orEmpty(),
                        style = metadataStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
                    Text(comment.createdOnString.orEmpty(),
                        style = metadataStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (canModify) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = FontStyle.Italic)
                }
                if (canModify) {
                    val actionColors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent
                    )
                    IconButton(onClick = onEdit, enabled = enabled, colors = actionColors,
                        modifier = Modifier.size(48.dp)) {
                        Image(painterResource(R.drawable.ic_baseline_edit_32),
                            stringResource(R.string.edit_comment_description), Modifier.size(30.dp))
                    }
                    IconButton(onClick = onDelete, enabled = enabled, colors = actionColors,
                        modifier = Modifier.size(48.dp)) {
                        Image(painterResource(R.drawable.ic_baseline_delete_outline_36),
                            stringResource(R.string.delete_comment), Modifier.size(30.dp))
                    }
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
            Text(comment.text.orEmpty(), modifier = Modifier.padding(top = 8.dp),
                fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp,
                letterSpacing = 0.sp)
        }
    }
}
