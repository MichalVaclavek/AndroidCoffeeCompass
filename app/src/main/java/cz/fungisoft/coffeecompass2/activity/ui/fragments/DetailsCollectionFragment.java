package cz.fungisoft.coffeecompass2.activity.ui.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import cz.fungisoft.coffeecompass2.R;
import cz.fungisoft.coffeecompass2.activity.data.model.LoggedInUser;
import cz.fungisoft.coffeecompass2.entity.CoffeeSite;
import cz.fungisoft.coffeecompass2.entity.CoffeeSiteMovable;

/**
 * Fragment containing child fragments {@link CoffeeSiteDetailFragment} and {@link CoffeeSiteImageFragment},
 * to be inserted into {@link CoffeeSiteDetailActivity}.
 */
public class DetailsCollectionFragment extends Fragment {

    // When requested, this adapter returns a CoffeeSiteDetailFragment,
    // or CoffeeSiteImageFragment
    CoffeeSiteDetailsTabsAdapter coffeeSiteDetailsTabsAdapter;
    ViewPager2 viewPager;

    private CoffeeSite coffeeSite;

    private boolean showImageFirstRequest = false;


    @Override
    public void onStart() {
        super.onStart();
        getView().setBackgroundColor(Color.TRANSPARENT);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Bundle bundle = getArguments();
        if (bundle != null) {
            coffeeSite = bundle.getParcelable(CoffeeSiteDetailsTabsAdapter.ARG_OBJECT_FRAGMENT);
            if (coffeeSite != null && !(coffeeSite instanceof CoffeeSiteMovable)) {
                coffeeSite = new CoffeeSiteMovable(coffeeSite);
            }
            showImageFirstRequest = bundle.getBoolean("showImageFirst");
        }
        return inflater.inflate(R.layout.details_fragments_collection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        coffeeSiteDetailsTabsAdapter = new CoffeeSiteDetailsTabsAdapter(this, coffeeSite);
        viewPager = view.findViewById(R.id.details_pager);
        viewPager.setAdapter(coffeeSiteDetailsTabsAdapter);

        // TODO? - not working yet ??
        if (showImageFirstRequest) {
            viewPager.setCurrentItem(1);
        }

        TabLayout tabLayout = view.findViewById(R.id.tab_layout);
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(position == 0 ? "detaily" : "foto")
        ).attach();
    }

    public void setCoffeeSite(CoffeeSite csm) {
        this.coffeeSite = csm;
        if (coffeeSiteDetailsTabsAdapter != null) {
            coffeeSiteDetailsTabsAdapter.setCoffeeSite(csm);
        }
    }

    public void setCurrentUser( LoggedInUser currentUser) {
        if (coffeeSiteDetailsTabsAdapter != null) {
            coffeeSiteDetailsTabsAdapter.setCurrentUser(currentUser);
        }
    }

}
