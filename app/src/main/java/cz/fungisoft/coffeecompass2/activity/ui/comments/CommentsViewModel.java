package cz.fungisoft.coffeecompass2.activity.ui.comments;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import cz.fungisoft.coffeecompass2.R;
import cz.fungisoft.coffeecompass2.activity.data.Result;
import cz.fungisoft.coffeecompass2.activity.data.model.rest.comments.CommentAndStars;
import cz.fungisoft.coffeecompass2.activity.interfaces.login.UserAccountActionsProvider;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.entity.Comment;
import cz.fungisoft.coffeecompass2.entity.repository.CoffeeSiteDatabase;
import cz.fungisoft.coffeecompass2.entity.repository.CommentRepository;

/** Owns loading, permissions and comment operations independently of the rendering technology. */
public class CommentsViewModel extends ViewModel {
    private final CommentsGateway gateway;
    private final MediatorLiveData<CommentsUiState> state = new MediatorLiveData<>();
    private final MutableLiveData<CommentsUiEvent> events = new MutableLiveData<>();
    private LiveData<CommentsGateway.LoadResult> loadSource;
    private CoffeeSite site;
    private boolean offline;
    private String userName;
    private List<Comment> comments = Collections.emptyList();
    private CommentsUiState.Status status = CommentsUiState.Status.LOADING;
    private CommentsUiState.Operation operation = CommentsUiState.Operation.NONE;
    private String error;
    private long actionVersion;
    private long loadVersion;
    private boolean cleared;

    public CommentsViewModel(@NonNull CommentsGateway gateway) {
        this.gateway = gateway;
        publish();
    }

