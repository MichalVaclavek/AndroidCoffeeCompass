package cz.fungisoft.coffeecompass2.activity.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.RectF;
import android.graphics.drawable.InsetDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicInteger;

import cz.fungisoft.coffeecompass2.R;
import cz.fungisoft.coffeecompass2.activity.ui.designproposal.DesignProposalActivity;
import cz.fungisoft.coffeecompass2.activity.ui.login.LoginActivity;

/** Covers the production XML forms and actual themed dialogs without invoking account or REST operations. */
@RunWith(AndroidJUnit4.class)
public class ModernFormsXmlTest {

    @Test
    public void actualFormFieldsUseSharedOutlineAndMinimumHeight() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext();
            int[] layouts = {
                    R.layout.activity_login, R.layout.activity_signup,
                    R.layout.activity_create_coffee_site, R.layout.activity_news_subscription,
                    R.layout.author_comment_dialog, R.layout.comment_and_rating_dialog,
                    R.layout.change_site_status_dialog, R.layout.confirm_upload_coffeesites_dialog
            };
            int fieldCount = 0;
            for (int layout : layouts) {
                View view = LayoutInflater.from(context).inflate(layout, null);
                fieldCount += verifyFields(view, context);
            }
            assertTrue(fieldCount >= 18);
        });
    }

    @Test
    public void validationAndChoiceStatesUseSharedColors() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = themedContext();
            View login = LayoutInflater.from(context).inflate(R.layout.activity_login, null);
            TextInputLayout username = login.findViewById(R.id.username_input_layout);
            username.setError(context.getString(R.string.invalid_username));
            assertEquals(context.getString(R.string.invalid_username), username.getError().toString());
            assertEquals(context.getColor(R.color.modern_error), username.getErrorCurrentTextColors());
            username.setError(null);
            assertTrue(username.getError() == null);
            username.setEnabled(false);
            assertFalse(username.getEditText().isEnabled());
            username.setEnabled(true);
            assertTrue(username.getEditText().isEnabled());

            View editor = LayoutInflater.from(context).inflate(R.layout.activity_create_coffee_site, null);
            TextInputLayout dropdown = editor.findViewById(R.id.site_type_input_layout);
            assertTrue(dropdown.getEditText() instanceof MaterialAutoCompleteTextView);
            assertEquals(TextInputLayout.END_ICON_DROPDOWN_MENU, dropdown.getEndIconMode());
            Chip chip = editor.findViewById(R.id.espresso_chip);
            assertTrue(chip.isCheckable());
            chip.setChecked(true);
            assertTrue(chip.isCheckedIconVisible());
            assertEquals(context.getColor(R.color.modern_secondary_container),
                    chip.getChipBackgroundColor().getColorForState(chip.getDrawableState(), 0));
            chip.setChecked(false);
            assertEquals(context.getColor(android.R.color.transparent),
                    chip.getChipBackgroundColor().getColorForState(chip.getDrawableState(), 0));

            View offline = LayoutInflater.from(context).inflate(R.layout.activity_offline_mode_selection, null);
            MaterialCheckBox checkbox = offline.findViewById(R.id.checkBoxOfflinePicturesIncluded);
            checkbox.setChecked(true);
            assertEquals(context.getColor(R.color.modern_primary),
                    checkbox.getButtonTintList().getColorForState(checkbox.getDrawableState(), 0));
            MaterialSwitch toggle = LayoutInflater.from(context).inflate(R.layout.switch_layout, null)
                    .findViewById(R.id.switchAB);
            toggle.setChecked(true);
            assertTrue(toggle.isChecked());
        });
    }

    @Test
    public void loginValidationShowsAndClearsInlineErrors() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            scenario.onActivity(activity -> {
                EditText username = activity.findViewById(R.id.input_email);
                EditText password = activity.findViewById(R.id.input_password);
                TextInputLayout usernameLayout = activity.findViewById(R.id.username_input_layout);
                TextInputLayout passwordLayout = activity.findViewById(R.id.password_input_layout);
                Button submit = activity.findViewById(R.id.btn_login);

                username.setText("invalid@");
                assertEquals(activity.getString(R.string.invalid_username), usernameLayout.getError().toString());
                assertFalse(submit.isEnabled());
                username.setText("test-user");
                assertTrue(usernameLayout.getError() == null);
                assertEquals(activity.getString(R.string.invalid_password), passwordLayout.getError().toString());
                password.setText("test-password");
                assertTrue(passwordLayout.getError() == null);
                assertTrue(submit.isEnabled());
            });
        }
    }

    @Test
    public void narrowLargeTextFormKeepsChoicesWithinTheAvailableWidth() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context application = InstrumentationRegistry.getInstrumentation().getTargetContext();
            Configuration configuration = new Configuration(application.getResources().getConfiguration());
            configuration.fontScale = 1.5f;
            Context context = new ContextThemeWrapper(application.createConfigurationContext(configuration),
                    R.style.Theme_CoffeeCompass);
            View editor = LayoutInflater.from(context).inflate(R.layout.activity_create_coffee_site, null);
            assertTrue(verifyFields(editor, context) >= 11);
            int width = Math.round(288 * context.getResources().getDisplayMetrics().density);
            ChipGroup group = editor.findViewById(R.id.dalsi_nabidka_chip_group);
            group.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            group.layout(0, 0, group.getMeasuredWidth(), group.getMeasuredHeight());
            assertTrue(group.getMeasuredHeight() > group.getChildAt(0).getMeasuredHeight());
            for (int i = 0; i < group.getChildCount(); i++) {
                View chip = group.getChildAt(i);
                assertTrue(chip.getLeft() >= 0);
                assertTrue(chip.getRight() <= width);
            }
        });
    }

    @Test
    public void dialogsUseRoundedSurfaceAndMeaningfulActionColors() {
        AtomicInteger clicks = new AtomicInteger();
        try (ActivityScenario<DesignProposalActivity> scenario =
                     ActivityScenario.launch(DesignProposalActivity.class)) {
            scenario.onActivity(activity -> {
                for (boolean destructive : new boolean[]{false, true}) {
                    int theme = destructive ? R.style.ThemeOverlay_CoffeeCompass_Dialog_Destructive
                            : R.style.ThemeOverlay_CoffeeCompass_Dialog;
                    AlertDialog dialog = new MaterialAlertDialogBuilder(activity, theme)
                            .setMessage(R.string.manage_images_delete_confirm_message)
                            .setPositiveButton(R.string.save, (d, which) -> clicks.incrementAndGet())
                            .setNegativeButton(R.string.cancel, null)
                            .show();
                    try {
                        View titlePanel = dialog.findViewById(androidx.appcompat.R.id.topPanel);
                        assertTrue(titlePanel == null || titlePanel.getVisibility() == View.GONE);
                        assertEquals(activity.getColor(destructive ? R.color.modern_error : R.color.modern_primary),
                                dialog.getButton(DialogInterface.BUTTON_POSITIVE).getCurrentTextColor());
                        assertEquals(activity.getColor(R.color.modern_on_surface_variant),
                                dialog.getButton(DialogInterface.BUTTON_NEGATIVE).getCurrentTextColor());
                        TextView message = dialog.findViewById(android.R.id.message);
                        assertNotNull(message);
                        assertEquals(activity.getResources().getDimension(R.dimen.modern_dialog_body_text_size),
                                message.getTextSize(), 0.1f);
                        assertEquals(activity.getResources().getDimension(R.dimen.modern_dialog_action_text_size),
                                dialog.getButton(DialogInterface.BUTTON_POSITIVE).getTextSize(), 0.1f);
                        assertEquals(activity.getResources().getDimension(R.dimen.modern_dialog_action_text_size),
                                dialog.getButton(DialogInterface.BUTTON_NEGATIVE).getTextSize(), 0.1f);
                        assertTrue(dialog.getWindow().getDecorView().getBackground() instanceof InsetDrawable);
                        MaterialShapeDrawable surface = (MaterialShapeDrawable) ((InsetDrawable)
                                dialog.getWindow().getDecorView().getBackground()).getDrawable();
                        assertEquals(activity.getColor(R.color.modern_surface_high), surface.getFillColor().getDefaultColor());
                        assertEquals(activity.getResources().getDimension(R.dimen.modern_dialog_corner),
                                surface.getShapeAppearanceModel().getTopLeftCornerSize()
                                        .getCornerSize(new RectF(0, 0, 300, 300)), 0.1f);
                        dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
                    } finally {
                        dialog.dismiss();
                    }
                }
            });
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            assertEquals(2, clicks.get());
        }
    }

    @Test
    public void inputDialogsDisplayTheirContentsWithoutTitlePanel() {
        try (ActivityScenario<DesignProposalActivity> scenario =
                     ActivityScenario.launch(DesignProposalActivity.class)) {
            scenario.onActivity(activity -> {
                for (int layout : new int[]{R.layout.comment_and_rating_dialog,
                        R.layout.change_site_status_dialog, R.layout.author_comment_dialog,
                        R.layout.confirm_upload_coffeesites_dialog}) {
                    MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(
                            activity, R.style.ThemeOverlay_CoffeeCompass_Dialog);
                    View content = LayoutInflater.from(builder.getContext()).inflate(layout, null);
                    AlertDialog dialog = builder.setView(content)
                            .setPositiveButton(R.string.save, null)
                            .setNegativeButton(R.string.cancel, null)
                            .show();
                    try {
                        View titlePanel = dialog.findViewById(androidx.appcompat.R.id.topPanel);
                        assertTrue(titlePanel == null || titlePanel.getVisibility() == View.GONE);
                        assertTrue(content.isShown());
                        assertTrue(dialog.getButton(DialogInterface.BUTTON_POSITIVE).isShown());
                        assertTrue(dialog.getButton(DialogInterface.BUTTON_NEGATIVE).isShown());
                    } finally {
                        dialog.dismiss();
                    }
                }
            });
        }
    }

    @Test
    public void dialogChoiceRowsHaveReadableTextSize() {
        try (ActivityScenario<DesignProposalActivity> scenario =
                     ActivityScenario.launch(DesignProposalActivity.class)) {
            scenario.onActivity(activity -> {
                AlertDialog dialog = new MaterialAlertDialogBuilder(activity, R.style.ThemeOverlay_CoffeeCompass_Dialog)
                        .setItems(new CharSequence[]{"Foto", "Vybrat z galerie", activity.getString(R.string.cancel)}, null)
                        .show();
                try {
                    View titlePanel = dialog.findViewById(androidx.appcompat.R.id.topPanel);
                    assertTrue(titlePanel == null || titlePanel.getVisibility() == View.GONE);
                    ListView list = dialog.getListView();
                    assertNotNull(list);
                    TextView row = list.getAdapter().getView(0, null, list).findViewById(android.R.id.text1);
                    assertNotNull(row);
                    assertEquals(activity.getResources().getDimension(R.dimen.modern_dialog_body_text_size),
                            row.getTextSize(), 0.1f);
                } finally {
                    dialog.dismiss();
                }
            });
        }
    }

    @Test
    public void themedNativeDateAndTimePickersCanBeShown() {
        try (ActivityScenario<DesignProposalActivity> scenario =
                     ActivityScenario.launch(DesignProposalActivity.class)) {
            scenario.onActivity(activity -> {
                DatePickerDialog date = new DatePickerDialog(activity, R.style.Theme_CoffeeCompass_Picker,
                        null, 2026, 11, 20);
                TimePickerDialog time = new TimePickerDialog(activity, R.style.Theme_CoffeeCompass_Picker,
                        null, 9, 30, true);
                date.show();
                try {
                    assertTrue(date.isShowing());
                    assertEquals(20, date.getDatePicker().getDayOfMonth());
                } finally {
                    date.dismiss();
                }
                time.show();
                try {
                    assertTrue(time.isShowing());
                } finally {
                    time.dismiss();
                }
            });
        }
    }

    private Context themedContext() {
        return new ContextThemeWrapper(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                R.style.Theme_CoffeeCompass);
    }

    private int verifyFields(View view, Context context) {
        int count = 0;
        if (view instanceof TextInputLayout) {
            TextInputLayout input = (TextInputLayout) view;
            assertEquals(TextInputLayout.BOX_BACKGROUND_OUTLINE, input.getBoxBackgroundMode());
            assertEquals(context.getResources().getDimension(R.dimen.button_corner_radius),
                    input.getBoxCornerRadiusTopStart(), 0.1f);
            assertNotNull(input.getEditText());
            int width = Math.round(280 * context.getResources().getDisplayMetrics().density);
            input.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int minimum = context.getResources().getDimensionPixelSize(R.dimen.modern_input_min_height);
            assertTrue(input.getEditText().getAccessibilityClassName() + " "
                            + context.getResources().getResourceEntryName(input.getEditText().getId())
                            + " measured " + input.getEditText().getMeasuredHeight() + "px, expected at least " + minimum,
                    input.getEditText().getMeasuredHeight() >= minimum);
            count++;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                count += verifyFields(group.getChildAt(i), context);
            }
        }
        return count;
    }
}
