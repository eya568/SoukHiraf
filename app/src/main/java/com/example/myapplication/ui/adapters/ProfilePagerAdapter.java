package com.example.myapplication.ui.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.myapplication.ui.artisan.AboutFragment;
import com.example.myapplication.ui.artisan.ProductsFragment;
import com.example.myapplication.ui.artisan.ReviewsFragment;

/**
 * ViewPager2 FragmentStateAdapter powering the artisan profile tabbed interface.
 * Manages 3 tabs: Tab 0 (Products), Tab 1 (Reviews), and Tab 2 (About).
 */
public class ProfilePagerAdapter extends FragmentStateAdapter {

    public ProfilePagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Return the correct fragment based on the tab index
        switch (position) {
            case 0:
                return new ProductsFragment();
            case 1:
                return new ReviewsFragment();
            case 2:
                return new AboutFragment();
            default:
                return new ProductsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3; // We have 3 tabs: Products, Reviews, About
    }
}
