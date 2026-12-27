package cz.fungisoft.coffeecompass2.asynctask.notification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.gson.JsonObject;

import org.junit.Test;

import java.io.IOException;
import java.util.Collections;

import cz.fungisoft.coffeecompass2.activity.data.model.rest.notification.NotificationSubscription;
import cz.fungisoft.coffeecompass2.activity.interfaces.notification.NotificationSubscriptionRESTInterface;
import cz.fungisoft.coffeecompass2.activity.ui.notification.NotificationSubscriptionCallListener;
import cz.fungisoft.coffeecompass2.activity.ui.notification.NotificationSubscriptionRequestResult;
import cz.fungisoft.coffeecompass2.utils.RetrofitClientProvider;
import okhttp3.Request;
import okio.Buffer;
import retrofit2.Call;
import retrofit2.Response;

public class NotificationSubscriptionAsyncTaskTest implements NotificationSubscriptionCallListener {

    private final NotificationSubscription subscription = new NotificationSubscription("new_coffeeSite");
    private final NotificationSubscriptionAsyncTask task = new NotificationSubscriptionAsyncTask(subscription, null, this);
    private int successes;
    private int failures;

    private Call<String> allTownsCall() {
        subscription.setToken("test-token");
        subscription.setTownNames(Collections.singletonList("all_towns"));
        return RetrofitClientProvider.getInstance()
                .getRetrofit(NotificationSubscriptionRESTInterface.NOTIFICATION_SUBSCRIBE_PUBLIC_URL)
                .create(NotificationSubscriptionRESTInterface.class)
                .notificationSubscribe(subscription);
    }

    @Test
    public void allTownsPostIncludesDeviceAndTopicAndHandlesConfirmation() throws IOException {
        final Call<String> call = allTownsCall();
        final Request request = call.request();
        assertEquals("POST", request.method());
        assertEquals(NotificationSubscriptionRESTInterface.NOTIFICATION_SUBSCRIBE_PUBLIC_URL + "subscribe",
                request.url().toString());
        final Buffer buffer = new Buffer();
        request.body().writeTo(buffer);
        final JsonObject body = RetrofitClientProvider.getInstance().getGson()
                .fromJson(buffer.readUtf8(), JsonObject.class);
        assertEquals("test-token", body.get("token").getAsString());
        assertEquals("new_coffeeSite", body.get("topic").getAsString());
        assertEquals(1, body.getAsJsonArray("subTopics").size());
        assertEquals("all_towns", body.getAsJsonArray("subTopics").get(0).getAsString());

        task.onResponse(call, Response.success("200 subscription accepted"));
        assertEquals(1, successes);
        assertEquals(0, failures);
    }

    @Test
    public void unexpectedSuccessBodyReportsFailureInsteadOfLeavingFormPending() {
        task.onResponse(allTownsCall(), Response.success("unknown response"));
        assertEquals(1, failures);
        assertEquals(0, successes);
    }

    @Test
    public void emptyResponseReportsFailure() {
        task.onResponse(allTownsCall(), Response.success(null));
        assertEquals(1, failures);
        assertEquals(0, successes);
    }

    @Override
    public void onNotificationSubscriptionSuccess(NotificationSubscriptionRequestResult result) {
        assertTrue(result.getSuccess());
        successes++;
    }

    @Override
    public void onNotificationSubscriptionFailure(NotificationSubscriptionRequestResult result) {
        assertNotNull(result.getError());
        failures++;
    }

    @Override
    public void onCancelNotificationSubscriptionSuccess(NotificationSubscriptionRequestResult result) {
        fail("Unexpected cancellation");
    }

    @Override
    public void onCancelNotificationSubscriptionFailure(NotificationSubscriptionRequestResult result) {
        fail("Unexpected cancellation");
    }
}
