package cz.fungisoft.coffeecompass2.activity.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.view.ContextThemeWrapper;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.android.material.card.MaterialCardView;

import org.junit.Test;
import org.junit.runner.RunWith;

import cz.fungisoft.coffeecompass2.R;

@RunWith(AndroidJUnit4.class)
public class ModernContentXmlTest {

    @Test
    public void screensAndListsUseSharedSurfaceAndSymmetricMargins() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext(false);
            TypedValue value = new TypedValue();
            assertTrue(context.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true));
            assertEquals(context.getColor(R.color.modern_surface), value.data);
            for (int layout : new int[]{R.layout.activity_main, R.layout.activity_login,
                    R.layout.activity_signup, R.layout.activity_coffeesite_images}) {
                View view = LayoutInflater.from(context).inflate(layout, null);
                assertTrue(view.getBackground() instanceof ColorDrawable);
                assertEquals(context.getColor(R.color.modern_surface),
                        ((ColorDrawable) view.getBackground()).getColor());
            }
            int margin = context.getResources().getDimensionPixelSize(R.dimen.activity_horizontal_margin);
            for (int layout : new int[]{R.layout.coffeesite_list, R.layout.my_coffeesites_list,
                    R.layout.notification_new_coffeesites_list}) {
                RecyclerView list = (RecyclerView) LayoutInflater.from(context).inflate(layout, null);
                assertEquals(margin, list.getPaddingLeft());
                assertEquals(margin, list.getPaddingRight());
            }
        });
    }

    @Test
    public void contentCardsHaveConsistentSurfaceShapeAndStroke() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext(false);
            for (int layout : new int[]{R.layout.coffeesite_list_content, R.layout.mycoffeesite_list_content,
                    R.layout.notification_new_list_content, R.layout.coffeesite_list_emptycard}) {
                MaterialCardView card = (MaterialCardView) LayoutInflater.from(context).inflate(layout, null);
                assertEquals(context.getColor(R.color.modern_surface_lowest),
                        card.getCardBackgroundColor().getDefaultColor());
                assertEquals(context.getResources().getDimension(R.dimen.modern_card_corner),
                        card.getRadius(), 0.1f);
                assertEquals(0f, card.getCardElevation(), 0.1f);
                assertEquals(context.getColor(R.color.modern_outline_variant), card.getStrokeColor());
            }
            MaterialCardView searching = (MaterialCardView) LayoutInflater.from(context)
                    .inflate(R.layout.coffeesite_list_emptycard_initial_search, null);
            assertEquals(context.getColor(R.color.modern_secondary_container),
                    searching.getCardBackgroundColor().getDefaultColor());
        });
    }

    @Test
    public void statisticsCardIsOnMainScreenAboveSearchControls() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext(true);
            LayoutInflater inflater = LayoutInflater.from(context);
            View main = inflater.inflate(R.layout.activity_main, null);
            View about = inflater.inflate(R.layout.activity_about, null);
            ScrollView scroll = main.findViewById(R.id.main_content_scroll);
            MaterialCardView statistics = main.findViewById(R.id.statistics_news_card_view);
            View search = main.findViewById(R.id.searchKafeButton);
            View addSite = main.findViewById(R.id.add_site_floatingActionButton);

            assertNotNull(statistics);
            assertNull(about.findViewById(R.id.statistics_news_card_view));
            assertTrue(statistics.isClickable());

            int width = Math.round(320 * context.getResources().getDisplayMetrics().density);
            int height = Math.round(480 * context.getResources().getDisplayMetrics().density);
            main.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            main.layout(0, 0, width, height);

            Rect statisticsBounds = new Rect();
            statistics.getDrawingRect(statisticsBounds);
            scroll.offsetDescendantRectToMyCoords(statistics, statisticsBounds);
            Rect searchBounds = new Rect();
            search.getDrawingRect(searchBounds);
            scroll.offsetDescendantRectToMyCoords(search, searchBounds);
            assertTrue(statisticsBounds.bottom <= searchBounds.top);
            assertTrue(statistics.getHeight() > 0);
            assertTrue(search.getHeight() > 0);

            scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
            Rect addSiteBounds = new Rect();
            addSite.getDrawingRect(addSiteBounds);
            scroll.offsetDescendantRectToMyCoords(addSite, addSiteBounds);
            assertTrue(addSite.getHeight() > 0);
            assertTrue(addSiteBounds.bottom <= scroll.getScrollY() + scroll.getHeight());

            int tallerHeight = Math.round(900 * context.getResources().getDisplayMetrics().density);
            main.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(tallerHeight, View.MeasureSpec.EXACTLY));
            main.layout(0, 0, width, tallerHeight);
            View searchControls = main.findViewById(R.id.main_search_controls);
            int gapAbove = statistics.getTop();
            int gapBelow = searchControls.getTop() - statistics.getBottom();
            assertTrue(gapAbove > 0);
            assertEquals(gapAbove, gapBelow, 2);
        });
    }

    @Test
    public void coffeeSiteNamesAreBoldInListsAndDetailToolbar() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext(false);
            LayoutInflater inflater = LayoutInflater.from(context);
            int[][] rows = {
                    {R.layout.coffeesite_list_content, R.id.csNameTextView},
                    {R.layout.mycoffeesite_list_content, R.id.cs_name_TextView},
                    {R.layout.notification_new_list_content, R.id.notification_cs_name_TextView}
            };
            for (int[] row : rows) {
                TextView name = inflater.inflate(row[0], null).findViewById(row[1]);
                assertTrue(name.getTypeface().isBold());
            }

            View detail = inflater.inflate(R.layout.activity_coffeesite_detail, null);
            Toolbar toolbar = detail.findViewById(R.id.detail_toolbar);
            String name = "Kávová lokace";
            toolbar.setSubtitle(name);
            TextView subtitle = null;
            for (int i = 0; i < toolbar.getChildCount(); i++) {
                if (toolbar.getChildAt(i) instanceof TextView textView
                        && name.contentEquals(textView.getText())) {
                    subtitle = textView;
                    break;
                }
            }
            assertNotNull(subtitle);
            assertTrue(subtitle.getTypeface().isBold());
        });
    }

    @Test
    public void ownSiteActionsRemainReachableWithLargeTextAndNarrowWidth() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext(true);
            View card = LayoutInflater.from(context).inflate(R.layout.mycoffeesite_list_content, null);
            ((TextView) card.findViewById(R.id.cs_name_TextView))
                    .setText("Velmi dlouhý název kávové lokace pro zkoušku rozložení");
            ((TextView) card.findViewById(R.id.cs_loc_and_type_TextView))
                    .setText("Kavárna, venkovní stánek");
            int width = Math.round(288 * context.getResources().getDisplayMetrics().density);
            card.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            card.layout(0, 0, width, card.getMeasuredHeight());
            ViewGroup buttons = card.findViewById(R.id.buttons_layout);
            int minTouch = context.getResources().getDimensionPixelSize(R.dimen.control_min_height);
            for (int i = 0; i < buttons.getChildCount(); i++) {
                View child = buttons.getChildAt(i);
                assertTrue(child.getWidth() >= minTouch);
                assertTrue(child.getHeight() >= minTouch);
                assertTrue(child.getRight() <= buttons.getWidth());
            }
        });
    }

    @Test
    public void detailContentCanScrollIndependentlyOfBottomActions() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext(true);
            View detail = LayoutInflater.from(context).inflate(R.layout.activity_coffeesite_detail, null);
            View container = detail.findViewById(R.id.coffeesite_detail_container);
            View appBar = detail.findViewById(R.id.coffee_site_detail_app_bar);
            View distanceRow = detail.findViewById(R.id.distance_detail_linear_layout);
            ((TextView) detail.findViewById(R.id.distanceTextView)).setText("1,4 km");
            ScrollView content = (ScrollView) LayoutInflater.from(context)
                    .inflate(R.layout.coffeesite_detail_fragment, null);
            ((TextView) content.findViewById(R.id.initialCommentTextView)).setText(
                    "Dlouhý komentář ke kávové lokaci. ".repeat(20));
            int densityWidth = Math.round(288 * context.getResources().getDisplayMetrics().density);
            int height = Math.round(220 * context.getResources().getDisplayMetrics().density);
            content.measure(View.MeasureSpec.makeMeasureSpec(densityWidth, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            content.layout(0, 0, densityWidth, height);
            assertTrue(content.canScrollVertically(1));
            content.scrollTo(0, content.getChildAt(0).getHeight());
            assertTrue(content.getScrollY() > 0);

            int screenWidth = Math.round(320 * context.getResources().getDisplayMetrics().density);
            int screenHeight = Math.round(480 * context.getResources().getDisplayMetrics().density);
            detail.measure(View.MeasureSpec.makeMeasureSpec(screenWidth, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(screenHeight, View.MeasureSpec.EXACTLY));
            detail.layout(0, 0, screenWidth, screenHeight);
            assertTrue(container.getHeight() > 0);
            assertTrue(distanceRow.getTop() >= appBar.getBottom());
            assertTrue(container.getTop() >= distanceRow.getBottom());
            View action = detail.findViewById(R.id.navigationButton);
            assertTrue(action.getHeight() >= context.getResources().getDimensionPixelSize(R.dimen.control_min_height));
            assertTrue(((View) action.getParent()).getBottom() <= screenHeight);
        });
    }

    @Test
    public void aboutContentRemainsScrollableWithLargeText() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext(true);
            View about = LayoutInflater.from(context).inflate(R.layout.activity_about, null);
            int width = Math.round(320 * context.getResources().getDisplayMetrics().density);
            int height = Math.round(480 * context.getResources().getDisplayMetrics().density);
            about.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            about.layout(0, 0, width, height);

            ScrollView content = about.findViewById(R.id.about_content_scroll);
            assertTrue(content.getHeight() > 0);
            assertTrue(content.canScrollVertically(1));
            content.scrollTo(0, content.getChildAt(0).getHeight());
            assertTrue(content.getScrollY() > 0);
        });
    }

    private Context themedContext(boolean largerText) {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        if (largerText) {
            Configuration configuration = new Configuration(context.getResources().getConfiguration());
            configuration.fontScale = 1.5f;
            context = context.createConfigurationContext(configuration);
        }
        return new ContextThemeWrapper(context, R.style.Theme_CoffeeCompass);
    }
}
