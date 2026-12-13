package cz.fungisoft.coffeecompass2.activity.ui.comments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;

import cz.fungisoft.coffeecompass2.R;
import cz.fungisoft.coffeecompass2.activity.BaseActivity;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.services.UserAccountService;
import cz.fungisoft.coffeecompass2.services.UserAccountServiceConnector;
import cz.fungisoft.coffeecompass2.services.interfaces.UserAccountServiceConnectionListener;
import cz.fungisoft.coffeecompass2.utils.Utils;

/** Android service/dialog integration for the Compose comments screen. */
public class CommentsListActivity extends BaseActivity
        implements UserAccountServiceConnectionListener,
                   EnterCommentAndRatingDialogFragment.CommentAndRatingDialogListener,
                   DeleteCommentDialogFragment.DeleteCommentDialogListener {
    private static final String TAG = "CommentsListActivity";
    private static final String EDITOR_TAG = "EnterCommentAndRatingDialogFragment";
    private static final String DELETE_TAG = "Delete comment dialog";
    private static final String COMMENT_ID = "commentId";

    private CommentsViewModel viewModel;
    private UserAccountService userAccountService;
    private UserAccountServiceConnector userAccountServiceConnector;
    private boolean shouldUnbind;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CoffeeSite site = getIntent().getParcelableExtra("site");
        if (site == null) {
            Log.e(TAG, "Cannot show comments without a coffee site.");
            finish();
            return;
        }
        viewModel = new ViewModelProvider(this, CommentsViewModel.factory(getApplication()))
                .get(CommentsViewModel.class);
        viewModel.initialize(site, Utils.isOfflineModeOn(this));
        CommentsComposeContent.install(this, viewModel.getState(), site.getName(),
                () -> getOnBackPressedDispatcher().onBackPressed(),
                () -> viewModel.requestEditor(null, userAccountService, Utils.isOnline(this)),
                id -> viewModel.requestEditor(id, userAccountService, Utils.isOnline(this)),
                id -> viewModel.requestDelete(id, userAccountService));
        viewModel.getEvents().observe(this, this::handleEvent);
        bindUserAccountService();
    }

    private void handleEvent(CommentsUiEvent event) {
        if (event == null || getSupportFragmentManager().isStateSaved() || !event.consume()) { return; }
        if (event.getError() != null) {
            Log.e(TAG, "Comments request failed: " + event.getError());
            Toast.makeText(this, event.getError(), Toast.LENGTH_SHORT).show();
        }
        switch (event.getType()) {
            case EDITOR:
                if (getSupportFragmentManager().findFragmentByTag(EDITOR_TAG) == null) {
                    EnterCommentAndRatingDialogFragment dialog = newDialogInstance(
                            event.getStars(), event.getText());
                    dialog.getArguments().putString(COMMENT_ID, event.getCommentId());
                    dialog.show(getSupportFragmentManager(), EDITOR_TAG);
                }
                break;
            case CONFIRM_DELETE:
                if (getSupportFragmentManager().findFragmentByTag(DELETE_TAG) == null) {
                    DeleteCommentDialogFragment dialog = new DeleteCommentDialogFragment();
                    Bundle args = new Bundle();
                    args.putString(COMMENT_ID, event.getCommentId());
                    dialog.setArguments(args);
                    dialog.show(getSupportFragmentManager(), DELETE_TAG);
                }
                break;
            case LOGIN_REQUIRED:
                Snackbar.make(findViewById(android.R.id.content), R.string.comments_only_for_registered_user,
                        Snackbar.LENGTH_LONG).show();
                break;
            case NO_INTERNET:
                Utils.showNoInternetToast(this);
                break;
            case ERROR:
                break; // The error was displayed above.
        }
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        if (viewModel != null) {
            updateSession();
            handleEvent(viewModel.getEvents().getValue());
        }
    }

    @Override
    public void onSaveUpdateCommentDialogPositiveClick(EnterCommentAndRatingDialogFragment dialog) {
        viewModel.submit(dialog.requireArguments().getString(COMMENT_ID), dialog.getCommentAndStars(),
                userAccountService, Utils.isOnline(this));
    }

    @Override
    public void onDeleteCommentDialogPositiveClick(DeleteCommentDialogFragment dialog) {
        viewModel.delete(dialog.requireArguments().getString(COMMENT_ID),
                userAccountService, Utils.isOnline(this));
    }

    /** Existing XML editor and rating cups remain unchanged. */
    public static EnterCommentAndRatingDialogFragment newDialogInstance(int stars, String text) {
        EnterCommentAndRatingDialogFragment dialog = new EnterCommentAndRatingDialogFragment();
        Bundle args = new Bundle();
        args.putInt("numOfStars", stars);
        args.putString("commentText", text);
        args.putBoolean("commentEditable", true);
        dialog.setArguments(args);
        return dialog;
    }

    private void bindUserAccountService() {
        userAccountServiceConnector = new UserAccountServiceConnector();
        userAccountServiceConnector.addUserAccountServiceConnectionListener(this);
        shouldUnbind = bindService(new Intent(this, UserAccountService.class),
                userAccountServiceConnector, Context.BIND_AUTO_CREATE);
        if (!shouldUnbind) { Log.e(TAG, "Could not bind UserAccountService."); }
    }

    @Override
    public void onUserAccountServiceConnected() {
        userAccountService = userAccountServiceConnector.getUserLoginService();
        updateSession();
    }

    private void updateSession() {
        // During Activity recreation keep the retained state until the new binding is ready.
        if (userAccountService != null) {
            viewModel.setUserName(userAccountService.isUserLoggedIn()
                    ? userAccountService.getLoggedInUser().getUserName() : null);
        }
    }

    @Override
    protected void onDestroy() {
        if (userAccountServiceConnector != null) {
            userAccountServiceConnector.removeUserAccountServiceConnectionListener(this);
            if (shouldUnbind) { unbindService(userAccountServiceConnector); }
        }
        super.onDestroy();
    }

}
