package cz.fungisoft.coffeecompass2.activity.ui.comments;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import java.util.List;

import cz.fungisoft.coffeecompass2.activity.data.Result;
import cz.fungisoft.coffeecompass2.activity.data.model.rest.comments.CommentAndStars;
import cz.fungisoft.coffeecompass2.activity.interfaces.login.UserAccountActionsProvider;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.entity.Comment;

/** Data boundary for the screen; production delegates to the existing Room and REST code. */
public interface CommentsGateway {
    LiveData<LoadResult> load(CoffeeSite site, boolean offline);
    void loadRating(String siteId, String userId, Callback<Integer> callback);
    void save(String siteId, UserAccountActionsProvider account, CommentAndStars draft,
              Callback<List<Comment>> callback);
    void update(UserAccountActionsProvider account, Comment comment, Callback<Comment> callback);
    void delete(UserAccountActionsProvider account, String commentId, Callback<Integer> callback);

    interface Callback<T> {
        void onSuccess(T value);
        void onError(Result.Error error);
    }

    /** A completed load. Loading itself belongs to the ViewModel's screen state. */
    final class LoadResult {
        @Nullable private final List<Comment> comments;
        @Nullable private final Result.Error error;

        private LoadResult(@Nullable List<Comment> comments, @Nullable Result.Error error) {
            this.comments = comments;
            this.error = error;
        }

        public static LoadResult success(@NonNull List<Comment> comments) {
            return new LoadResult(comments, null);
        }

        public static LoadResult failure(@NonNull Result.Error error) {
            return new LoadResult(null, error);
        }

        @Nullable public List<Comment> getComments() { return comments; }
        @Nullable public Result.Error getError() { return error; }
    }
}
