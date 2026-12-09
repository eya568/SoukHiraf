package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityArtisanProfileBinding;
import com.example.myapplication.ui.adapters.ProfilePagerAdapter;
import com.example.myapplication.ui.common.EditProfileActivity;
import com.example.myapplication.util.NavigationUtils;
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
            binding.profileHeader.btnEditProfile.setOnClickListener(v -> {
                Intent intent = new Intent(this, EditProfileActivity.class);
                startActivity(intent);
            });
        } else {
            binding.profileHeader.btnEditProfile.setVisibility(View.GONE);
        }

        loadProfileData();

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

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_my_shop);
    }

    private void loadProfileData() {
        SessionManager session = new SessionManager(this);
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        int currentUserId = db.getUserId(session.getUserEmail());
        int artisanId = getIntent().getIntExtra("ARTISAN_ID", 0);
        if (artisanId == 0) artisanId = currentUserId;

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
            if (artisanData.profileImage != null && !artisanData.profileImage.trim().isEmpty()) {
                Glide.with(this)
                        .load(artisanData.profileImage)
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.placeholder_image)
                        .into(binding.profileHeader.ivProfile);
            }
        } else {
            String artisanName = getIntent().getStringExtra("ARTISAN_NAME");
            if (artisanName != null) {
                binding.profileHeader.tvName.setText(artisanName);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }
}
