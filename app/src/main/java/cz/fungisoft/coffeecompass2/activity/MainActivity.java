package cz.fungisoft.coffeecompass2.activity;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.SearchManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.Observer;

import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.messaging.FirebaseMessaging;
import com.lukelorusso.verticalseekbar.VerticalSeekBar;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cz.fungisoft.coffeecompass2.R;
import cz.fungisoft.coffeecompass2.activity.data.DataForOfflineModePreferenceHelper;
import cz.fungisoft.coffeecompass2.activity.data.NotificationSubscriptionPreferencesHelper;
import cz.fungisoft.coffeecompass2.activity.data.SearchDistancePreferenceHelper;
import cz.fungisoft.coffeecompass2.activity.data.StatisticsPrefencesHelper;
import cz.fungisoft.coffeecompass2.activity.data.UserPreferencesHelper;
import cz.fungisoft.coffeecompass2.activity.interfaces.coffeesite.CoffeeSiteEntitiesServiceOperationsListener;
import cz.fungisoft.coffeecompass2.activity.interfaces.coffeesite.CoffeeSiteLoadServiceOperationsListener;
import cz.fungisoft.coffeecompass2.activity.ui.coffeesite.CoffeeSiteDetailActivity;
import cz.fungisoft.coffeecompass2.activity.ui.coffeesite.CreateCoffeeSiteActivity;
import cz.fungisoft.coffeecompass2.activity.ui.coffeesite.FoundCoffeeSitesListActivity;
import cz.fungisoft.coffeecompass2.activity.ui.coffeesite.models.FoundNumberOfCoffeeSitesViewModel;
import cz.fungisoft.coffeecompass2.activity.ui.coffeesite.ui.mycoffeesiteslist.MyCoffeeSitesListActivity;
import cz.fungisoft.coffeecompass2.activity.ui.login.LoginActivity;
import cz.fungisoft.coffeecompass2.activity.ui.login.UserDataViewActivity;
import cz.fungisoft.coffeecompass2.activity.ui.notification.NewsSubscriptionActivity;
import cz.fungisoft.coffeecompass2.activity.ui.notification.StaticCoffeeSitesListActivity;
import cz.fungisoft.coffeecompass2.activity.ui.notification.TownNamesArrayAdapter;
import cz.fungisoft.coffeecompass2.asynctask.ReadStatsAsyncTask;
import cz.fungisoft.coffeecompass2.entity.Statistics;
import cz.fungisoft.coffeecompass2.services.CoffeeSiteEntitiesService;
import cz.fungisoft.coffeecompass2.services.CoffeeSiteEntitiesServiceConnector;
import cz.fungisoft.coffeecompass2.services.CoffeeSiteLoadOperationsService;
import cz.fungisoft.coffeecompass2.services.CoffeeSiteServicesConnector;
import cz.fungisoft.coffeecompass2.services.CoffeeSitesFoundService;
import cz.fungisoft.coffeecompass2.services.CoffeeSitesInRangeUpdateServiceConnector;
import cz.fungisoft.coffeecompass2.services.FirebaseMessageService;
import cz.fungisoft.coffeecompass2.services.UserAccountService;
import cz.fungisoft.coffeecompass2.services.UserAccountServiceConnector;
import cz.fungisoft.coffeecompass2.services.interfaces.CoffeeSiteEntitiesServiceConnectionListener;
import cz.fungisoft.coffeecompass2.services.interfaces.CoffeeSiteServicesConnectionListener;
import cz.fungisoft.coffeecompass2.services.interfaces.CoffeeSitesInRangeServiceConnectionListener;
import cz.fungisoft.coffeecompass2.services.interfaces.UserAccountServiceConnectionListener;
import cz.fungisoft.coffeecompass2.utils.FunctionalUtils;
import cz.fungisoft.coffeecompass2.utils.NetworkStateReceiver;
import cz.fungisoft.coffeecompass2.utils.Utils;

/**
 * Main activity to show:
 * <p>
 * - main search buttons to find CoffeeSites within selected distance range
 * - info about location of the phone and accuracy of this location
 * - basic statistics info about CoffeeSites and Users
 * - show icon allowing to sign-in into application
 * - show icon indicating, that logged-in user has created coffee sites and which leads to MyCoffeeSitesListActivity
 * - show icon to load Notifications settings or to show list of new CoffeeSites received upon notification from Firebase
 * - show number of coffee sites in current search range if any
 * <p>
 * {@link MyCoffeeSitesListActivity}
 * <p>
 * Is capable to detect it's current location to allow searching of CoffeeSites based on current location.
 */
