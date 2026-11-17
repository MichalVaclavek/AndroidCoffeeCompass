package cz.fungisoft.coffeecompass2.activity.ui.comments;

import androidx.annotation.Nullable;

/** A one-time UI effect, retained until a started Activity consumes it. */
public final class CommentsUiEvent {
    public enum Type { EDITOR, CONFIRM_DELETE, LOGIN_REQUIRED, NO_INTERNET, ERROR }

    private final Type type;
    private final int stars;
    private final String text;
    @Nullable private final String commentId;
    @Nullable private final String error;
    private boolean consumed;

    CommentsUiEvent(Type type, int stars, String text, @Nullable String commentId, @Nullable String error) {
        this.type = type;
        this.stars = stars;
        this.text = text;
        this.commentId = commentId;
        this.error = error;
    }

    public Type getType() { return type; }
    public int getStars() { return stars; }
    public String getText() { return text; }
    @Nullable public String getCommentId() { return commentId; }
    @Nullable public String getError() { return error; }

    public boolean consume() {
        if (consumed) { return false; }
        consumed = true;
        return true;
    }
}
