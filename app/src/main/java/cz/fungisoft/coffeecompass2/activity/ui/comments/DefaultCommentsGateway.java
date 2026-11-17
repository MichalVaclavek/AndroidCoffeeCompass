package cz.fungisoft.coffeecompass2.activity.ui.comments;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.Collections;
import java.util.List;

import cz.fungisoft.coffeecompass2.activity.data.Result;
import cz.fungisoft.coffeecompass2.activity.data.model.rest.comments.CommentAndStars;
import cz.fungisoft.coffeecompass2.activity.interfaces.comments.CommentDeleteOperationListener;
import cz.fungisoft.coffeecompass2.activity.interfaces.comments.CommentsLoadOperationListener;
import cz.fungisoft.coffeecompass2.activity.interfaces.comments.UsersCSRatingAndCommentSaveOperationListener;
import cz.fungisoft.coffeecompass2.activity.interfaces.comments.UsersCSRatingAndCommentUpdateOperationListener;
import cz.fungisoft.coffeecompass2.activity.interfaces.comments.UsersCSRatingLoadOperationListener;
import cz.fungisoft.coffeecompass2.activity.interfaces.login.UserAccountActionsProvider;
import cz.fungisoft.coffeecompass2.asynctask.coffeesite.GetNumberOfStarsAsyncTask;
import cz.fungisoft.coffeecompass2.asynctask.comment.DeleteCommentAsyncTask;
import cz.fungisoft.coffeecompass2.asynctask.comment.GetCommentsOfCoffeeSiteAsyncTask;
import cz.fungisoft.coffeecompass2.asynctask.comment.SaveCommentAndStarsAsyncTask;
import cz.fungisoft.coffeecompass2.asynctask.comment.UpdateCommentAndStarsAsyncTask;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.entity.Comment;
import cz.fungisoft.coffeecompass2.entity.repository.CommentRepository;

/** Adapts existing asynchronous operations without keeping an Activity reference. */
final class DefaultCommentsGateway implements CommentsGateway {
    private final CommentRepository repository;
    private final String loadErrorMessage;

    DefaultCommentsGateway(CommentRepository repository, String loadErrorMessage) {
        this.repository = repository;
        this.loadErrorMessage = loadErrorMessage;
    }

    @Override
    public LiveData<LoadResult> load(CoffeeSite site, boolean offline) {
        if (offline) {
            return Transformations.map(repository.getOfflineCommentsForCoffeeSite(site), rows ->
                    LoadResult.success(rows == null || rows.isEmpty()
                            ? Collections.emptyList() : rows.get(0).comments));
        }
        return new OnlineComments(site, loadErrorMessage);
    }

    // The LiveData retains the listener because the existing REST caller uses a WeakReference.
    private static final class OnlineComments extends MutableLiveData<LoadResult>
            implements CommentsLoadOperationListener {
        private final String loadErrorMessage;

        OnlineComments(CoffeeSite site, String loadErrorMessage) {
            this.loadErrorMessage = loadErrorMessage;
            new GetCommentsOfCoffeeSiteAsyncTask(this, site).execute();
        }

        @Override
        public void onCommentsForCoffeeSiteLoaded(List<Comment> comments, CoffeeSite site) {
            setValue(LoadResult.success(comments));
        }

        @Override
        public void onRESTCallError(Result.Error error) {
            // Keep technical details in the request log; show a localized operation-specific message.
            setValue(LoadResult.failure(new Result.Error(loadErrorMessage)));
        }
    }

    @Override
    public void loadRating(String siteId, String userId, Callback<Integer> callback) {
        new GetNumberOfStarsAsyncTask(userId, siteId, new UsersCSRatingLoadOperationListener() {
            @Override public void processNumberOfStarsForSiteAndUser(int stars) { callback.onSuccess(stars); }
            @Override public void processFailedNumberOfStarsForSiteAndUser(Result.Error error) { callback.onError(error); }
        }).execute();
    }

    @Override
    public void save(String siteId, UserAccountActionsProvider account, CommentAndStars draft,
                     Callback<List<Comment>> callback) {
        new SaveCommentAndStarsAsyncTask(siteId, account, new UsersCSRatingAndCommentSaveOperationListener() {
            @Override public void processSaveComments(List<Comment> comments) { callback.onSuccess(comments); }
            @Override public void processFailedCommentSave(Result.Error error) { callback.onError(error); }
        }, draft).execute();
    }

    @Override
    public void update(UserAccountActionsProvider account, Comment comment, Callback<Comment> callback) {
        new UpdateCommentAndStarsAsyncTask(account, new UsersCSRatingAndCommentUpdateOperationListener() {
            @Override public void processUpdatedComment(Comment updated) { callback.onSuccess(updated); }
            @Override public void processFailedCommentUpdate(Result.Error error) { callback.onError(error); }
        }, comment).execute();
    }

    @Override
    public void delete(UserAccountActionsProvider account, String commentId, Callback<Integer> callback) {
        new DeleteCommentAsyncTask(commentId, account, new CommentDeleteOperationListener() {
            @Override public void processNumberOfComments(int remaining) { callback.onSuccess(remaining); }
            @Override public void showRESTCallError(Result.Error error) { callback.onError(error); }
        }).execute();
    }
}
