package cz.fungisoft.coffeecompass2.activity;

import android.os.Build;
import android.os.Bundle;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import cz.fungisoft.coffeecompass2.R;

/**
 * Common parent for activities that keeps system bars outside of app content
 * and applies consistent colors across Android versions.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applySystemBarsLayout();
    }

    private void applySystemBarsLayout() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        final @ColorInt int systemBarColor = ContextCompat.getColor(this, R.color.modern_surface);
        getWindow().setStatusBarColor(systemBarColor);
        // Dark navigation icons are supported from API 26.
        getWindow().setNavigationBarColor(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? systemBarColor : ContextCompat.getColor(this, R.color.modern_on_surface));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        final WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (insetsController != null) {
            final boolean useDarkIcons = ColorUtils.calculateLuminance(systemBarColor) > 0.5d;
            insetsController.setAppearanceLightStatusBars(useDarkIcons);
            insetsController.setAppearanceLightNavigationBars(useDarkIcons);
        }
    }
}
