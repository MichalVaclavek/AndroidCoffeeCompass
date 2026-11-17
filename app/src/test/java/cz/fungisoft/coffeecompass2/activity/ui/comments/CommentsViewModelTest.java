package cz.fungisoft.coffeecompass2.activity.ui.comments;

import static org.junit.Assert.*;

import android.annotation.SuppressLint;

import androidx.arch.core.executor.ArchTaskExecutor;
import androidx.arch.core.executor.TaskExecutor;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cz.fungisoft.coffeecompass2.activity.data.Result;
import cz.fungisoft.coffeecompass2.activity.data.model.LoggedInUser;
import cz.fungisoft.coffeecompass2.activity.data.model.rest.comments.CommentAndStars;
import cz.fungisoft.coffeecompass2.activity.data.model.rest.user.JwtUserToken;
import cz.fungisoft.coffeecompass2.activity.interfaces.login.UserAccountActionsProvider;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.entity.Comment;

/** Exercises screen transitions with controlled asynchronous completions and no server/Room writes. */
@SuppressLint("RestrictedApi") // Test-only synchronous executor, reset after every test.
public class CommentsViewModelTest {
    private final FakeGateway gateway = new FakeGateway();
    private final Observer<CommentsUiState> observer = value -> {};
    private final CoffeeSite site = new CoffeeSite("site", "Test", 0);
    private final FakeAccount account = new FakeAccount();
    private CommentsViewModel model;

