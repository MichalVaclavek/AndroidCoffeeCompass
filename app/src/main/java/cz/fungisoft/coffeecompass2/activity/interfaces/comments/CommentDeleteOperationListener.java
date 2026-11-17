package cz.fungisoft.coffeecompass2.activity.interfaces.comments;

import cz.fungisoft.coffeecompass2.activity.data.Result;

/** Receives deletion results without depending on an Activity. */
public interface CommentDeleteOperationListener {
    void processNumberOfComments(int numberOfCommentsAfterDelete);
    void showRESTCallError(Result.Error error);
}
