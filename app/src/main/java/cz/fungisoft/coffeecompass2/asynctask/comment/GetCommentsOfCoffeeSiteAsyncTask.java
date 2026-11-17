package cz.fungisoft.coffeecompass2.asynctask.comment;

import android.util.Log;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;

import cz.fungisoft.coffeecompass2.activity.data.Result;
import cz.fungisoft.coffeecompass2.activity.interfaces.comments.CommentsAndStarsRESTInterface;
import cz.fungisoft.coffeecompass2.activity.interfaces.comments.CommentsLoadOperationListener;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.entity.Comment;
import cz.fungisoft.coffeecompass2.utils.RetrofitClientProvider;
import cz.fungisoft.coffeecompass2.utils.Utils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Loads comments for a coffee site using the existing REST interface.
 */
public class GetCommentsOfCoffeeSiteAsyncTask {

    static final String REQ_TAG = "GetCommentsOfCSAsynT";

    private final WeakReference<CommentsLoadOperationListener> resultListener;

    private final CoffeeSite coffeeSite;

    public GetCommentsOfCoffeeSiteAsyncTask(CommentsLoadOperationListener resultListener, CoffeeSite coffeeSite) {
        this.resultListener = new WeakReference<>(resultListener);
        this.coffeeSite = coffeeSite;
    }

    public void execute() {
        Log.d(REQ_TAG, "GetCommentsOfCoffeeSite REST request initiated");

        Retrofit retrofit = RetrofitClientProvider.getInstance().getRetrofit(CommentsAndStarsRESTInterface.GET_COMMENT_URL);

        CommentsAndStarsRESTInterface api = retrofit.create(CommentsAndStarsRESTInterface.class);

        Call<List<Comment>> call = api.getCommentsForCoffeeSite(this.coffeeSite.getId());

        call.enqueue(new Callback<List<Comment>>() {
            @Override
            public void onResponse(Call<List<Comment>> call, Response<List<Comment>> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        Log.i(REQ_TAG, "onResponse() success");
                        if (resultListener.get() != null) {
                            resultListener.get().onCommentsForCoffeeSiteLoaded(response.body(), coffeeSite);
                        }
                    } else {
                        Log.i(REQ_TAG, "Returned empty response for loading comments.");
                        Result.Error error = new Result.Error(new IOException("Error loading comments. Response empty."));
                        if (resultListener.get() != null) {
                            resultListener.get().onRESTCallError(error);
                        }
                    }
                } else {
                    try {
                        Log.e(REQ_TAG, "Error loading comments. HTTP " + response.code());
                        if (response.errorBody() == null) {
                            notifyLoadError(new IOException("Error loading comments. HTTP " + response.code()));
                            return;
                        }
                        String errorBody = response.errorBody().string();
                        if (resultListener.get() != null) {
                            resultListener.get().onRESTCallError(new Result.Error(Utils.getRestError(errorBody)));
                        }
                    } catch (IOException e) {
                        notifyLoadError(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Comment>> call, Throwable t) {
                notifyLoadError(t);
            }
        });

    }

    private void notifyLoadError(Throwable cause) {
        Log.e(REQ_TAG, "Error loading comments REST request.", cause);
        final CommentsLoadOperationListener listener = resultListener.get();
        if (listener != null) {
            listener.onRESTCallError(new Result.Error(new IOException("Error loading comments.", cause)));
        }
    }

}
