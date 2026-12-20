package cz.fungisoft.coffeecompass2.activity.ui.comments

import android.view.WindowManager
import android.graphics.Bitmap

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.MutableLiveData
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry

import java.io.File
import java.io.FileOutputStream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

import cz.fungisoft.coffeecompass2.R
import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTheme
import cz.fungisoft.coffeecompass2.entity.Comment

/** Isolated rendering/interaction tests: no account, Room, preferences or server mutations. */
@RunWith(AndroidJUnit4::class)
class CommentsScreenTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun keepTestWindowAwake() {
        rule.runOnUiThread {
            rule.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        rule.waitUntil(5_000) { rule.activity.hasWindowFocus() }
    }

    @Test
    fun guestCanRequestAddAndNavigateBackButCannotEditOrDelete() {
        var added = false
        var back = false
        show(state(listOf(comment("1", "Anna"))), onAdd = { added = true }, onBack = { back = true })
        rule.onAllNodesWithContentDescription(text(R.string.edit_comment_description)).assertCountEquals(0)
        rule.onAllNodesWithContentDescription(text(R.string.delete_comment)).assertCountEquals(0)
        rule.onNodeWithContentDescription(text(R.string.new_comment)).performClick()
        rule.onNodeWithContentDescription(
            text(androidx.appcompat.R.string.abc_action_bar_up_description)).performClick()
        rule.runOnIdle { assertTrue(added); assertTrue(back) }
    }

