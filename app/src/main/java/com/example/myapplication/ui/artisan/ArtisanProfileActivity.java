package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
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

        String artisanName = getIntent().getStringExtra("ARTISAN_NAME");
        if (artisanName != null) {
            binding.profileHeader.tvName.setText(artisanName);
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

        binding.bottomNavigation.setSelectedItemId(R.id.nav_my_shop);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_my_shop) {
                return true;
            } else if (itemId == R.id.nav_home) {
                SessionManager sessionManager = new SessionManager(this);
                String role = sessionManager.getUserRole();
                Intent intent;
                if ("ARTISAN".equalsIgnoreCase(role)) {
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