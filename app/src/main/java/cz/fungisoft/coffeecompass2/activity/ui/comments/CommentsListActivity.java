package cz.fungisoft.coffeecompass2.activity.ui.comments;

import static android.view.View.GONE;
import static android.view.View.TEXT_ALIGNMENT_CENTER;
import static android.view.View.TEXT_ALIGNMENT_TEXT_START;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import cz.fungisoft.coffeecompass2.R;
import cz.fungisoft.coffeecompass2.activity.BaseActivity;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.entity.Comment;
import cz.fungisoft.coffeecompass2.services.UserAccountService;
import cz.fungisoft.coffeecompass2.services.UserAccountServiceConnector;
import cz.fungisoft.coffeecompass2.services.interfaces.UserAccountServiceConnectionListener;
import cz.fungisoft.coffeecompass2.utils.Utils;

/** XML rendering and Android service/dialog integration for the comments screen. */
public class CommentsListActivity extends BaseActivity
        implements UserAccountServiceConnectionListener,
                   EnterCommentAndRatingDialogFragment.CommentAndRatingDialogListener,
                   DeleteCommentDialogFragment.DeleteCommentDialogListener {
    private static final String TAG = "CommentsListActivity";
    private static final String EDITOR_TAG = "EnterCommentAndRatingDialogFragment";
    private static final String DELETE_TAG = "Delete comment dialog";
    private static final String COMMENT_ID = "commentId";

    private CommentsViewModel viewModel;
    private CommentItemRecyclerViewAdapter recyclerViewAdapter;
    private ProgressBar commentActionsProgressBar;
    private FloatingActionButton newCommentButton;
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
        setContentView(R.layout.activity_comments);
        viewModel = new ViewModelProvider(this, CommentsViewModel.factory(getApplication()))
                .get(CommentsViewModel.class);
        commentActionsProgressBar = findViewById(R.id.comments_progressBar);
        Toolbar toolbar = findViewById(R.id.comments_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.comments_title);
            getSupportActionBar().setSubtitle(site.getName());
        }

        RecyclerView recyclerView = findViewById(R.id.commentsList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recyclerViewAdapter = new CommentItemRecyclerViewAdapter(this);
        recyclerView.setAdapter(recyclerViewAdapter);
        newCommentButton = findViewById(R.id.fab_new_comment);
        newCommentButton.setOnClickListener(view ->
                viewModel.requestEditor(null, userAccountService, Utils.isOnline(this)));

        viewModel.initialize(site, Utils.isOfflineModeOn(this));
        viewModel.getState().observe(this, this::render);
        viewModel.getEvents().observe(this, this::handleEvent);
        bindUserAccountService();
    }

    private void render(CommentsUiState state) {
        recyclerViewAdapter.setState(state);
        commentActionsProgressBar.setVisibility(state.isBusy() ? VISIBLE : GONE);
        // Preserve the online FAB for guests; tapping it explains that login is required.
        newCommentButton.setVisibility(state.isOffline() ? GONE : VISIBLE);
        newCommentButton.setEnabled(!state.isBusy());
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
                Snackbar.make(newCommentButton, R.string.comments_only_for_registered_user,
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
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

    /* *********** RecyclerViewAdapter for Comments list ************* */

    public static class CommentItemRecyclerViewAdapter extends RecyclerView.Adapter<CommentItemRecyclerViewAdapter.ViewHolder> {

        private List<Comment> mValues;
        private final CommentsListActivity parenActivity;

        private CommentsUiState state;

         CommentItemRecyclerViewAdapter(CommentsListActivity parenActivity) {
             this.parenActivity = parenActivity;
        }

        @NotNull
        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.comment_list_content, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(final ViewHolder holder, int position) {

            if (getItemCount() > 0) {
                if (state.getStatus() == CommentsUiState.Status.EMPTY) {
                    hideRatingSigns(holder);
                    hideNameAndDate(holder);
                    hideButtons(holder);

                    holder.commentTextView.setTypeface(holder.commentTextView.getTypeface(), Typeface.ITALIC);
                    holder.commentTextView.setTextAlignment(TEXT_ALIGNMENT_CENTER);
                    holder.commentTextView.setText(R.string.no_comments_available);
                } else {

                    final Comment item = mValues.get(position);

                    showRatingSigns(holder);
                    showNameAndDate(holder);

                    holder.commentTextView.setTypeface(holder.commentTextView.getTypeface(), Typeface.NORMAL);
                    holder.commentTextView.setTextAlignment(TEXT_ALIGNMENT_TEXT_START);
                    holder.commentTextView.setText(item.getText());
                    holder.itemView.setTag(item);

                    // First clear all ratings signs - show 'empty'
                    // Set all cups empty first
                    for (ImageView ratingImageView : holder.starsImageView) {
                        ratingImageView.setImageDrawable(this.parenActivity.getDrawable(R.drawable.cup_rating_empty_4));
                    }
                    // Inserts dots/icons of current user's rating
                    for (int i = Math.min(item.getStarsFromUser(), holder.starsImageView.size()) - 1; i >= 0; i--) {
                        holder.starsImageView.get(i).setImageDrawable(this.parenActivity.getDrawable(R.drawable.cup_rating_grey_full_5));
                    }

                    View.OnClickListener editCommentClickListener = view ->
                            parenActivity.viewModel.requestEditor(item.getId(),
                                    parenActivity.userAccountService, Utils.isOnline(parenActivity));

                    if (state != null && state.canModify(item)) {
                        showButtons(holder);
                        // user name is not needed if this is user's comment as user can see buttons to edit, hide the user name
                        // to save some space used by edit/deleteUser comment icons
                        holder.userText.setText("");
                        holder.dateText.setText(item.getCreatedOnString());
                        holder.dateText.setTypeface(holder.dateText.getTypeface(), Typeface.BOLD_ITALIC);
                        //holder.commentTextView.setOnClickListener(editCommentClickListener);
                        holder.editButtonIcon.setOnClickListener(editCommentClickListener);
                    } else {
                        hideButtons(holder);
                        holder.userText.setText(item.getUserName());
                        holder.userText.setTypeface(holder.userText.getTypeface(), Typeface.BOLD_ITALIC);
                        holder.dateText.setText( item.getCreatedOnString());
                        holder.dateText.setTypeface(holder.dateText.getTypeface(), Typeface.ITALIC);
                    }

                    holder.deleteButtonIcon.setOnClickListener(
                            new OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    parenActivity.viewModel.requestDelete(item.getId(),
                                            parenActivity.userAccountService);
                                }
                            }
                    );
                }
            }
        }

        private void hideRatingSigns(ViewHolder holder) {
            holder.commentRatingLabel.setVisibility(GONE);
            for (ImageView starView : holder.starsImageView) {
                starView.setVisibility(GONE);
            }
        }

        private void showRatingSigns(ViewHolder holder) {
            holder.commentRatingLabel.setVisibility(VISIBLE);
            for (ImageView starView : holder.starsImageView) {
                starView.setVisibility(VISIBLE);
            }
        }

        private void hideNameAndDate(ViewHolder holder) {
            holder.userText.setVisibility(GONE);
            holder.dateText.setVisibility(GONE);
        }

        private void showNameAndDate(ViewHolder holder) {
            holder.userText.setVisibility(VISIBLE);
            holder.dateText.setVisibility(VISIBLE);
        }

        private void hideButtons(ViewHolder holder) {
            holder.deleteButtonIcon.setVisibility(GONE);
            holder.editButtonIcon.setVisibility(GONE);
            holder.deleteButtonIcon.setOnClickListener(null);
            holder.editButtonIcon.setOnClickListener(null);
        }

        private void showButtons(ViewHolder holder) {
            holder.deleteButtonIcon.setVisibility(VISIBLE);
            holder.editButtonIcon.setVisibility(VISIBLE);
        }

        @Override
        public int getItemCount() {
            if (state != null && state.getStatus() == CommentsUiState.Status.EMPTY) { return 1; }
            return (mValues != null) ? mValues.size() : 0;
        }

        public void setState(CommentsUiState state) {
            this.state = state;
            this.mValues = state.getComments();
            notifyDataSetChanged();
        }

        /**
        * Inner ViewHolder class for CommentItemRecyclerViewAdapter
        */
        static class ViewHolder extends RecyclerView.ViewHolder {

            final TextView userText;
            final TextView dateText;
            final TextView commentTextView;
            final LinearLayout commentAndRatingLayout;
            final TextView commentRatingLabel;

            final LinearLayout editAndDeleteIconLayout;
            final ImageView deleteButtonIcon;
            final ImageView editButtonIcon;

            final ImageView starRating1;
            final ImageView starRating2;
            final ImageView starRating3;
            final ImageView starRating4;
            final ImageView starRating5;

            final List<ImageView> starsImageView;


            ViewHolder(View view) {
                super(view);

                starsImageView = new ArrayList<>();

                userText = (TextView) view.findViewById(R.id.userNameTextView);
                dateText = (TextView) view.findViewById(R.id.dateTextView);
                commentTextView = (TextView) view.findViewById(R.id.commentText);
                commentRatingLabel = (TextView) view.findViewById(R.id.comment_rating_label);
                commentAndRatingLayout = (LinearLayout)  view.findViewById(R.id.user_comment_and_rating_linearlayout);

                editAndDeleteIconLayout = (LinearLayout)  view.findViewById(R.id.edit_delete_comment_images_linearlayout);
                deleteButtonIcon = (ImageView) view.findViewById(R.id.deleteIconImageView);
                editButtonIcon = (ImageView) view.findViewById(R.id.edit_comment_icon_imageview);

                starRating5 = (ImageView) view.findViewById(R.id.rating_imageView_5);
                starsImageView.add(starRating5);
                starRating4 = (ImageView) view.findViewById(R.id.rating_imageView_4);
                starsImageView.add(starRating4);
                starRating3 = (ImageView) view.findViewById(R.id.rating_imageView_3);
                starsImageView.add(starRating3);
                starRating2 = (ImageView) view.findViewById(R.id.rating_imageView_2);
                starsImageView.add(starRating2);
                starRating1 = (ImageView) view.findViewById(R.id.rating_imageView_1);
                starsImageView.add(starRating1);
            }
        }
    }

}