    /** Production factory; the injectable constructor lets unit tests use deterministic data. */
    public static ViewModelProvider.Factory factory(@NonNull Application application) {
        return new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (!modelClass.isAssignableFrom(CommentsViewModel.class)) {
                    throw new IllegalArgumentException("Unsupported ViewModel: " + modelClass);
                }
                CommentRepository repository = CommentRepository.getInstance(
                        CoffeeSiteDatabase.getDatabase(application.getApplicationContext()));
                return modelClass.cast(new CommentsViewModel(new DefaultCommentsGateway(repository,
                        application.getString(R.string.comments_load_failed))));
            }
        };
    }

    public LiveData<CommentsUiState> getState() { return state; }
    public LiveData<CommentsUiEvent> getEvents() { return events; }

    /** Recreating the Activity does not restart an already initialized request. */
    public void initialize(@NonNull CoffeeSite coffeeSite, boolean offlineMode) {
        if (site != null && Objects.equals(site.getId(), coffeeSite.getId()) && offline == offlineMode) {
            return;
        }
        actionVersion++;
        events.setValue(null);
        operation = CommentsUiState.Operation.NONE;
        comments = Collections.emptyList();
        site = coffeeSite;
        offline = offlineMode;
        reload();
    }

    public void setUserName(@Nullable String name) {
        if (!Objects.equals(userName, name)) {
            userName = name;
            actionVersion++;
            operation = CommentsUiState.Operation.NONE;
            events.setValue(null);
            publish();
        }
    }

    public void reload() {
        if (site == null || cleared) { return; }
        detachLoad();
        final long request = loadVersion;
        status = CommentsUiState.Status.LOADING;
        error = null;
        publish();
        loadSource = gateway.load(site, offline);
        state.addSource(loadSource, result -> {
            if (cleared || request != loadVersion || result == null) { return; }
            if (result.getError() != null) {
                status = CommentsUiState.Status.ERROR;
                fail(result.getError());
            } else {
                acceptComments(result.getComments() == null ? Collections.emptyList() : result.getComments());
            }
        });
    }

    public void requestEditor(@Nullable String commentId, @Nullable UserAccountActionsProvider account,
                              boolean connected) {
        if (!authorize(account) || current().isBusy()) { return; }
        final Comment selected = find(commentId);
        if (commentId != null && (selected == null || !current().canModify(selected))) { return; }
        final String text = selected == null ? "" : selected.getText();
        final long request = ++actionVersion;
        error = null;
        if (!connected) {
            emit(new CommentsUiEvent(CommentsUiEvent.Type.EDITOR, 0, text, commentId, null));
            return;
        }
        operation = CommentsUiState.Operation.RATING;
        publish();
        gateway.loadRating(site.getId(), account.getLoggedInUser().getUserId(), new CommentsGateway.Callback<Integer>() {
            @Override public void onSuccess(Integer stars) { openEditor(stars, null); }
            @Override public void onError(Result.Error failure) { openEditor(0, failure.getDetail()); }

            private void openEditor(int stars, @Nullable String failure) {
                if (!active(request)) { return; }
                operation = CommentsUiState.Operation.NONE;
                error = failure;
                publish();
                // Preserve the existing fallback: rating failure still opens an editable dialog.
                emit(new CommentsUiEvent(CommentsUiEvent.Type.EDITOR, stars, text, commentId, failure));
            }
        });
    }

    public void requestDelete(@NonNull String commentId, @Nullable UserAccountActionsProvider account) {
        if (!authorize(account) || current().isBusy()) { return; }
        final Comment selected = find(commentId);
        if (selected != null && current().canModify(selected)) {
            emit(new CommentsUiEvent(CommentsUiEvent.Type.CONFIRM_DELETE, 0, "", commentId, null));
        }
    }

    public void submit(@Nullable String commentId, @NonNull CommentAndStars draft,
                       @Nullable UserAccountActionsProvider account, boolean connected) {
        if (!authorize(account) || current().isBusy() || !requireConnection(connected)) { return; }
        final Comment selected = find(commentId);
        if (commentId != null && (selected == null || !current().canModify(selected))) { return; }
        final long request = ++actionVersion;
        error = null;
        if (selected == null) {
            operation = CommentsUiState.Operation.SAVE;
            publish();
            gateway.save(site.getId(), account, draft, new CommentsGateway.Callback<List<Comment>>() {
                @Override public void onSuccess(List<Comment> result) {
                    if (!active(request)) { return; }
                    detachLoad();
                    operation = CommentsUiState.Operation.NONE;
                    acceptComments(result);
                }
                @Override public void onError(Result.Error failure) { failAction(request, failure); }
            });
        } else {
            operation = CommentsUiState.Operation.UPDATE;
            publish();
            // Never mutate the displayed entity before the server confirms success.
            Comment update = new Comment(selected.getId(), draft.getComment(), selected.getCreatedOnString(),
                    selected.getCoffeeSiteID(), selected.getUserName(), selected.getUserId(),
                    selected.isCanBeDeleted(), draft.getStars().getNumOfStars());
            gateway.update(account, update, new CommentsGateway.Callback<Comment>() {
                @Override public void onSuccess(Comment result) {
                    if (!active(request)) { return; }
                    detachLoad();
                    List<Comment> updated = new ArrayList<>(comments);
                    for (int i = 0; i < updated.size(); i++) {
                        if (Objects.equals(updated.get(i).getId(), result.getId())) {
                            updated.set(i, result);
                            break;
                        }
                    }
                    operation = CommentsUiState.Operation.NONE;
                    acceptComments(updated);
                }
                @Override public void onError(Result.Error failure) { failAction(request, failure); }
            });
        }
    }

    public void delete(@Nullable String commentId, @Nullable UserAccountActionsProvider account, boolean connected) {
        if (!authorize(account) || current().isBusy() || !requireConnection(connected)) { return; }
        Comment selected = find(commentId);
        if (selected == null || !current().canModify(selected)) { return; }
        final long request = ++actionVersion;
        operation = CommentsUiState.Operation.DELETE;
        error = null;
        publish();
        gateway.delete(account, commentId, new CommentsGateway.Callback<Integer>() {
            @Override public void onSuccess(Integer remaining) {
                if (!active(request)) { return; }
                operation = CommentsUiState.Operation.NONE;
                if (remaining == 0) {
                    detachLoad();
                    acceptComments(Collections.emptyList());
                } else {
                    reload();
                }
            }
            @Override public void onError(Result.Error failure) { failAction(request, failure); }
        });
    }

    private boolean authorize(@Nullable UserAccountActionsProvider account) {
        if (site == null || cleared || offline) { return false; }
        if (!current().isLoggedIn() || account == null || account.getLoggedInUser() == null
                || !Objects.equals(userName, account.getLoggedInUser().getUserName())) {
            emit(new CommentsUiEvent(CommentsUiEvent.Type.LOGIN_REQUIRED, 0, "", null, null));
            return false;
        }
        return true;
    }

    private boolean requireConnection(boolean connected) {
        if (!connected) {
            emit(new CommentsUiEvent(CommentsUiEvent.Type.NO_INTERNET, 0, "", null, null));
        }
        return connected;
    }

    @Nullable
    private Comment find(@Nullable String id) {
        if (id == null) { return null; }
        for (Comment comment : comments) {
            if (Objects.equals(id, comment.getId())) { return comment; }
        }
        return null;
    }

    private void acceptComments(List<Comment> result) {
        comments = new ArrayList<>(result);
        site.setComments(new ArrayList<>(comments));
        status = comments.isEmpty() ? CommentsUiState.Status.EMPTY : CommentsUiState.Status.CONTENT;
        error = null;
        publish();
    }

    private void failAction(long request, Result.Error failure) {
        if (!active(request)) { return; }
        operation = CommentsUiState.Operation.NONE;
        fail(failure);
    }

    private void fail(Result.Error failure) {
        error = failure.getDetail();
        publish();
        emit(new CommentsUiEvent(CommentsUiEvent.Type.ERROR, 0, "", null, error));
    }

    private boolean active(long request) { return !cleared && request == actionVersion; }
    private CommentsUiState current() { return state.getValue(); }
    private void emit(CommentsUiEvent event) { events.setValue(event); }

    private void publish() {
        state.setValue(new CommentsUiState(status, comments, offline, userName, operation, error));
    }

    private void detachLoad() {
        loadVersion++;
        if (loadSource != null) {
            state.removeSource(loadSource);
            loadSource = null;
        }
    }

    @Override
    protected void onCleared() {
        cleared = true;
        actionVersion++;
        detachLoad();
        super.onCleared();
    }
}
