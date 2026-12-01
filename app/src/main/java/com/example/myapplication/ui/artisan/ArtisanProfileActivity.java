package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityArtisanProfileBinding;
import com.example.myapplication.ui.adapters.ProfilePagerAdapter;
import com.example.myapplication.ui.common.SettingsActivity;
import com.example.myapplication.ui.shop.HomeActivity;
import com.google.android.material.tabs.TabLayoutMediator;

public class ArtisanProfileActivity extends AppCompatActivity {

    private ActivityArtisanProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityArtisanProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionManager session = new SessionManager(this);
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        int currentUserId = db.getUserId(session.getUserEmail());
        int artisanId = getIntent().getIntExtra("ARTISAN_ID", 0);

        if (artisanId == 0) {
            artisanId = currentUserId;
        }

        boolean isOwnProfile = (artisanId == currentUserId);
        String userRole = session.getUserRole();

        // FAB visibility
        if (isOwnProfile && "ARTISAN".equalsIgnoreCase(userRole)) {
            binding.btnAddProductGlobal.setVisibility(View.VISIBLE);
        } else {
            binding.btnAddProductGlobal.setVisibility(View.GONE);
        }

        // Edit Profile button visibility
        if (isOwnProfile) {
            binding.profileHeader.btnEditProfile.setVisibility(View.VISIBLE);
        } else {
            binding.profileHeader.btnEditProfile.setVisibility(View.GONE);
        }

        DatabaseHelper.ArtisanProfileData artisanData = db.getArtisanById(artisanId);
        if (artisanData != null) {
            if (artisanData.shopName != null && !artisanData.shopName.isEmpty()) {
                binding.profileHeader.tvName.setText(artisanData.shopName);
            }
            if (artisanData.businessType != null && !artisanData.businessType.isEmpty()) {
                binding.profileHeader.tvTag.setText(artisanData.businessType);
            }
            if (artisanData.location != null && !artisanData.location.isEmpty()) {
                binding.profileHeader.tvLocation.setText("📍 " + artisanData.location);
            } else if (artisanData.phone != null && !artisanData.phone.isEmpty()) {
                binding.profileHeader.tvLocation.setText("📍 Tunis - " + artisanData.phone);
            }
        } else {
            String artisanName = getIntent().getStringExtra("ARTISAN_NAME");
            if (artisanName != null) {
                binding.profileHeader.tvName.setText(artisanName);
            }
        }

        ProfilePagerAdapter pagerAdapter = new ProfilePagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0: tab.setText("Products"); break;
                        case 1: tab.setText("Reviews"); break;
                        case 2: tab.setText("About"); break;
                    }
                }
        ).attach();

        binding.btnAddProductGlobal.setOnClickListener(v -> {
            binding.viewPager.setCurrentItem(0, true);
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("f0");
            if (fragment instanceof ProductsFragment) {
                ((ProductsFragment) fragment).openAddProductDialog();
            }
        });

        if (isOwnProfile) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_my_shop);
        } else {
            binding.bottomNavigation.getMenu().setGroupCheckable(0, false, true);
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_my_shop) {
                if (!isOwnProfile) {
                    Intent intent = new Intent(this, ArtisanProfileActivity.class);
                    intent.putExtra("ARTISAN_ID", currentUserId);
                    startActivity(intent);
                    finish();
                }
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(this, ArtisanOrdersActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_home) {
                Intent intent;
                if ("ARTISAN".equalsIgnoreCase(userRole)) {
                    intent = new Intent(this, ArtisanHomeActivity.class);
                } else {
                    intent = new Intent(this, HomeActivity.class);
                }
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }
}