public class MainActivity extends ActivityWithLocationService
        implements PropertyChangeListener,
        UserAccountServiceConnectionListener,
        CoffeeSiteEntitiesServiceConnectionListener,
        CoffeeSiteEntitiesServiceOperationsListener,
        CoffeeSiteServicesConnectionListener,
        CoffeeSiteLoadServiceOperationsListener,
        CoffeeSitesInRangeServiceConnectionListener {

    private static final int LOCATION_REQUEST_CODE = 101;
    private static final int DAYS_BACK_FOR_LOAD_STATISTICS = 7;
    private static final String TAG = "MainActivity";

    private static final long MAX_STARI_DAT = 1000 * 60 * 15; // pokud jsou posledni zname udaje o poloze starsi jako 1 minuta, zjistit nove (po spusteni app.)
    private static final float GOOD_PRESNOST = 30.0f;
    private static final float LAST_PRESNOST = 500.0f;

    private boolean firstLocationDetection = true;
    private final int barvaBlack = Color.BLACK;
    private final int barvaRed = Color.RED;

//    private TextView accuracy;

    private ImageView locationImageView;

    private Location location;

    private Button searchKafeButton;

    private MaterialCardView buttonCardView;

    private final AnimatorSet animatorSet = new AnimatorSet();
    private ObjectAnimator reverseStrokeAnimator;
    private ObjectAnimator strokeAnimator;

    private boolean mainButtonClicked = false; // to indicate, that button text animation should stop

    //private ObjectAnimator mainButtonTextColorAnimation;

    /**
     * Model providing current number of CoffeeSites in the search range to the Activity.
     */
    private static FoundNumberOfCoffeeSitesViewModel numberOfCoffeeSitesInRangeModel;


    private Toolbar mainToolbar;

    private static int selectedSearchRange = 500; // range in meters for searching from current position - 500 m default value
    private static List<Integer> searchRanges = new ArrayList<>(); // ranges of search distances to be selected by user

    private String[] searchDistances;

    // Saves selected search distance range
    private SearchDistancePreferenceHelper searchRangePreferenceHelper;

    // Saves number of Not canceled sites created by user
    private UserPreferencesHelper userPreferencesHelper;

    private ProgressBar mainActivityProgressBar;

    private StatisticsPrefencesHelper statisticsPreferencesHelper;
    private MaterialCardView statisticsCard;
    private ProgressBar statisticsProgressBar;
    private boolean statisticsRequestInProgress;
    private boolean openLatestSitesAfterStatisticsLoad;

    /**
     * Needed to decide if the menu icon for starting MyCoffeeSitesListActivity
     * should be visible or not
     */
    private int numberOfCoffeeSitesCreatedByLoggedInUser = 0;

    /**
     * To detect, if it is needed to load number of CoffeeSites from user after
     * the internet connection is re-established
     */
    private boolean numberOfCoffeeSitesCreatedByLoggedInUserChecked = false;

    public boolean isNumberOfCoffeeSitesCreatedByLoggedInUserChecked() {
        return numberOfCoffeeSitesCreatedByLoggedInUserChecked;
    }

    /**
     * Detector of internet connection change
     */
    private final NetworkStateReceiver networkChangeStateReceiver = new NetworkStateReceiver();

    private FloatingActionButton fab;

    private TextView textNotificationBellIconItemCount;

    /**
     * Counts number of new CoffeeSitess notifications received
     */
    private int newSitesNotificationCount = 0;

    /**
     * Should be synchronized as called from more threads
     *
     * @return
     */
    private synchronized int getNewSitesNotificationCount() {
        return newSitesNotificationCount;
    }

    private synchronized void setNewSitesNotificationCount(int newSitesNotificationCount) {
        this.newSitesNotificationCount = newSitesNotificationCount;
    }

    private synchronized void increaseNewSitesNotificationCount() {
        this.newSitesNotificationCount++;
    }

    private String newNotificationCoffeeSiteURL = "";

    private ArrayList<String> newNotificationCoffeeSiteURLs = new ArrayList<>();

    private MenuItem newSitesNotificationMenuItem;

    private TextView[] numberOfCoffeeSitesInDistanceTextViews;
    private MaterialCardView[] numberOfCoffeeSitesInDistanceCardViews;

    /**
     * Save info about latest processed new notified CoffeeSite URL
     */
    private NotificationSubscriptionPreferencesHelper notificationSubscriptionPreferencesHelper;

    /* ************* METHODS START ********************* */

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        setupStatisticsCard();

        /*
         * If there are Extras, the Main activity was opened from notification tray
         * upon received firebase notification and user's click, i.e. when the
         * app. was in background
         */
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            // bundle should contain all info sent in "data" field of the notification
            // one of data is "coffeeSiteURL"
            String data = bundle.getString("coffeeSiteURL");
            if (data != null && !data.isEmpty()) {
                Intent intent = new Intent(this, CoffeeSiteDetailActivity.class);
                intent.putExtra("coffeeSiteUrl", data);
                startActivity(intent);
            }
        }

        notificationSubscriptionPreferencesHelper = new NotificationSubscriptionPreferencesHelper(this);

        /*
         * Observes and handles received push message notification, when app is in foreground.
         * onChanged is called every time, the activity is created (for example goes from background
         * to foreground) and it was already called fro some previous new coffeeSite URL
         * notification. So, we need to check, if onChange() is called because of
         * another new URL or if it is already processed URL.
         */
        FirebaseMessageService
                .Notification
                .getInstance()
                .getMessageData()
                .observe(this, new Observer<Map<String, String>>() {
                    @Override
                    public void onChanged(Map<String, String> data) {
                        if (data != null && data.get("coffeeSiteURL") != null) {
                            newNotificationCoffeeSiteURL = data.get("coffeeSiteURL");
                            // is this a new URL to be processed?
                            if (!notificationSubscriptionPreferencesHelper.getLatestReceivedUrl().equals(newNotificationCoffeeSiteURL)) {
                                notificationSubscriptionPreferencesHelper.putLatestReceivedUrl(newNotificationCoffeeSiteURL);
                                newNotificationCoffeeSiteURLs.add(newNotificationCoffeeSiteURL);
                                increaseNewSitesNotificationCount();
                                setupNotificationCountBadge();
                            }
                        }
                    }
                });

        mainActivityProgressBar = findViewById(R.id.progress_main_activity);

        userPreferencesHelper = new UserPreferencesHelper(this);

        // Get current searchDistance from Preferences
        searchRangePreferenceHelper = new SearchDistancePreferenceHelper(this);
        selectedSearchRange = searchRangePreferenceHelper.getSearchDistanc();

        searchKafeButton = (Button) findViewById(R.id.searchKafeButton);

        VerticalSeekBar searchDistanceSeekBar = (VerticalSeekBar) findViewById(R.id.searchDistanceSeekBar);
        // Keep the distance slider responsive even when the main content needs to scroll.
        searchDistanceSeekBar.setOnPressListener(FunctionalUtils.fromConsumer(progress ->
                searchDistanceSeekBar.getParent().requestDisallowInterceptTouchEvent(true)));
        searchDistanceSeekBar.setOnReleaseListener(FunctionalUtils.fromConsumer(progress ->
                searchDistanceSeekBar.getParent().requestDisallowInterceptTouchEvent(false)));

        searchDistances = getResources().getStringArray(R.array.vzdalenosti);
        searchRanges = convertToIntList(searchDistances);

        // Seek bar for selecting searching distance
        searchDistanceSeekBar.setMaxValue(searchDistances.length - 1);

        LinearLayout searchDistancesScaleLinearLayout = findViewById(R.id.searchDistancesScaleLinearLayout);
        // Text view for searchDistances to be accessible for changing its property when selected by seekbar
        TextView[] searchDistanceTextViews = new TextView[searchDistances.length];
        searchDistancesScaleLinearLayout.setWeightSum(searchDistances.length);
        for (int i = searchDistances.length - 1; i >= 0; i--) {
            TextView searchDistTextView = new TextView(this);

            searchDistTextView.setText(searchDistances[i]);
            searchDistTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            searchDistTextView.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
            searchDistanceTextViews[i] = searchDistTextView;
            searchDistancesScaleLinearLayout.addView(searchDistTextView);
        }
        // find selected searchRangeTextView to be highlighted
        for (int i = searchDistances.length - 1; i >= 0; i--) {
            if (String.valueOf(selectedSearchRange).equals(searchDistances[i])) {
                searchDistanceSeekBar.setProgress(i);
                setSelectedSearchDistanceView(searchDistanceTextViews, i);
                break;
            }
        }

        LinearLayout numberOfCoffeeSitesInDistanceLinearLayout = findViewById(R.id.found_sites_in_distance_LinearLayout);
        numberOfCoffeeSitesInDistanceTextViews = new TextView[searchDistances.length];
        numberOfCoffeeSitesInDistanceCardViews = new MaterialCardView[searchDistances.length];

        for (int i = searchDistances.length - 1; i >= 0; i--) {
            MaterialCardView numberOfSitesInDistanceCardView = new MaterialCardView(this);

            LinearLayout.LayoutParams cardViewLayoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            int margin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics());
            cardViewLayoutParams.setMargins(margin, margin, margin, margin);
            numberOfSitesInDistanceCardView.setLayoutParams(cardViewLayoutParams);
            numberOfSitesInDistanceCardView.setCardBackgroundColor(getColor(R.color.modern_surface));
            numberOfSitesInDistanceCardView.setStrokeColor(getColor(R.color.modern_outline_variant));
            numberOfSitesInDistanceCardView.setStrokeWidth(3);
            numberOfSitesInDistanceCardView.setRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics()));
            numberOfSitesInDistanceCardView.setElevation(0);

            numberOfCoffeeSitesInDistanceCardViews[i] = numberOfSitesInDistanceCardView;

            TextView numberOfSitesInDistanceTextView = new TextView(this);
            LinearLayout.LayoutParams textViewLayoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            textViewLayoutParams.gravity = Gravity.CENTER;
            numberOfSitesInDistanceTextView.setLayoutParams(textViewLayoutParams);

            numberOfSitesInDistanceTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            numberOfSitesInDistanceTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            numberOfSitesInDistanceTextView.setTextColor(getColor(R.color.modern_on_surface_variant));
            numberOfSitesInDistanceTextView.setTypeface(null, Typeface.NORMAL);
            numberOfSitesInDistanceTextView.setGravity(Gravity.CENTER);
            numberOfSitesInDistanceTextView.setText(""); // reset
            numberOfCoffeeSitesInDistanceTextViews[i] = numberOfSitesInDistanceTextView;
            numberOfSitesInDistanceCardView.addView(numberOfSitesInDistanceTextView);

            numberOfCoffeeSitesInDistanceLinearLayout.addView(numberOfSitesInDistanceCardView);
        }

        // SeekBar onChangeListener()
        searchDistanceSeekBar.setOnProgressChangeListener(FunctionalUtils.fromConsumer((progress) -> {
            for (int i = searchDistanceTextViews.length - 1; i >= 0; i--) {
                if (i == progress) {
                    setSelectedSearchDistanceView(searchDistanceTextViews, i);
                    setNotSelectedSearchDistanceView(searchDistanceTextViews, i);
                }
            }
            selectedSearchRange = Integer.parseInt(searchDistances[progress]);
//            searchKafeButton.setText(R.string.main_act_search_button_kava_label);
            searchRangePreferenceHelper.putSearchDistance(selectedSearchRange);
            if (numberOfCoffeeSitesInRangeModel != null) {
                numberOfCoffeeSitesInRangeModel.setCurrentSearchDistance(selectedSearchRange);
            }
        }));

        mainToolbar = (Toolbar) findViewById(R.id.main_toolbar);
        setSupportActionBar(mainToolbar);

        // Location info
        requestPermission(Manifest.permission.ACCESS_FINE_LOCATION, LOCATION_REQUEST_CODE);

        searchKafeButton.setTransformationMethod(null);

        locationImageView = (ImageView) findViewById(R.id.locationImageView);

        Drawable locBad = ResourcesCompat.getDrawable(getResources(), R.drawable.location_bad, null);
        locationImageView.setBackground(locBad);

        // Floating action button to open Activity for creating new CoffeeSite
        fab = findViewById(R.id.add_site_floatingActionButton);

        // effective final this activity instance for anonymous onClick() handler
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (userAccountService != null && userAccountService.isUserLoggedIn()) {
                    if (coffeeSiteEntitiesService != null && coffeeSiteEntitiesService.isDataReadFromServer()) {
                        openCreateNewCoffeeSiteActivity();
                    } else {
                        Snackbar mySnackbar = Snackbar.make(view, R.string.data_for_offline_coffee_site_create_not_available, Snackbar.LENGTH_LONG);
                        mySnackbar.show();
                    }
                } else {
                    Snackbar mySnackbar = Snackbar.make(view, R.string.new_site_only_for_registered_user, Snackbar.LENGTH_LONG);
                    mySnackbar.show();
                }
            }
        });

        fab.setVisibility(!Utils.isOfflineModeOn(getApplicationContext()) ? VISIBLE : GONE);

        // Lets bind CoffeeSiteEntitiesService and load all CoffeeSiteEntities
        // in onCoffeeSiteEntitiesServiceConnected() method
        doBindCoffeeSiteEntitiesService();

        getFirebaseToken();

        //showCurrentFirebaseToken();
        fab.setVisibility(VISIBLE);

        doBindSitesInRangeService();
        //mainButtonTextColorAnimation = ObjectAnimator.ofInt(searchKafeButton, "textColor", Color.WHITE, getResources().getColor(R.color.colorNiceYellow_alpha));
    }

    private void setNotSelectedSearchDistanceView(TextView[] searchDistanceTextViews, int i) {
        for (int j = i + 1; j < searchDistanceTextViews.length; j++) {
            searchDistanceTextViews[j].setTypeface(null, Typeface.NORMAL);
            searchDistanceTextViews[j].setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            searchDistanceTextViews[j].setBackgroundResource(R.color.modern_surface);
        }
    }

    private void setSelectedSearchDistanceView(TextView[] searchDistanceTextViews, int i) {
        for (int j = i; j >= 0; j--) {
            searchDistanceTextViews[j].setTypeface(null, Typeface.BOLD);
            searchDistanceTextViews[j].setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            searchDistanceTextViews[j].setBackgroundResource(R.color.modern_primary_container);
        }
    }

    private void animateCardView(final MaterialCardView cardView) {
        // Set CardView stroke Width to 'animation state' value 4dp
        int dpSize = 4;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        float strokeWidth = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dpSize, dm);
        buttonCardView.setStrokeWidth((int) strokeWidth);

        final int colorTo = getResources().getColor(R.color.main_button_stroke_light);
        final int colorBasic = getResources().getColor(R.color.modern_primary);

        reverseStrokeAnimator = ObjectAnimator.ofArgb(cardView, "strokeColor", colorTo, colorBasic);
        reverseStrokeAnimator.setDuration(1000);
        reverseStrokeAnimator.setStartDelay(300);
        reverseStrokeAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        reverseStrokeAnimator.setRepeatMode(ObjectAnimator.RESTART);
        reverseStrokeAnimator.setInterpolator(new AccelerateInterpolator());
        reverseStrokeAnimator.addUpdateListener(valueAnimator -> cardView.invalidate());

        strokeAnimator = ObjectAnimator.ofArgb(cardView, "strokeColor", colorBasic, colorTo);
        strokeAnimator.setDuration(1500);
        strokeAnimator.setStartDelay(400);
        strokeAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        strokeAnimator.setRepeatMode(ObjectAnimator.REVERSE);
        strokeAnimator.setInterpolator(new AccelerateInterpolator());
        strokeAnimator.addUpdateListener(valueAnimator -> cardView.invalidate());

        animatorSet.setStartDelay(1300);
        animatorSet.play(reverseStrokeAnimator).after(strokeAnimator);
        animatorSet.start();
    }

    private void startAnimateButtonText(ObjectAnimator colorAnim) {
        colorAnim.setDuration(1300);
        colorAnim.setStartDelay(1200);
        colorAnim.setEvaluator(new ArgbEvaluator());
        colorAnim.setRepeatCount(ValueAnimator.INFINITE);
        colorAnim.setRepeatMode(ValueAnimator.REVERSE);
        colorAnim.start();
    }


    // ** CoffeeSiteEntitiesService connection/disconnection ** //

    protected CoffeeSiteEntitiesService coffeeSiteEntitiesService;
    private CoffeeSiteEntitiesServiceConnector coffeeSiteEntitiesServiceConnector;

    // Don't attempt to unbind from the service unless the client has received some
    // information about the service's state.
    private boolean mShouldUnbindCoffeeSiteEntitiesService;

    private void doBindCoffeeSiteEntitiesService() {
        // Attempts to establish a connection with the service.  We use an
        // explicit class name because we want a specific service
        // implementation that we know will be running in our own process
        // (and thus won't be supporting component replacement by other applications).
        coffeeSiteEntitiesServiceConnector = new CoffeeSiteEntitiesServiceConnector();
        coffeeSiteEntitiesServiceConnector.addCoffeeSiteEntitiesServiceConnectionListener(this);
        if (bindService(new Intent(this, CoffeeSiteEntitiesService.class),
                coffeeSiteEntitiesServiceConnector, Context.BIND_AUTO_CREATE)) {
            mShouldUnbindCoffeeSiteEntitiesService = true;
        } else {
            Log.e(TAG, "Error: The requested 'CoffeeSiteEntitiesService' service doesn't " +
                    "exist, or this client isn't allowed access to it.");
        }
    }

    @Override
    public void onCoffeeSiteEntitiesServiceConnected() {
        coffeeSiteEntitiesService = coffeeSiteEntitiesServiceConnector.getCoffeeSiteEntitiesService();
        if (coffeeSiteEntitiesService != null) {
            coffeeSiteEntitiesService.addCoffeeSiteEntitiesOperationsListener(this);
            // read this data only once as they do not change usually
            if (Utils.isOnline(getApplicationContext())) {
                if (!coffeeSiteEntitiesService.isDataReadFromServer()) {
                    coffeeSiteEntitiesService.populateCSEntities();
                }
            } else {
                Utils.showNoInternetToast(getApplicationContext());
            }
        }
    }

    private void doUnbindCoffeeSiteEntitiesService() {
        if (mShouldUnbindCoffeeSiteEntitiesService) {
            if (coffeeSiteEntitiesService != null) {
                coffeeSiteEntitiesService.removeCoffeeSiteEntitiesOperationsListener(this);
                coffeeSiteEntitiesService.resetDataReadFromServer();
            }
            // Release information about the service's state.
            coffeeSiteEntitiesServiceConnector.removeCoffeeSiteEntitiesServiceConnectionListener(this);
            unbindService(coffeeSiteEntitiesServiceConnector);
            mShouldUnbindCoffeeSiteEntitiesService = false;
        }
    }


    // ****** CoffeeSiteLoadOperationsService connection/disconnection ****** //

    protected CoffeeSiteLoadOperationsService coffeeSiteLoadOperationsService;
    private CoffeeSiteServicesConnector<CoffeeSiteLoadOperationsService> coffeeSiteLoadOperationsServiceConnector;

    // Don't attempt to unbind from the service unless the client has received some
    // information about the service's state.
    private boolean mShouldUnbindCoffeeSiteLoadOperationsService;

    private void doBindCoffeeSiteLoadOperationsService() {
        // Attempts to establish a connection with the service.  We use an
        // explicit class name because we want a specific service
        // implementation that we know will be running in our own process
        // (and thus won't be supporting component replacement by other  applications).
        coffeeSiteLoadOperationsServiceConnector = new CoffeeSiteServicesConnector<>();
        coffeeSiteLoadOperationsServiceConnector.addCoffeeSiteServiceConnectionListener(this);
        if (bindService(new Intent(this, CoffeeSiteLoadOperationsService.class),
                coffeeSiteLoadOperationsServiceConnector, Context.BIND_AUTO_CREATE)) {
            mShouldUnbindCoffeeSiteLoadOperationsService = true;
        } else {
            Log.e(TAG, "Error: The requested 'CoffeeSiteLoadOperationsService' service doesn't " +
                    "exist, or this client isn't allowed access to it.");
        }
    }

    @Override
    public void onCoffeeSiteServiceConnected() {
        if (coffeeSiteLoadOperationsServiceConnector.getCoffeeSiteService() != null) {
            coffeeSiteLoadOperationsService = coffeeSiteLoadOperationsServiceConnector.getCoffeeSiteService();
            coffeeSiteLoadOperationsService.addLoadOperationsListener(this);
            if (Utils.isOnline(getApplicationContext())) {
                startNumberOfCoffeeSitesFromUserCall();
            }
        }
    }

    private void doUnbindCoffeeSiteLoadOperationsService() {
        if (mShouldUnbindCoffeeSiteLoadOperationsService) {
            if (coffeeSiteLoadOperationsService != null) {
                coffeeSiteLoadOperationsService.removeLoadOperationsListener(this);
            }
            // Release information about the service's state.
            coffeeSiteLoadOperationsServiceConnector.removeCoffeeSiteServiceConnectionListener(this);
            unbindService(coffeeSiteLoadOperationsServiceConnector);
            mShouldUnbindCoffeeSiteLoadOperationsService = false;
        }
    }


    public void startNumberOfCoffeeSitesFromUserCall() {
        if (Utils.isOnline(getApplicationContext())) {
            if (coffeeSiteLoadOperationsService != null && !numberOfCoffeeSitesCreatedByLoggedInUserChecked) {
//                showProgressbar();
                coffeeSiteLoadOperationsService.findNumberOfCoffeeSitesFromCurrentUser();
            }
        }
    }

    @Override
    public void onNumberOfCoffeeSiteFromLoggedInUserLoaded(int coffeeSitesNumber, String error) {
        hideProgressbar();
        if (error.isEmpty()) {
            numberOfCoffeeSitesCreatedByLoggedInUser = coffeeSitesNumber;
            numberOfCoffeeSitesCreatedByLoggedInUserChecked = true;
            userPreferencesHelper.putNumOfNotCanceledSites(numberOfCoffeeSitesCreatedByLoggedInUser);

            updateMyCoffeeSitesMenuItem();
        }
    }

    // ****** CoffeeSitesFoundService connection/disconnection ****** //

    /**
     * Service which provides number of CoffeeSites in the current search Range
     */
    private CoffeeSitesFoundService foundSitesService;
    private CoffeeSitesInRangeUpdateServiceConnector sitesInRangeUpdateServiceConnector;
    private boolean mShouldUpdateSitesInRangeUnbind;

    private void doBindSitesInRangeService() {
        // Attempts to establish a connection with the service. We use an
        // explicit class name because we want a specific service implementation,
        // that we know will be running in our own process
        // (and thus won't be supporting component replacement by other applications).
        sitesInRangeUpdateServiceConnector = new CoffeeSitesInRangeUpdateServiceConnector(this);
        if (bindService(new Intent(this, CoffeeSitesFoundService.class),
                sitesInRangeUpdateServiceConnector, Context.BIND_AUTO_CREATE)) {
            mShouldUpdateSitesInRangeUnbind = true;
        } else {
            Log.e(TAG, "Error: The requested 'CoffeeSitesInRangeUpdateService' service doesn't " +
                    "exist, or this client isn't allowed access to it.");
        }
    }

    public void doUnBindSitesInRangeService() {
        // Release information about the service's state.
        if (mShouldUpdateSitesInRangeUnbind) {
            unbindService(sitesInRangeUpdateServiceConnector);
            mShouldUpdateSitesInRangeUnbind = false;
        }
    }

    @Override
    public void onCoffeeSitesInRangeUpdateServiceConnected() {
        foundSitesService = sitesInRangeUpdateServiceConnector.getSitesInRangeUpdateService();

        if (foundSitesService != null) {
            numberOfCoffeeSitesInRangeModel = new FoundNumberOfCoffeeSitesViewModel(this);
            numberOfCoffeeSitesInRangeModel.setCoffeeSitesInRangeFoundService(foundSitesService);
            foundSitesService.addSitesFoundListener(numberOfCoffeeSitesInRangeModel);

            numberOfCoffeeSitesInRangeModel.getFoundNumberOfCoffeeSites().observe(this, new Observer<Integer>() {
                @Override
                public void onChanged(@Nullable final Integer numOfCoffeeSitesInRange) {
                    // Process found number of CoffeeSites in range
                    if (numOfCoffeeSitesInRange != null) {
                        processNumberOfSitesInRangeFound(numOfCoffeeSitesInRange);
                    }
                }
            });

            numberOfCoffeeSitesInRangeModel.getAllFoundNumbersOfCoffeeSites().observe(this, new Observer<Map<String, Integer>>() {
                @Override
                public void onChanged(@Nullable final Map<String, Integer> numOfAllCoffeeSitesInRanges) {
                    // Process found number of CoffeeSites in range
                    if (numOfAllCoffeeSitesInRanges != null) {
                        resetNumberOfSitesInDistancesViews();
                        updateNumberOfSitesInDistancesViews(numOfAllCoffeeSitesInRanges);
                    }
                }
            });
        }
    }


    public void processNumberOfSitesInRangeFound(Integer numOfCoffeeSites) {
        hideProgressbar();
        for (int i = searchDistances.length - 1; i >= 0; i--) {
            if (searchDistances[i].equals(String.valueOf(selectedSearchRange))) {
                numberOfCoffeeSitesInDistanceTextViews[i].setText((numOfCoffeeSites > 0) ? numOfCoffeeSites.toString() : "");
                numberOfCoffeeSitesInDistanceTextViews[i].setTextColor(getColor(R.color.modern_primary));
                numberOfCoffeeSitesInDistanceTextViews[i].setTypeface(null, Typeface.BOLD);
                numberOfCoffeeSitesInDistanceTextViews[i].setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            } else {
//                numberOfCoffeeSitesInDistanceTextViews[i].setText("");
                numberOfCoffeeSitesInDistanceTextViews[i].setTextColor(getColor(R.color.modern_on_surface_variant));
                numberOfCoffeeSitesInDistanceTextViews[i].setTypeface(null, Typeface.NORMAL);
                numberOfCoffeeSitesInDistanceTextViews[i].setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            }
        }
    }

    /**
     * Updates Vies to show how many CoffeeSites are in selectable distances
     */
    private void updateNumberOfSitesInDistancesViews(final Map<String, Integer> numOfAllCoffeeSitesInRanges) {
        for (int i = searchDistances.length - 1; i >= 0; i--) {
            if (numOfAllCoffeeSitesInRanges.get(searchDistances[i]) != null
                    && numOfAllCoffeeSitesInRanges.get(searchDistances[i]) > 0) {
                numberOfCoffeeSitesInDistanceCardViews[i].setStrokeColor(getColor(R.color.modern_on_surface_variant));
                numberOfCoffeeSitesInDistanceCardViews[i].setStrokeWidth(6);
                numberOfCoffeeSitesInDistanceTextViews[i].setText(numOfAllCoffeeSitesInRanges.get(searchDistances[i]).toString());
            }
        }
    }

    /**
     * Reset Vies to show how many CoffeeSites are in selectable distances
     */
    private void resetNumberOfSitesInDistancesViews() {
        for (int i = searchDistances.length - 1; i >= 0; i--) {
            numberOfCoffeeSitesInDistanceCardViews[i].setStrokeColor(getColor(R.color.modern_outline_variant));
            numberOfCoffeeSitesInDistanceCardViews[i].setStrokeWidth(3);
            numberOfCoffeeSitesInDistanceTextViews[i].setText("");
        }
    }


    /**
     * Shows/hides MenuItem myCoffeeSitesMenuItem according data saved in Preferences helpers
     * to allow/disallow user to open MyCoffeeSitesListActivity with CoffeeSites created by the user.
     */
    private void updateMyCoffeeSitesMenuItem() {
        DataForOfflineModePreferenceHelper offlineDataPreferenceHelper = new DataForOfflineModePreferenceHelper(getApplicationContext());
        MenuItem myCoffeeSitesMenuItem = mainToolbar.getMenu().size() > 1 ? mainToolbar.getMenu().findItem(R.id.action_my_coffeesites) : null;

        if (myCoffeeSitesMenuItem != null) {
            if (offlineDataPreferenceHelper.getDataSavedOfflineAvailable() || userPreferencesHelper.getNumOfNotCanceledSites() > 0) {
                myCoffeeSitesMenuItem.setVisible(true);
            } else {
                myCoffeeSitesMenuItem.setVisible(false);
            }
        }
    }

    /**************************************************************************/

    /**
     * Method to update color of location Accuracy indicator image according
     * current accuracy value.
     * <br>
     * If the accuracy is not known or too old, then it has default RED color
     * if the accuracy is known, but higher than GOOD_PRESNOST, then it has ORANGE (R.drawable.location_better) color
     * if the accuracy is known, and lower than GOOD_PRESNOST, then it has GREEN (R.drawable.location_good) color
     *
     * @param location
     */
    private void updateAccuracyIndicator(Location location) {
        Drawable locIndic = getDrawable(R.drawable.location_bad);
        if (location != null) {
            locIndic = getDrawable(R.drawable.location_better);

            if (location.getAccuracy() <= GOOD_PRESNOST) {
                locIndic = getDrawable(R.drawable.location_good);
            }
        }
        locationImageView.setBackground(locIndic);
    }

