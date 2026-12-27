package cz.fungisoft.coffeecompass2.activity.ui.notification;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;

import android.widget.CheckBox;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicInteger;

import cz.fungisoft.coffeecompass2.R;

@RunWith(AndroidJUnit4.class)
public class NewsSubscriptionActivityTest {

    @Test
    public void allTownsDeliversFirstTapToSubscribeListener() {
        final AtomicInteger clicks = new AtomicInteger();
        try (ActivityScenario<NewsSubscriptionActivity> scenario =
                     ActivityScenario.launch(NewsSubscriptionActivity.class)) {
            onView(withId(R.id.edit_towns_imageButton)).perform(scrollTo(), click());
            scenario.onActivity(activity -> {
                final CheckBox allTowns = activity.findViewById(R.id.all_towns_checkBox);
                allTowns.setChecked(false);
                // Count real touch clicks without changing a subscription on the server.
                activity.findViewById(R.id.btn_subscribe_for_notifications)
                        .setOnClickListener(v -> clicks.incrementAndGet());
            });

            onView(withId(R.id.all_towns_checkBox)).perform(scrollTo(), click())
                    .check(matches(isChecked()));
            onView(withId(R.id.btn_subscribe_for_notifications)).perform(scrollTo())
                    .check(matches(isEnabled())).perform(click());
            assertEquals(1, clicks.get());
        }
    }
}
