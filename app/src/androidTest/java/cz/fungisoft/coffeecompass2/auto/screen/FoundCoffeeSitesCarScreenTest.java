package cz.fungisoft.coffeecompass2.auto.screen;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.HostDispatcher;
import androidx.car.app.OnDoneCallback;
import androidx.car.app.OnRequestPermissionsListener;
import androidx.car.app.model.MessageTemplate;
import androidx.car.app.model.PlaceListMapTemplate;
import androidx.car.app.model.Template;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LifecycleRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;

/** Drive the real screen without changing permissions or starting GPS on the test device. */
@RunWith(AndroidJUnit4.class)
@SuppressLint("RestrictedApi")
public class FoundCoffeeSitesCarScreenTest {

    @Test
    public void firstLaunchWithoutLocationOnlyOffersParkedPermissionAction() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            final TestContext context = new TestContext();
            final FoundCoffeeSitesCarScreen screen = new FoundCoffeeSitesCarScreen(context);
            assertTrue(screen.onGetTemplate() instanceof MessageTemplate);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_CREATE);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_START);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_RESUME);
            final Template template = screen.onGetTemplate();
            assertTrue(template instanceof MessageTemplate);
            final MessageTemplate message = (MessageTemplate) template;
            assertEquals(1, message.getActions().size());
            assertTrue(message.getActions().get(0).getOnClickDelegate().isParkedOnly());
            assertEquals(0, context.bindCount);

            message.getActions().get(0).getOnClickDelegate().sendClick(new OnDoneCallback() {});
            assertEquals(Collections.singletonList(Manifest.permission.ACCESS_COARSE_LOCATION),
                    context.requested);
            context.callback.onRequestPermissionsResult(Collections.emptyList(), context.requested);
            assertTrue(screen.onGetTemplate() instanceof MessageTemplate);
            assertEquals(0, context.bindCount);

            final MessageTemplate retry = (MessageTemplate) screen.onGetTemplate();
            retry.getActions().get(0).getOnClickDelegate().sendClick(new OnDoneCallback() {});
            context.coarseGranted = true;
            context.callback.onRequestPermissionsResult(context.requested, Collections.emptyList());
            assertTrue(screen.onGetTemplate() instanceof PlaceListMapTemplate);
            assertEquals(1, context.bindCount);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_DESTROY);
        });
    }

    @Test
    public void approximateLocationIsEnoughForMapAndSingleBinding() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            final TestContext context = new TestContext();
            context.coarseGranted = true;
            final FoundCoffeeSitesCarScreen screen = new FoundCoffeeSitesCarScreen(context);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_CREATE);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_START);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_RESUME);
            final PlaceListMapTemplate map = (PlaceListMapTemplate) screen.onGetTemplate();
            assertTrue(map.isLoading());
            assertTrue(map.isCurrentLocationEnabled());
            assertEquals(1, context.bindCount);
            context.coarseGranted = false;
            assertTrue(screen.onGetTemplate() instanceof MessageTemplate);
            screen.dispatchLifecycleEvent(Lifecycle.Event.ON_DESTROY);
        });
    }

    private static final class TestContext extends CarContext {
        private boolean coarseGranted;
        private int bindCount;
        private List<String> requested;
        private OnRequestPermissionsListener callback;

        TestContext() {
            super(new TestOwner().getLifecycle(), new HostDispatcher());
            attachBaseContext(InstrumentationRegistry.getInstrumentation().getTargetContext());
        }

        @Override
        public int checkSelfPermission(@NonNull String permission) {
            return coarseGranted && Manifest.permission.ACCESS_COARSE_LOCATION.equals(permission)
                    ? PackageManager.PERMISSION_GRANTED : PackageManager.PERMISSION_DENIED;
        }

        @Override
        public void requestPermissions(@NonNull List<String> permissions,
                                       @NonNull OnRequestPermissionsListener listener) {
            requested = permissions;
            callback = listener;
        }

        @Override
        public boolean bindService(Intent intent, ServiceConnection connection, int flags) {
            bindCount++;
            return true;
        }

        @Override
        public void unbindService(ServiceConnection connection) {
            // No real service was bound.
        }
    }

    private static final class TestOwner implements LifecycleOwner {
        private final LifecycleRegistry lifecycle = new LifecycleRegistry(this);

        @NonNull
        @Override
        public Lifecycle getLifecycle() {
            return lifecycle;
        }
    }
}