    @Test
    fun onlyOwnCommentExposesActionsAndTheySendTheCorrectId() {
        var edited: String? = null
        var deleted: String? = null
        show(state(listOf(comment("own", "Anna"), comment("other", "Petr")), user = "Anna"),
            onEdit = { edited = it }, onDelete = { deleted = it })
        rule.onAllNodesWithContentDescription(text(R.string.edit_comment_description)).assertCountEquals(1)
        rule.onAllNodesWithContentDescription(text(R.string.delete_comment)).assertCountEquals(1)
        rule.onAllNodesWithContentDescription(text(R.string.comment_rating_accessibility, 4)).assertCountEquals(2)
        // Capture the initial state, before touch interactions can leave focus/ripple feedback.
        rule.waitForIdle()
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.waitForIdle(500, 5_000)
        val screenshot = checkNotNull(automation.takeScreenshot())
        try {
            FileOutputStream(File(rule.activity.getExternalFilesDir(null), "comments-compose.png")).use {
                assertTrue(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            screenshot.recycle()
        }
        rule.onNodeWithContentDescription(text(R.string.edit_comment_description)).performClick()
        rule.onNodeWithContentDescription(text(R.string.delete_comment)).performClick()
        rule.runOnIdle { assertEquals("own", edited); assertEquals("own", deleted) }
    }

    @Test
    fun offlineCommentsHaveNoWriteActionsEvenForOwner() {
        show(state(listOf(comment("own", "Anna")), user = "Anna", offline = true))
        rule.onNodeWithContentDescription(text(R.string.new_comment)).assertDoesNotExist()
        rule.onNodeWithContentDescription(text(R.string.edit_comment_description)).assertDoesNotExist()
        rule.onNodeWithContentDescription(text(R.string.delete_comment)).assertDoesNotExist()
        rule.onNodeWithText("Text own").assertIsDisplayed()
    }

    @Test
    fun loadingShowsProgressAndBlocksAdd() {
        show(state(emptyList(), status = CommentsUiState.Status.LOADING))
        rule.onNodeWithTag("comments-progress").assertIsDisplayed()
        rule.onNodeWithContentDescription(text(R.string.new_comment)).assertIsNotEnabled()
    }

    @Test
    fun mutationKeepsOwnActionsVisibleButDisabled() {
        show(CommentsUiState(CommentsUiState.Status.CONTENT, listOf(comment("own", "Anna")),
            false, "Anna", CommentsUiState.Operation.UPDATE, null))
        rule.onNodeWithContentDescription(text(R.string.edit_comment_description)).assertIsNotEnabled()
        rule.onNodeWithContentDescription(text(R.string.delete_comment)).assertIsNotEnabled()
        rule.onNodeWithTag("comments-progress").assertIsDisplayed()
    }

    @Test
    fun javaActivityBridgeObservesStateAcrossStopAndRemovesObserverOnClose() {
        val source = MutableLiveData(state(listOf(comment("1", "Anna"))))
        rule.runOnUiThread {
            CommentsComposeContent.install(rule.activity, source, "Site", {}, {}, {}, {})
        }
        rule.onNodeWithText("Text 1").assertIsDisplayed()
        rule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        rule.runOnUiThread { source.value = state(listOf(comment("1", "Anna", "Updated while stopped"))) }
        rule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        rule.onNodeWithText("Updated while stopped").assertIsDisplayed()
        rule.activityRule.scenario.close()
        assertFalse(source.hasObservers())
    }

    @Test
    fun emptyAndErrorStatesDisplayTheirOwnMessage() {
        val current = mutableStateOf(state(emptyList(), status = CommentsUiState.Status.EMPTY))
        rule.setContent {
            CoffeeCompassTheme { CommentsScreen(current.value, "Site", {}, {}, {}, {}) }
        }
        rule.onNodeWithText(text(R.string.no_comments_available)).assertIsDisplayed()
        rule.runOnIdle { current.value = state(emptyList(), status = CommentsUiState.Status.ERROR,
            error = text(R.string.comments_load_failed)) }
        rule.onNodeWithText(text(R.string.comments_load_failed)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.no_comments_available)).assertDoesNotExist()
    }

    @Test
    fun stateUpdatesReplaceRowsAfterSaveEditAndDelete() {
        val current = mutableStateOf(state(emptyList(), status = CommentsUiState.Status.EMPTY))
        rule.setContent {
            CoffeeCompassTheme { CommentsScreen(current.value, "Site", {}, {}, {}, {}) }
        }
        rule.runOnIdle { current.value = state(listOf(comment("saved", "Anna"))) }
        rule.onNodeWithText("Text saved").assertIsDisplayed()
        rule.runOnIdle { current.value = state(listOf(comment("saved", "Anna", "Edited"))) }
        rule.onNodeWithText("Edited").assertIsDisplayed()
        rule.onNodeWithText("Text saved").assertDoesNotExist()
        rule.runOnIdle { current.value = state(emptyList(), status = CommentsUiState.Status.EMPTY) }
        rule.onNodeWithTag("comment-row-saved").assertDoesNotExist()
        rule.onNodeWithText(text(R.string.no_comments_available)).assertIsDisplayed()
    }

    @Test
    fun cardsHaveEqualMarginsOnBothSidesOfTheList() {
        show(state(listOf(comment("1", "Anna"))))
        val list = rule.onNodeWithTag("comments-list").fetchSemanticsNode().boundsInRoot
        val row = rule.onNodeWithTag("comment-row-1").fetchSemanticsNode().boundsInRoot
        val margin = InstrumentationRegistry.getInstrumentation().targetContext.resources
            .getDimension(R.dimen.activity_horizontal_margin)
        assertEquals(margin, row.left - list.left, 1f)
        assertEquals(margin, list.right - row.right, 1f)
    }

    @Test
    fun largeTextAndLongCommentRemainScrollableAndLastActionsReachable() {
        var deleted: String? = null
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                CoffeeCompassTheme {
                    Box(Modifier.requiredSize(320.dp, 480.dp)) {
                        CommentsScreen(state(listOf(
                            comment("long", "Petr", text(R.string.preview_comment_long).repeat(8)),
                            comment("last", "Anna")), user = "Anna"), "Long site name", {}, {}, {},
                            onDelete = { deleted = it })
                    }
                }
            }
        }
        rule.onNodeWithTag("comments-list").performScrollToIndex(1)
            .performScrollToNode(hasText("Text last"))
        rule.onNodeWithText("Text last").assertIsDisplayed()
        rule.onNodeWithContentDescription(text(R.string.delete_comment)).assertIsDisplayed().performClick()
        rule.runOnIdle { assertEquals("last", deleted) }
    }

    private fun show(
        state: CommentsUiState,
        onAdd: () -> Unit = {},
        onBack: () -> Unit = {},
        onEdit: (String) -> Unit = {},
        onDelete: (String) -> Unit = {}
    ) {
        rule.setContent {
            // ComponentActivity's test theme is edge-to-edge; production BaseActivity owns these insets.
            Box(Modifier.background(colorResource(R.color.colorPrimaryDark))
                .windowInsetsPadding(WindowInsets.systemBars)) {
                CoffeeCompassTheme { CommentsScreen(state, "Site", onBack, onAdd, onEdit, onDelete) }
            }
        }
    }

    private fun state(
        comments: List<Comment>,
        user: String? = null,
        offline: Boolean = false,
        status: CommentsUiState.Status = CommentsUiState.Status.CONTENT,
        error: String? = null
    ) = CommentsUiState(status, comments, offline, user, CommentsUiState.Operation.NONE, error)

    private fun comment(id: String, user: String, text: String = "Text $id") =
        Comment(id, text, "13.12.2026 10:30", "site", user, "user", true, 4)

    private fun text(id: Int, vararg args: Any) = rule.activity.getString(id, *args)
}
