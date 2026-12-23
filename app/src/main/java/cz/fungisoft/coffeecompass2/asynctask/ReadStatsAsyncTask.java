package cz.fungisoft.coffeecompass2.asynctask;

import android.util.Log;

import java.io.IOException;
import java.lang.ref.WeakReference;

import cz.fungisoft.coffeecompass2.activity.MainActivity;
import cz.fungisoft.coffeecompass2.activity.interfaces.stats.StatisticsRESTInterface;
import cz.fungisoft.coffeecompass2.entity.Statistics;
import cz.fungisoft.coffeecompass2.utils.RetrofitClientProvider;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * AsyncTask to read basic statistics from coffeecompass.cz about saved CoffeeSites.
 * The task updates the statistics card in MainActivity.
 * Uses Retrofit for REST call and Gson for JSON deserialization.
 */
public class ReadStatsAsyncTask {

    private static final String TAG = "ReadStatsAsyncTask";

    private final WeakReference<MainActivity> parentActivity;

    public ReadStatsAsyncTask(MainActivity parentActivity) {
        this.parentActivity = new WeakReference<>(parentActivity);
    }

    public void execute() {
        Log.d(TAG, "ReadStatsAsyncTask REST request initiated");

        Retrofit retrofit = RetrofitClientProvider.getInstance()
                .getRetrofit(StatisticsRESTInterface.HOME_BASE_URL);

        StatisticsRESTInterface api = retrofit.create(StatisticsRESTInterface.class);

        Call<Statistics> call = api.getStatistics();

        call.enqueue(new Callback<Statistics>() {
            @Override
            public void onResponse(Call<Statistics> call, Response<Statistics> response) {
                final MainActivity activity = parentActivity.get();
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        Log.i(TAG, "onResponse() success");
                        if (activity != null) {
                            activity.showAndSaveStatistics(response.body());
                        }
                        return;
                    } else {
                        Log.e(TAG, "Returned empty response for statistics request.");
                    }
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "unknown error";
                        Log.e(TAG, "Error reading statistics. Server response: " + errorBody);
                    } catch (IOException e) {
                        Log.e(TAG, "Error reading statistics." + e.getMessage());
                    }
                }
                if (activity != null) {
                    activity.onReadStatisticsFailed();
                }
            }

            @Override
            public void onFailure(Call<Statistics> call, Throwable t) {
                Log.e(TAG, "Error reading statistics REST request." + t.getMessage());
                final MainActivity activity = parentActivity.get();
                if (activity != null) {
                    activity.onReadStatisticsFailed();
                }
            }
        });

    }
}
