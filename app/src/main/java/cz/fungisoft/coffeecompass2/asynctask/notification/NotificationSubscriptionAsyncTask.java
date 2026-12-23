package cz.fungisoft.coffeecompass2.asynctask.notification;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.Locale;

import cz.fungisoft.coffeecompass2.activity.data.Result;
import cz.fungisoft.coffeecompass2.activity.data.model.rest.notification.NotificationSubscription;
import cz.fungisoft.coffeecompass2.activity.interfaces.login.UserAccountActionsProvider;
import cz.fungisoft.coffeecompass2.activity.interfaces.notification.NotificationSubscriptionRESTInterface;
import cz.fungisoft.coffeecompass2.activity.ui.notification.NotificationSubscriptionCallListener;
import cz.fungisoft.coffeecompass2.activity.ui.notification.NotificationSubscriptionRequestResult;
import cz.fungisoft.coffeecompass2.activity.data.model.rest.user.TokenAuthenticator;
import cz.fungisoft.coffeecompass2.utils.RetrofitClientProvider;
import cz.fungisoft.coffeecompass2.utils.Utils;
import okhttp3.Interceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * AsyncTask to call REST methods/interface performing notification subscription.
 * If user is not null, then it calls Secured API otherwise public API.
 */
public class NotificationSubscriptionAsyncTask implements Callback<String> {

    private static final String REQ_TAG = "NotifSubscriptionAsyncT";

    private final NotificationSubscription notificationSubscription;

    private final UserAccountActionsProvider userAccountService;

    /**
     * Usually activity, which started this Async. task, capable to process result of API call
     */
    private final NotificationSubscriptionCallListener subscriptionActivity;

    public NotificationSubscriptionAsyncTask(
            @NonNull final NotificationSubscription notificationSubscription,
            @Nullable final UserAccountActionsProvider userAccountService,
            @NonNull final NotificationSubscriptionCallListener subscriptionActivity) {
        this.notificationSubscription = notificationSubscription;
        this.subscriptionActivity = subscriptionActivity;
        this.userAccountService = userAccountService;
    }

    public void execute() {
        if (userAccountService == null) {
            Log.e(REQ_TAG, "User account service is not connected");
            fail(new Result.Error("User account service unavailable"));
            return;
        }

        try {
            final NotificationSubscriptionRESTInterface api = getRetrofit()
                    .create(NotificationSubscriptionRESTInterface.class);
            api.notificationSubscribe(notificationSubscription).enqueue(this);
        } catch (RuntimeException e) {
            Log.e(REQ_TAG, "Cannot start notification subscription request", e);
            fail(new Result.Error(e));
        }
    }

    private Retrofit getRetrofit() {
        final RetrofitClientProvider provider = RetrofitClientProvider.getInstance();
        if (userAccountService.getLoggedInUser() == null) {
            return provider.getRetrofit(NotificationSubscriptionRESTInterface.NOTIFICATION_SUBSCRIBE_PUBLIC_URL);
        }

        final Interceptor authorization = chain -> chain.proceed(chain.request().newBuilder()
                .header("Authorization", userAccountService.getAccessTokenType() + " " + userAccountService.getAccessToken())
                .build());
        return provider.getRetrofitWithAuth(NotificationSubscriptionRESTInterface.NOTIFICATION_SUBSCRIBE_URL,
                authorization, new TokenAuthenticator(userAccountService));
    }

    @Override
    public void onResponse(@NonNull final Call<String> call, @NonNull final Response<String> response) {
        if (response.isSuccessful()) {
            final String body = response.body();
            if (body != null && body.toLowerCase(Locale.ROOT).contains("accepted")) {
                subscriptionActivity.onNotificationSubscriptionSuccess(new NotificationSubscriptionRequestResult(true));
            } else {
                fail(new Result.Error("Missing subscription confirmation"));
            }
            return;
        }

        try {
            fail(new Result.Error(Utils.getRestError(response.errorBody().string())));
        } catch (IOException e) {
            Log.e(REQ_TAG, "Cannot read notification subscription error", e);
            fail(new Result.Error(e));
        }
    }

    @Override
    public void onFailure(@NonNull final Call<String> call, @NonNull final Throwable t) {
        Log.e(REQ_TAG, "Notification subscription request failed", t);
        fail(new Result.Error(new IOException("Notification subscription request failed", t)));
        final String message = t.getMessage();
        if (userAccountService != null && message != null && message.startsWith("Refreshing access token failed")) {
            userAccountService.clearLoggedInUser();
            Utils.openLoginActivityOnRefreshTokenFailed((Context) userAccountService);
        }
    }

    private void fail(final Result.Error error) {
        subscriptionActivity.onNotificationSubscriptionFailure(new NotificationSubscriptionRequestResult(error));
    }
}
