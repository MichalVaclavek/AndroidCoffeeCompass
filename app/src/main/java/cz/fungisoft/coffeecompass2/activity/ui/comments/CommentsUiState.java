package cz.fungisoft.coffeecompass2.activity.ui.comments;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import cz.fungisoft.coffeecompass2.entity.Comment;

/** Screen snapshot consumed by both the current RecyclerView and a future Compose screen. */
public final class CommentsUiState {
    public enum Status { LOADING, CONTENT, EMPTY, ERROR }
    public enum Operation { NONE, RATING, SAVE, UPDATE, DELETE }

    private final Status status;
    private final List<Comment> comments;
    private final boolean offline;
    @Nullable private final String userName;
    private final Operation operation;
    @Nullable private final String error;

    CommentsUiState(Status status, List<Comment> comments, boolean offline, @Nullable String userName,
                    Operation operation, @Nullable String error) {
        this.status = status;
        this.comments = Collections.unmodifiableList(new ArrayList<>(comments));
        this.offline = offline;
        this.userName = userName;
        this.operation = operation;
        this.error = error;
    }

    public Status getStatus() { return status; }
    @NonNull public List<Comment> getComments() { return comments; }
    public boolean isOffline() { return offline; }
    public boolean isLoggedIn() { return userName != null; }
    public Operation getOperation() { return operation; }
    @Nullable public String getError() { return error; }
    public boolean isBusy() { return status == Status.LOADING || operation != Operation.NONE; }
    public boolean canCreateComment() { return !offline && isLoggedIn(); }

    /** Preserves ownership by user name, as used by the existing screen. */
    public boolean canModify(@NonNull Comment comment) {
        return canCreateComment() && !comment.getId().isEmpty()
                && Objects.equals(userName, comment.getUserName());
    }
}