//    private void showLocationAccuracy(Location location) {
//        if (location != null && location.hasAccuracy()) {
//            setAccuracyTextColor(barvaBlack);
////            accuracy.setText("(\u00B1 " + Math.round(location.getAccuracy()) + " m)"); // not needed to show to user
//        } else {
//            setAccuracyTextColor(barvaRed);

    /// /            accuracy.setText("");
//        }
//    }
    @SuppressLint("RestrictedApi") // due to searchAutoComplete.setThreshold(2);
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        // Default do not show menu icon for going to MyCoffeeSitesListActivity
        menu.findItem(R.id.action_my_coffeesites).setVisible(false);

        // Default icon for this action
        menu.findItem(R.id.action_login).setIcon(ContextCompat.getDrawable(this, R.drawable.ic_account_circle_24px));

        // Setup menu icon with badge showing number of new CoffeeSites notification
        newSitesNotificationMenuItem = menu.findItem(R.id.new_sites_notification);

        View actionView = newSitesNotificationMenuItem.getActionView();
        textNotificationBellIconItemCount = (TextView) actionView.findViewById(R.id.notification_bell_badge);

        setupNotificationCountBadge();

        actionView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onOptionsItemSelected(newSitesNotificationMenuItem);
            }
        });

        // Get the SearchView (for searching sites in town) and set the searchable configuration
        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        SearchView searchView = (SearchView) menu.findItem(R.id.action_search_main).getActionView();

        // StaticCoffeeSitesListActivity is the activity to show result of searchView input
        searchView.setSearchableInfo(searchManager.getSearchableInfo(new ComponentName(this, StaticCoffeeSitesListActivity.class)));
        searchView.setQueryHint(getString(R.string.search_by_city_hint));
        searchView.setIconifiedByDefault(true); // iconify the widget; and expand after user's click

        TownNamesArrayAdapter townNamesArrayAdapter = new TownNamesArrayAdapter(getApplicationContext(), R.layout.suggestion);
        townNamesArrayAdapter.setNotifyOnChange(true);

        SearchView.SearchAutoComplete searchAutoComplete = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchAutoComplete.setTextSize(16);
        searchAutoComplete.setTextColor(getColorStateList(R.color.modern_field_text));
        searchAutoComplete.setHintTextColor(getColorStateList(R.color.modern_input_hint));
        searchAutoComplete.setDropDownBackgroundResource(R.drawable.modern_dropdown_background);
        searchAutoComplete.setThreshold(2);
        searchAutoComplete.setAdapter(townNamesArrayAdapter);

        searchAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
            // City name is selected from list
            String townName = parent.getItemAtPosition(position).toString();
            if (townName.length() > 1) {
                searchView.setQuery(townName, true);
                // handleSearchInTownIntent() follows in StaticCoffeeSiteActivity
            }
            Log.i(TAG, "Selected town: " + townName);
        });

        return true;
    }

    private void setupNotificationCountBadge() {
        if (textNotificationBellIconItemCount != null) {
            if (getNewSitesNotificationCount() == 0) {
                if (textNotificationBellIconItemCount.getVisibility() != View.GONE) {
                    textNotificationBellIconItemCount.setVisibility(View.GONE);
                }
            } else {
                textNotificationBellIconItemCount.setText(String.valueOf(Math.min(getNewSitesNotificationCount(), 99)));
                if (textNotificationBellIconItemCount.getVisibility() != View.VISIBLE) {
                    textNotificationBellIconItemCount.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        switch (item.getItemId()) {
            case R.id.new_sites_notification: {
                if (newNotificationCoffeeSiteURLs.size() > 1) {
                    Intent intent = new Intent(this, StaticCoffeeSitesListActivity.class);
                    intent.putStringArrayListExtra("newCoffeeSitesURLs", newNotificationCoffeeSiteURLs);
                    startActivity(intent);

                    newNotificationCoffeeSiteURL = "";
                    newNotificationCoffeeSiteURLs.clear();
                    setNewSitesNotificationCount(0);
                    setupNotificationCountBadge();
                    return true;
                }
                if (!notificationSubscriptionPreferencesHelper.getLatestReceivedUrl().isEmpty()
                        && getNewSitesNotificationCount() == 1) {
                    Intent intent = new Intent(this, CoffeeSiteDetailActivity.class);
                    intent.putExtra("coffeeSiteUrl", newNotificationCoffeeSiteURL);
                    startActivity(intent);

                    newNotificationCoffeeSiteURL = "";
                    newNotificationCoffeeSiteURLs.clear();
                    setNewSitesNotificationCount(0);
                    setupNotificationCountBadge();
                } else { // notification subscription setup
                    Intent i = new Intent(MainActivity.this, NewsSubscriptionActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
                return true;
            }

            case R.id.action_login:
                if (userAccountService != null && userAccountService.isUserLoggedIn()) {
                    openUserProfileActivity();
                } else {
                    openLoginActivity();
                }
                return true;
            case R.id.action_my_coffeesites:
                if (userAccountService != null && userAccountService.isUserLoggedIn()) {
                    goToMyCoffeeSitesActivity();
                }
                return true;
            case R.id.action_about:
                showAbout();
                return true;
            case R.id.action_offline_mode:
                openOfflineSettingsActivity();
                return true;
            case R.id.action_map:
                if (Utils.isOnline(getApplicationContext())) {
                    openMap();
                } else {
                    Utils.showMapNotAvailableIfNoInternetToast(getApplicationContext());
                }
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }


    /**
     * Starts MyCoffeeSitesListActivity
     */
    private void goToMyCoffeeSitesActivity() {
        Intent activityIntent = new Intent(this, MyCoffeeSitesListActivity.class);
        //activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        activityIntent.putExtra("myCoffeeSitesNumber", numberOfCoffeeSitesCreatedByLoggedInUser);
        activityIntent.putExtra("showListNotModifiedCoffeeSites", true);

        this.startActivity(activityIntent);
    }

    private void openCreateNewCoffeeSiteActivity() {
        Intent activityIntent = new Intent(this, CreateCoffeeSiteActivity.class);
        //activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        this.startActivity(activityIntent);
    }

    private void openLoginActivity() {
        if (Utils.isOnline(getApplicationContext())) {
            Intent activityIntent = new Intent(this, LoginActivity.class);
            activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            this.startActivity(activityIntent);
        } else {
            Utils.showNoInternetToast(getApplicationContext());
        }
    }

    private void openUserProfileActivity() {
        Intent activityIntent = new Intent(this, UserDataViewActivity.class);
        activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        activityIntent.putExtra("currentUserProfile", userAccountService.getLoggedInUser());
        this.startActivity(activityIntent);
    }

    private void openOfflineSettingsActivity() {
        Intent activityIntent = new Intent(this, OfflineModeSelectionActivity.class);
        activityIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // should run only one instance of the Activity
        activityIntent.putExtra("currentUserProfile", userAccountService.getLoggedInUser());
        this.startActivity(activityIntent);
    }


    private void showAbout() {
        Intent i = new Intent(this, AboutActivity.class);
        this.startActivity(i);
    }

    private void setupStatisticsCard() {
        statisticsPreferencesHelper = new StatisticsPrefencesHelper(this);
        statisticsCard = findViewById(R.id.statistics_news_card_view);
        statisticsProgressBar = findViewById(R.id.statistics_progress_bar);
        statisticsCard.setOnClickListener(this::onStatisticsClick);
        if (statisticsPreferencesHelper.hasSavedStatistics()) {
            try {
                Statistics stats = statisticsPreferencesHelper.getSavedStatistics();
                displayStatistics(stats, Integer.parseInt(stats.numOfSitesLastWeek));
            } catch (NumberFormatException e) {
                Log.e(TAG, "Invalid saved statistics", e);
            }
        }
    }

    /** Refresh the statistics on resume and when internet connectivity returns. */
    public void startReadStatistics() {
        if (isFinishing() || isDestroyed() || statisticsRequestInProgress) {
            return;
        }
        if (!Utils.isOnline(getApplicationContext())) {
            if (openLatestSitesAfterStatisticsLoad) {
                onReadStatisticsFailed();
            }
            return;
        }
        statisticsRequestInProgress = true;
        new ReadStatsAsyncTask(this).execute();
    }

    private void onStatisticsClick(View view) {
        if (!Utils.isOnline(getApplicationContext())) {
            Snackbar.make(view, R.string.toast_no_internet, Snackbar.LENGTH_LONG).show();
            return;
        }
        openLatestSitesAfterStatisticsLoad = true;
        statisticsProgressBar.setVisibility(VISIBLE);
        startReadStatistics();
    }

    /** Display the returned counts, store them for offline use and open the new-site list on request. */
    public void showAndSaveStatistics(Statistics stats) {
        statisticsRequestInProgress = false;
        if (isFinishing() || isDestroyed()) {
            return;
        }

        final int lastWeekCount;
        try {
            lastWeekCount = Integer.parseInt(stats.numOfSitesLastWeek);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid statistics received", e);
            onReadStatisticsFailed();
            return;
        }
        int previousCount = 0;
        try {
            previousCount = Integer.parseInt(statisticsPreferencesHelper.getNumOfSitesLastWeek());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid saved last-week statistics", e);
        }
        if (lastWeekCount > previousCount) {
            statisticsPreferencesHelper.putNumOfSitesLastWeekChanged(true);
        } else if (lastWeekCount == 0) {
            statisticsPreferencesHelper.putNumOfSitesLastWeekChanged(false);
        }
        statisticsPreferencesHelper.saveStatistics(stats);
        displayStatistics(stats, lastWeekCount);

        boolean openLatestSites = openLatestSitesAfterStatisticsLoad;
        openLatestSitesAfterStatisticsLoad = false;
        statisticsProgressBar.setVisibility(GONE);
        if (openLatestSites && lastWeekCount > 0
                && getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            if (Utils.isOnline(getApplicationContext())) {
                statisticsPreferencesHelper.putNumOfSitesLastWeekChanged(false);
                statisticsCard.setCardBackgroundColor(getColor(R.color.modern_surface_lowest));
                Intent intent = new Intent(this, StaticCoffeeSitesListActivity.class);
                intent.putExtra("daysBack", DAYS_BACK_FOR_LOAD_STATISTICS);
                startActivity(intent);
            } else {
                Snackbar.make(statisticsCard, R.string.toast_no_internet, Snackbar.LENGTH_LONG).show();
            }
        }
    }

    private void displayStatistics(Statistics stats, int lastWeekCount) {
        ((TextView) findViewById(R.id.all_sites_TextView)).setText(stats.numOfSites);
        ((TextView) findViewById(R.id.TodaySitesTextView)).setText(stats.numOfSitesToday);
        ((TextView) findViewById(R.id.AllSites7TextView)).setText(stats.numOfSitesLastWeek);
        TextView lastWeekLabel = findViewById(R.id.last7DaysLabelTextView);
        lastWeekLabel.setTextColor(getColor(lastWeekCount > 0
                ? R.color.modern_primary : R.color.modern_on_surface));
        statisticsCard.setCardBackgroundColor(getColor(statisticsPreferencesHelper.getNumOfSitesLastWeekChanged()
                ? R.color.modern_secondary_container : R.color.modern_surface_lowest));
    }

    /** Keep the previous counts visible if the refresh fails. */
    public void onReadStatisticsFailed() {
        statisticsRequestInProgress = false;
        final boolean clicked = openLatestSitesAfterStatisticsLoad;
        openLatestSitesAfterStatisticsLoad = false;
        if (isFinishing() || isDestroyed()) {
            return;
        }
        statisticsProgressBar.setVisibility(GONE);
        if (clicked && getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            Snackbar.make(statisticsCard, R.string.statistics_load_failed, Snackbar.LENGTH_LONG).show();
        }
    }

//    private void setAccuracyTextColor(int barva) {
//        accuracy.setTextColor(barva);
//    }

    /**
     *
     * Refreshes number of Coffee sites in different distances after internet becomes available, see {@link NetworkStateReceiver}
     */
    public synchronized void startReadingNumberOfSitesInRanges() {
        if (locationService != null) {
//            showProgressbar();
            numberOfCoffeeSitesInRangeModel.setCurrentLocationAndSearchDistance(locationService.getCurrentLatLng(), selectedSearchRange, searchRanges, "");
        }
    }


    /**
     * Start MapsActivity
     */
    private void openMap() {
        if (location != null) {
            Intent mapIntent = new Intent(this, MapsActivity.class);
            mapIntent.putExtra("currentLong", location.getLongitude());
            mapIntent.putExtra("currentLat", location.getLatitude());
            startActivity(mapIntent);
        }
    }

    public void onSearchCoffeeClick(View view) {
        if (location == null) {
            return;
        }

        mainButtonClicked = true;

        if (Utils.isOnline(getApplicationContext()) || Utils.offlineDataAvailable(getApplicationContext())) {
            Intent csListIntent = new Intent(this, FoundCoffeeSitesListActivity.class);
            csListIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            csListIntent.putExtra("latLongFrom", new LatLng(location.getLatitude(), location.getLongitude()));
            csListIntent.putExtra("searchRange", selectedSearchRange);
            csListIntent.putIntegerArrayListExtra("searchRanges", (ArrayList<Integer>) searchRanges);
            csListIntent.putExtra("coffeeSort", "");

            startActivity(csListIntent);
        } else {
            Snackbar mySnackbar = Snackbar.make(view, R.string.toast_no_internet_no_offline_data, Snackbar.LENGTH_LONG);
            mySnackbar.show();
        }
    }

    protected void requestPermission(String permissionType, int requestCode) {
        int permission = ContextCompat.checkSelfPermission(this, permissionType);

        if (permission != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permissionType}, requestCode);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case LOCATION_REQUEST_CODE: {
                if (grantResults.length == 0
                        || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "Je vyžadován přístup k poloze.", Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    /**
     * Setup locationService listeners and RecyclerView which also
     * requires locationService to be activated/connected.
     */
    @Override
    public void onLocationServiceConnected() {
        super.onLocationServiceConnected();
        hideProgressbar();

        if (locationService != null) {
            location = locationService.getPosledniPozice(LAST_PRESNOST, MAX_STARI_DAT);
            locationService.addPropertyChangeListener(this);
            updateAccuracyIndicator(location);
            startReadingNumberOfSitesInRanges();
            searchKafeButton.setEnabled(location != null);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        startReadStatistics();

        // Read number of CoffeeSites created by current user to show/hide menu icon to open list of MyCoffeeSitesActivity
        startNumberOfCoffeeSitesFromUserCall();

        updateMyCoffeeSitesMenuItem();

        resetNumberOfSitesInDistancesViews();

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            return;
        }

        if (locationService == null) {
            forceRebindLocationService();
            updateAccuracyIndicator(null);
            searchKafeButton.setEnabled(false);
            doBindCoffeeSiteLoadOperationsService();
            return;
        }

        locationService.addPropertyChangeListener(this);
        location = locationService.getPosledniPozice(LAST_PRESNOST, MAX_STARI_DAT);

        updateAccuracyIndicator(location);

        searchKafeButton.setEnabled(location != null);

        startReadingNumberOfSitesInRanges();

        doBindCoffeeSiteLoadOperationsService();
    }

    @Override
    protected void onPause() {
        super.onPause();
        openLatestSitesAfterStatisticsLoad = false;
        statisticsProgressBar.setVisibility(GONE);
        searchKafeButton.setEnabled(false);
        // Kontrola opravneni
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            return;
        }
        if (locationService != null) {
            locationService.removePropertyChangeListener(this);
        }

        doUnbindCoffeeSiteLoadOperationsService();
    }

    @Override
    protected void onStart() {
        super.onStart();

        // UserAccountService service connection first. CoffeeSiteLoadOperationsService next in the onResume()
        doBindUserAccountService();

        IntentFilter filter = new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        registerReceiver(networkChangeStateReceiver, filter);
        if (foundSitesService != null) {
            foundSitesService.addSitesFoundListener(numberOfCoffeeSitesInRangeModel);
        }
    }

    @Override
    protected void onStop() {
        // stop main button text animation
        // mainButtonTextColorAnimation.cancel();
//        searchKafeButton.setTextColor(Color.WHITE);

        numberOfCoffeeSitesCreatedByLoggedInUserChecked = false;
        unregisterReceiver(networkChangeStateReceiver);
        doUnbindUserAccountService();
        if (foundSitesService != null) {
            foundSitesService.removeSitesFoundListener(numberOfCoffeeSitesInRangeModel);
        }
        super.onStop();
    }


    @Override
    protected void onDestroy() {
        if (locationService != null) {
            locationService.removeAllLocationChangeListeners();
        }
//        foundSitesService.removeSitesFoundListener(numberOfCoffeeSitesInRangeModel);
        doUnBindSitesInRangeService();
        doUnbindCoffeeSiteEntitiesService();
        super.onDestroy();
    }


    /**
     * Change of location detected, update all what should be updated, i.e.
     * accuracy indicator.
     *
     * @param evt
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (firstLocationDetection) { // prvni platna detekce polohy
            firstLocationDetection = false;
//            setAccuracyTextColor(barvaBlack);
        }

        if (locationService != null) {
            location = locationService.getCurrentLocation();
//            showLocationAccuracy(location);
            updateAccuracyIndicator(location);
            // Setup searchKafeButton text and start to animate it, if it is not animating yet
            // this highlights the button to user
            searchKafeButton.setEnabled(true);
//            searchKafeButton.setText(Html.fromHtml("VYHLEDAT<br><small>" + searchRangeString + "</small>"));
            searchKafeButton.setText(R.string.main_act_search_button_kava_label);

//            if (!mainButtonTextColorAnimation.isRunning() && !mainButtonClicked) {
//                startAnimateButtonText(mainButtonTextColorAnimation);
//            }
        }
    }

    // ** UserLogin Service connection/disconnection ** //

    protected UserAccountService userAccountService;
    private UserAccountServiceConnector userAccountServiceConnector;

    // Don't attempt to unbind from the service unless the client has received some
    // information about the service's state.
    private boolean mShouldUnbindUserLoginService;

    private void doBindUserAccountService() {
        // Attempts to establish a connection with the service.  We use an
        // explicit class name because we want a specific service
        // implementation that we know will be running in our own process
        // (and thus won't be supporting component replacement by other applications).
        userAccountServiceConnector = new UserAccountServiceConnector();
        userAccountServiceConnector.addUserAccountServiceConnectionListener(this);
        if (bindService(new Intent(this, UserAccountService.class),
                userAccountServiceConnector, Context.BIND_AUTO_CREATE)) {
            mShouldUnbindUserLoginService = true;
        } else {
            Log.e(TAG, "Error: The requested 'UserAccountService' service doesn't " +
                    "exist, or this client isn't allowed access to it.");
        }
    }

    @Override
    public void onUserAccountServiceConnected() {
        userAccountService = userAccountServiceConnector.getUserLoginService();
        evaluateLoginMenuIcon();
        if (userAccountService.isUserLoggedIn()) {
            updateMyCoffeeSitesMenuItem();
        }
    }

    /**
     * Evaluates what login icon is shown according userAccountService
     * If user is logged in, show green icon, otherwise black.
     */
    private void evaluateLoginMenuIcon() {
        MenuItem userAccountMenuItem = mainToolbar.getMenu().size() > 0 ? mainToolbar.getMenu().findItem(R.id.action_login) : null;
        if (userAccountMenuItem != null) {
            if (userAccountService != null && userAccountService.isUserLoggedIn()) {
                userAccountMenuItem.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_account_circle_color_24px));
            } else {
                userAccountMenuItem.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_account_circle_24px));
            }
        }
    }


    /**
     * Helper method. Not used currently, but ready for the future, if there would be a long running job
     */

    public void showProgressbar() {
        mainActivityProgressBar.setVisibility(VISIBLE);
    }

    /**
     * Helper method ...
     */
    public void hideProgressbar() {
        mainActivityProgressBar.setVisibility(GONE);
    }

    public void enableFab(boolean isEnabled) {
        fab.setVisibility(isEnabled ? VISIBLE : GONE);
    }

    private void doUnbindUserAccountService() {

        if (mShouldUnbindUserLoginService) {
            // Release information about the service's state.
            userAccountServiceConnector.removeUserAccountServiceConnectionListener(this);
            unbindService(userAccountServiceConnector);
            mShouldUnbindUserLoginService = false;
        }
    }


    /**
     * Zatim pomocna metoda k ziskani Firebase tokenu pro aktualni zarizeni - inicializace Firebase
     */
    private void getFirebaseToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Fetching FCM registration token failed: ", task.getException());
                        return;
                    }

                    // onNewToken is not called again for an existing registration.
                    notificationSubscriptionPreferencesHelper.putFirebaseToken(task.getResult());
                });
    }

    /**
     * Pomocna metoda k vypsani aktualniho Firebase token, ulozeneho v NotificationSubscriptionPreferencesHelper,
     * do logu
     */
//    private void showCurrentFirebaseToken() {
//        NotificationSubscriptionPreferencesHelper preferencesHelper = new NotificationSubscriptionPreferencesHelper(this);
//        Log.i(TAG, "Current firebase token: " + preferencesHelper.getFirebaseToken());
//    }
    private static List<Integer> convertToIntList(String[] numbers) {
        List<Integer> intList = new ArrayList<>();
        for (String number : numbers) {
            intList.add(Integer.parseInt(number));
        }
        return intList;
    }
}