    @Before
    public void setUp() {
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            @Override public void executeOnDiskIO(Runnable runnable) { runnable.run(); }
            @Override public void postToMainThread(Runnable runnable) { runnable.run(); }
            @Override public boolean isMainThread() { return true; }
        });
        model = new CommentsViewModel(gateway);
        model.getState().observeForever(observer);
    }

    @After
    public void tearDown() {
        model.getState().removeObserver(observer);
        model.onCleared();
        ArchTaskExecutor.getInstance().setDelegate(null);
    }

    @Test
    public void loadingThenContentAndReinitializationDoesNotRepeatRequest() {
        model.initialize(site, false);
        assertEquals(CommentsUiState.Status.LOADING, state().getStatus());
        assertTrue(state().isBusy());
        gateway.complete(List.of(comment("1", "owner")));
        assertEquals(CommentsUiState.Status.CONTENT, state().getStatus());
        assertFalse(state().isBusy());
        model.initialize(new CoffeeSite("site", "Recreated", 0), false);
        assertEquals(1, gateway.loads.size());
        assertEquals(1, state().getComments().size());
    }

    @Test
    public void emptyResultAndLoadFailureAreDifferentStates() {
        model.initialize(site, false);
        gateway.complete(Collections.emptyList());
        assertEquals(CommentsUiState.Status.EMPTY, state().getStatus());
        model.reload();
        gateway.loads.get(1).setValue(CommentsGateway.LoadResult.failure(new Result.Error("offline")));
        assertEquals(CommentsUiState.Status.ERROR, state().getStatus());
        assertEquals("offline", state().getError());
        assertFalse(state().isBusy());
        assertEquals(CommentsUiEvent.Type.ERROR, event().getType());
    }

    @Test
    public void failedRefreshKeepsPreviousCommentsAndStopsLoading() {
        loadOwnComment();
        model.reload();
        assertEquals(1, state().getComments().size());
        gateway.loads.get(1).setValue(CommentsGateway.LoadResult.failure(new Result.Error("failed")));
        assertEquals(1, state().getComments().size());
        assertFalse(state().isBusy());
        model.reload();
        gateway.complete(Collections.emptyList());
        assertEquals(CommentsUiState.Status.EMPTY, state().getStatus());
        assertNull(state().getError());
    }

    @Test
    public void supersededLoadCannotOverwriteNewerResult() {
        model.initialize(site, false);
        MutableLiveData<CommentsGateway.LoadResult> oldLoad = gateway.loads.get(0);
        model.reload();
        gateway.complete(List.of(comment("new", "owner")));
        oldLoad.setValue(CommentsGateway.LoadResult.success(List.of(comment("old", "owner"))));
        assertEquals("new", state().getComments().get(0).getId());
    }

    @Test
    public void permissionsChangeWhenUserLogsInAndOut() {
        model.initialize(site, false);
        Comment own = comment("1", "owner");
        Comment other = comment("2", "someone-else");
        gateway.complete(List.of(own, other));
        assertFalse(state().canCreateComment());
        assertFalse(state().canModify(own));
        model.requestEditor(null, null, true);
        assertEquals(CommentsUiEvent.Type.LOGIN_REQUIRED, event().getType());
        model.setUserName("owner");
        assertTrue(state().canCreateComment());
        assertTrue(state().canModify(own));
        assertFalse(state().canModify(other));
        model.setUserName(null);
        assertFalse(state().canModify(own));
    }

    @Test
    public void offlineSourceStaysObservableButAllMutationsAreBlocked() {
        model.initialize(site, true);
        model.setUserName("owner");
        gateway.complete(Collections.emptyList());
        gateway.complete(List.of(comment("1", "owner")));
        assertTrue(gateway.lastOffline);
        assertEquals(CommentsUiState.Status.CONTENT, state().getStatus());
        assertFalse(state().canCreateComment());
        assertFalse(state().canModify(state().getComments().get(0)));
        model.submit(null, draft("new"), account, true);
        model.delete("1", account, true);
        assertEquals(0, gateway.saves);
        assertEquals(0, gateway.deletes);
    }

    @Test
    public void ratingFailureStillOpensEditorAndEffectIsConsumedOnce() {
        loadOwnComment();
        model.requestEditor("1", account, true);
        assertEquals(CommentsUiState.Operation.RATING, state().getOperation());
        gateway.rating.onError(new Result.Error("rating unavailable"));
        assertFalse(state().isBusy());
        assertEquals(CommentsUiEvent.Type.EDITOR, event().getType());
        assertEquals(0, event().getStars());
        assertEquals("original", event().getText());
        assertEquals("1", event().getCommentId());
        assertEquals("rating unavailable", event().getError());
        assertTrue(event().consume());
        assertFalse(event().consume());
    }

    @Test
    public void ratingSuccessSuppliesExistingEditorAndSurvivesReinitialization() {
        loadOwnComment();
        model.requestEditor("1", account, true);
        model.initialize(site, false);
        gateway.rating.onSuccess(4);
        assertEquals(4, event().getStars());
        assertEquals("original", event().getText());
        assertFalse(state().isBusy());
        assertEquals(1, gateway.loads.size());
    }

    @Test
    public void savePublishesServerListAndPreventsDuplicateSubmission() {
        model.initialize(site, false);
        model.setUserName("owner");
        gateway.complete(Collections.emptyList());
        model.submit(null, draft("new"), account, true);
        model.submit(null, draft("duplicate"), account, true);
        assertEquals(1, gateway.saves);
        assertTrue(state().isBusy());
        gateway.save.onSuccess(List.of(comment("saved", "owner")));
        assertFalse(state().isBusy());
        assertEquals("saved", state().getComments().get(0).getId());
        assertEquals("saved", site.getComments().get(0).getId());
        // A late result from the initial request must not restore its old list.
        gateway.complete(Collections.emptyList());
        assertEquals(1, state().getComments().size());
    }

    @Test
    public void failedUpdateDoesNotMutateDisplayedComment() {
        loadOwnComment();
        Comment original = state().getComments().get(0);
        model.submit("1", draft("edited"), account, true);
        assertNotSame(original, gateway.updated);
        assertEquals("original", original.getText());
        gateway.update.onError(new Result.Error("update failed"));
        assertEquals("original", state().getComments().get(0).getText());
        assertFalse(state().isBusy());
        assertEquals("update failed", state().getError());
    }

    @Test
    public void successfulUpdateReplacesOnlyMatchingRow() {
        loadOwnComment();
        Comment other = comment("2", "someone-else");
        gateway.complete(List.of(state().getComments().get(0), other));
        model.submit("1", draft("edited"), account, true);
        gateway.update.onSuccess(gateway.updated);
        assertEquals("edited", state().getComments().get(0).getText());
        assertEquals(5, state().getComments().get(0).getStarsFromUser());
        assertSame(other, state().getComments().get(1));
        assertFalse(state().isBusy());
    }

    @Test
    public void failedSaveKeepsEmptyStateAndAllowsRetry() {
        model.initialize(site, false);
        model.setUserName("owner");
        gateway.complete(Collections.emptyList());
        model.submit(null, draft("new"), account, true);
        gateway.save.onError(new Result.Error("save failed"));
        assertEquals(CommentsUiState.Status.EMPTY, state().getStatus());
        assertFalse(state().isBusy());
        assertEquals("save failed", state().getError());
        model.submit(null, draft("retry"), account, true);
        assertEquals(2, gateway.saves);
        gateway.save.onSuccess(List.of(comment("saved", "owner")));
        assertNull(state().getError());
    }

    @Test
    public void temporaryConnectionFailureStillAllowsOpeningExistingEditor() {
        loadOwnComment();
        model.requestEditor("1", account, false);
        assertNull(gateway.rating);
        assertEquals(CommentsUiEvent.Type.EDITOR, event().getType());
        assertEquals("original", event().getText());
        assertFalse(state().isBusy());
    }

    @Test
    public void clearedViewModelIgnoresLateCallbacks() {
        loadOwnComment();
        model.submit("1", draft("edited"), account, true);
        model.onCleared();
        gateway.update.onSuccess(gateway.updated);
        assertEquals("original", state().getComments().get(0).getText());
        assertNull(event());
    }

    @Test
    public void deletingLastCommentPublishesEmptyWithoutAnotherRequest() {
        loadOwnComment();
        model.requestDelete("1", account);
        assertEquals(CommentsUiEvent.Type.CONFIRM_DELETE, event().getType());
        model.delete("1", account, true);
        gateway.delete.onSuccess(0);
        assertEquals(CommentsUiState.Status.EMPTY, state().getStatus());
        assertTrue(site.getComments().isEmpty());
        assertEquals(1, gateway.loads.size());
        assertFalse(state().isBusy());
    }

    @Test
    public void deletingWithRemainingCommentsReloadsServerList() {
        loadOwnComment();
        model.delete("1", account, true);
        gateway.delete.onSuccess(2);
        assertEquals(2, gateway.loads.size());
        assertTrue(state().isBusy());
        gateway.complete(List.of(comment("2", "someone-else")));
        assertEquals("2", state().getComments().get(0).getId());
        assertFalse(state().isBusy());
    }

    @Test
    public void failedDeleteKeepsListAndReleasesProgress() {
        loadOwnComment();
        model.delete("1", account, true);
        gateway.delete.onError(new Result.Error("delete failed"));
        assertEquals(1, state().getComments().size());
        assertFalse(state().isBusy());
        assertEquals("delete failed", state().getError());
    }

    @Test
    public void disconnectedWritesAndOtherUsersCommentsNeverReachGateway() {
        loadOwnComment();
        model.submit("1", draft("edited"), account, false);
        assertEquals(CommentsUiEvent.Type.NO_INTERNET, event().getType());
        assertNull(gateway.update);
        model.delete("1", account, false);
        assertEquals(0, gateway.deletes);
        model.setUserName("someone-else");
        model.submit("1", draft("edited"), new FakeAccount("someone-else"), true);
        assertNull(gateway.update);
    }

    @Test
    public void changingSessionDiscardsLateRatingAndMutationCallbacks() {
        loadOwnComment();
        model.requestEditor("1", account, true);
        model.setUserName(null);
        gateway.rating.onSuccess(5);
        assertNull(event());
        assertFalse(state().isBusy());
        model.setUserName("owner");
        model.submit("1", draft("edited"), account, true);
        model.setUserName(null);
        gateway.update.onSuccess(gateway.updated);
        assertEquals("original", state().getComments().get(0).getText());
    }

    private void loadOwnComment() {
        model.initialize(site, false);
        model.setUserName("owner");
        gateway.complete(List.of(comment("1", "owner")));
    }

    private CommentsUiState state() { return model.getState().getValue(); }
    private CommentsUiEvent event() { return model.getEvents().getValue(); }

    private static Comment comment(String id, String userName) {
        return new Comment(id, "original", "01.01.2026", "site", userName, "user", true, 3);
    }

    private static CommentAndStars draft(String text) {
        return new CommentAndStars(new CommentAndStars.Stars(5), text);
    }

    private static final class FakeGateway implements CommentsGateway {
        final List<MutableLiveData<LoadResult>> loads = new ArrayList<>();
        boolean lastOffline;
        int saves;
        int deletes;
        Callback<Integer> rating;
        Callback<List<Comment>> save;
        Callback<Comment> update;
        Callback<Integer> delete;
        Comment updated;

        @Override public LiveData<LoadResult> load(CoffeeSite site, boolean offline) {
            lastOffline = offline;
            MutableLiveData<LoadResult> result = new MutableLiveData<>();
            loads.add(result);
            return result;
        }
        void complete(List<Comment> comments) { loads.get(loads.size() - 1).setValue(LoadResult.success(comments)); }
        @Override public void loadRating(String siteId, String userId, Callback<Integer> callback) { rating = callback; }
        @Override public void save(String siteId, UserAccountActionsProvider account, CommentAndStars draft,
                                   Callback<List<Comment>> callback) { saves++; save = callback; }
        @Override public void update(UserAccountActionsProvider account, Comment comment, Callback<Comment> callback) {
            updated = comment;
            update = callback;
        }
        @Override public void delete(UserAccountActionsProvider account, String id, Callback<Integer> callback) {
            deletes++;
            delete = callback;
        }
    }

    private static final class FakeAccount implements UserAccountActionsProvider {
        private final LoggedInUser user = new LoggedInUser();
        FakeAccount() { this("owner"); }
        FakeAccount(String name) { user.setUserName(name); user.setUserId("user"); }
        @Override public LoggedInUser getLoggedInUser() { return user; }
        @Override public void evaluateLoginResult(Result result) {}
        @Override public void evaluateRegisterResult(Result result) {}
        @Override public void evaluateLogoutResult(Result result) {}
        @Override public void clearLoggedInUser() {}
        @Override public void evaluateDeleteResult(Result result) {}
        @Override public String getAccessToken() { return ""; }
        @Override public String getAccessTokenType() { return ""; }
        @Override public boolean isAccessTokenExpired() { return false; }
        @Override public String getRefreshToken() { return ""; }
        @Override public JwtUserToken refreshTokenSync() { return null; }
    }
}
