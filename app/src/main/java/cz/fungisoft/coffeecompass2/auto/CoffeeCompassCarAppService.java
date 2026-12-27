package cz.fungisoft.coffeecompass2.auto;

import android.content.pm.ApplicationInfo;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.car.app.CarAppService;
import androidx.car.app.Session;
import androidx.car.app.SessionInfo;
import androidx.car.app.validation.HostValidator;

import cz.fungisoft.coffeecompass2.BuildConfig;

/**
 * Android Auto (projected) entry point using Car App Library templates.
 */
public final class CoffeeCompassCarAppService extends CarAppService {

    private static final String TAG = "CoffeeCompassCarApp";

    public CoffeeCompassCarAppService() {
        // Exported services must have an empty public constructor.
    }

    @NonNull
    @Override
    public Session onCreateSession(@NonNull SessionInfo sessionInfo) {
        Log.i(TAG, "Starting " + BuildConfig.APPLICATION_ID + " " + BuildConfig.VERSION_NAME
                + " (" + BuildConfig.VERSION_CODE + ")");
        return new CoffeeCompassCarSession();
    }

    @NonNull
    @Override
    public HostValidator createHostValidator() {
        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR;
        }

        return new HostValidator.Builder(getApplicationContext())
                .addAllowedHosts(androidx.car.app.R.array.hosts_allowlist_sample)
                .build();
    }
}
