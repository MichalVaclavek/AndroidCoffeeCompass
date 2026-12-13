package cz.fungisoft.coffeecompass2.activity.ui.comments

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview

import cz.fungisoft.coffeecompass2.R
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTheme
import cz.fungisoft.coffeecompass2.entity.Comment

@Preview(name = "Comments - owner and guest", widthDp = 360, heightDp = 640, locale = "cs")
@Preview(name = "Comments - large Czech text", widthDp = 320, heightDp = 640,
    fontScale = 1.5f, locale = "cs")
@Composable
private fun CommentsContentPreview() {
    val comments = listOf(
        Comment("1", stringResource(R.string.preview_comment_long), "13.12.2026 10:30",
            "site", "Anna", "1", true, 4),
        Comment("2", stringResource(R.string.preview_comment_short), "12.12.2026 11:00",
            "site", "Petr", "2", false, 2)
    )
    PreviewScreen(CommentsUiState(CommentsUiState.Status.CONTENT, comments, false, "Anna",
        CommentsUiState.Operation.NONE, null))
}

@Preview(name = "Comments - empty guest", widthDp = 360, heightDp = 640, locale = "cs")
@Composable
private fun CommentsEmptyPreview() {
    PreviewScreen(CommentsUiState(CommentsUiState.Status.EMPTY, emptyList(), false, null,
        CommentsUiState.Operation.NONE, null))
}

@Preview(name = "Comments - loading", widthDp = 360, heightDp = 640, locale = "cs")
@Composable
private fun CommentsLoadingPreview() {
    PreviewScreen(CommentsUiState(CommentsUiState.Status.LOADING, emptyList(), false, null,
        CommentsUiState.Operation.NONE, null))
}

@Preview(name = "Comments - offline", widthDp = 360, heightDp = 640, locale = "cs")
@Composable
private fun CommentsOfflinePreview() {
    PreviewScreen(CommentsUiState(CommentsUiState.Status.CONTENT,
        listOf(Comment("1", stringResource(R.string.preview_comment_short), "13.12.2026 10:30",
            "site", "Anna", "1", true, 4)), true, "Anna", CommentsUiState.Operation.NONE, null))
}

@Preview(name = "Comments - load error", widthDp = 360, heightDp = 640, locale = "cs")
@Composable
private fun CommentsErrorPreview() {
    PreviewScreen(CommentsUiState(CommentsUiState.Status.ERROR, emptyList(), false, null,
        CommentsUiState.Operation.NONE, stringResource(R.string.comments_load_failed)))
}

@Composable
private fun PreviewScreen(state: CommentsUiState) {
    CoffeeCompassTheme {
        CommentsScreen(state, stringResource(R.string.preview_comments_site), {}, {}, {}, {})
    }
}
