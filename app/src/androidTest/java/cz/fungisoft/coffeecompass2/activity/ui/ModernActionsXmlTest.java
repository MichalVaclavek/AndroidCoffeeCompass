package cz.fungisoft.coffeecompass2.activity.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.view.ContextThemeWrapper;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.junit.Test;
import org.junit.runner.RunWith;

import cz.fungisoft.coffeecompass2.R;

/** Exercises the actual legacy layouts with the production theme and local action styles. */
@RunWith(AndroidJUnit4.class)
public class ModernActionsXmlTest {
    @Test
    public void actionLayoutsInflateWithProductionTheme() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext();
            int[] layouts = {
                    R.layout.activity_main, R.layout.activity_login, R.layout.activity_signup,
                    R.layout.activity_coffeesite_detail, R.layout.activity_coffeesite_images,
                    R.layout.activity_create_coffee_site, R.layout.activity_found_coffeesites_list,
                    R.layout.activity_my_coffee_sites_list, R.layout.activity_news_subscription,
                    R.layout.activity_offline_mode_selection, R.layout.activity_user_data_view,
                    R.layout.activity_about, R.layout.notification_activity_new_coffee_sites_list,
                    R.layout.mycoffeesite_list_content, R.layout.selected_town_fragment
            };
            for (int layout : layouts) {
                View root = LayoutInflater.from(context).inflate(layout, null);
                assertNotNull(root);
                verifyToolbars(root, context.getColor(R.color.modern_surface));
            }
        });
    }

    @Test
    public void primaryButtonTracksEnabledStateAndUsesApprovedShape() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext();
            View login = LayoutInflater.from(context).inflate(R.layout.activity_login, null);
            MaterialButton button = login.findViewById(R.id.btn_login);
            assertNotNull(button.getBackgroundTintList());
            button.setEnabled(true);
            assertEquals(context.getColor(R.color.modern_primary), button.getBackgroundTintList()
                    .getColorForState(button.getDrawableState(), 0));
            assertEquals(context.getColor(R.color.modern_on_primary), button.getCurrentTextColor());
            assertEquals(24f, button.getShapeAppearanceModel().getTopLeftCornerSize()
                    .getCornerSize(new RectF(0, 0, 200, 48)), 0.1f);
            button.setEnabled(false);
            assertEquals(context.getColor(R.color.modern_disabled_container), button.getBackgroundTintList()
                    .getColorForState(button.getDrawableState(), 0));
            assertEquals(context.getColor(R.color.modern_disabled_content), button.getCurrentTextColor());
        });
    }

    @Test
    public void detailActionsShareFilledStyleAndProfileActionsAreAligned() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext();
            View detail = LayoutInflater.from(context).inflate(R.layout.activity_coffeesite_detail, null);
            for (int id : new int[]{R.id.commentsButton, R.id.mapButton, R.id.navigationButton}) {
                MaterialButton action = detail.findViewById(id);
                assertEquals(context.getColor(R.color.modern_primary),
                        action.getBackgroundTintList().getDefaultColor());
                action.setEnabled(false);
                assertEquals(context.getColor(R.color.modern_disabled_container),
                        action.getBackgroundTintList().getColorForState(action.getDrawableState(), 0));
            }

            View profile = LayoutInflater.from(context).inflate(R.layout.activity_user_data_view, null);
            MaterialButton logout = profile.findViewById(R.id.btn_logout);
            MaterialButton delete = profile.findViewById(R.id.btn_deleteUser);
            ViewGroup row = (ViewGroup) logout.getParent();
            int width = Math.round(320 * context.getResources().getDisplayMetrics().density);
            row.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            row.layout(0, 0, width, row.getMeasuredHeight());
            assertEquals((logout.getTop() + logout.getBottom()) / 2f,
                    (delete.getTop() + delete.getBottom()) / 2f, 1f);
        });
    }

    @Test
    public void signedInAccountIconUsesOriginalLightGreen() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext();
            android.graphics.drawable.Drawable icon =
                    ContextCompat.getDrawable(context, R.drawable.ic_account_circle_color_24px);
            assertNotNull(icon);
            Bitmap bitmap = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888);
            icon.setBounds(0, 0, 24, 24);
            icon.draw(new Canvas(bitmap));
            assertEquals(context.getColor(R.color.modern_account_signed_in), bitmap.getPixel(4, 12));
            bitmap.recycle();
        });
    }

    @Test
    public void mainActionPreservesCoffeeImageAndFrameAndFabUsesModernStyle() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext();
            View main = LayoutInflater.from(context).inflate(R.layout.activity_main, null);
            AppCompatButton search = main.findViewById(R.id.searchKafeButton);
            MaterialCardView frame = main.findViewById(R.id.button_card_view);
            assertEquals(search.getLayoutParams().width, search.getLayoutParams().height);
            assertEquals(context.getColor(R.color.main_button_backround),
                    frame.getCardBackgroundColor().getDefaultColor());
            assertEquals(context.getResources().getDimension(R.dimen.modern_fab_corner),
                    frame.getRadius(), 0.1f);
            assertTrue(frame.getStrokeWidth() > 0);
            assertTrue(search.getClipToOutline());
            assertTrue(search.getBackground() instanceof RippleDrawable);
            RippleDrawable background = (RippleDrawable) search.getBackground();
            LayerDrawable imageLayers = (LayerDrawable) background.getDrawable(0);
            assertTrue(imageLayers.getDrawable(1) instanceof BitmapDrawable);
            GradientDrawable scrim = (GradientDrawable) imageLayers.getDrawable(2);
            assertTrue(scrim.isStateful());
            assertEquals(context.getString(R.string.main_act_search_button_kava_label),
                    search.getText().toString());
            assertFalse(search.isEnabled());
            ColorStateList scrimColors = context.getColorStateList(R.color.main_search_image_scrim);
            int disabledScrim = scrimColors.getColorForState(search.getDrawableState(), 0);
            assertEquals(disabledScrim,
                    scrim.getColor().getColorForState(search.getDrawableState(), 0));
            search.setEnabled(true);
            assertTrue(search.isEnabled());
            int enabledScrim = scrim.getColor().getColorForState(search.getDrawableState(), 0);
            assertEquals(scrimColors.getDefaultColor(), enabledScrim);
            assertTrue(Color.alpha(enabledScrim) < Color.alpha(disabledScrim));
            FloatingActionButton fab = main.findViewById(R.id.add_site_floatingActionButton);
            assertEquals(context.getColor(R.color.modern_primary_container),
                    fab.getBackgroundTintList().getDefaultColor());
            assertEquals(context.getResources().getDimension(R.dimen.modern_fab_corner),
                    fab.getShapeAppearanceModel().getTopLeftCornerSize()
                            .getCornerSize(new RectF(0, 0, 140, 140)), 0.1f);
        });
    }

    private Context themedContext() {
        return new ContextThemeWrapper(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                R.style.Theme_CoffeeCompass);
    }

    private void verifyToolbars(View view, int expectedColor) {
        if (view instanceof Toolbar) {
            assertTrue(view.getBackground() instanceof ColorDrawable);
            assertEquals(expectedColor, ((ColorDrawable) view.getBackground()).getColor());
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                verifyToolbars(group.getChildAt(index), expectedColor);
            }
        }
    }
}
