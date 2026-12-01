package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityShopOwnerProfileBinding;
import com.example.myapplication.ui.artisan.ArtisanHomeActivity;
import com.example.myapplication.ui.common.SettingsActivity;

public class ShopOwnerProfileActivity extends AppCompatActivity {

    private ActivityShopOwnerProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShopOwnerProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionManager session = new SessionManager(this);
        String email = session.getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        int userId = db.getUserId(email);
        DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);

        if (ownerData != null) {
            // Shop Name
            if (ownerData.shopName != null && !ownerData.shopName.isEmpty()) {
                binding.tvShopName.setText(ownerData.shopName);
            } else if (ownerData.firstName != null && !ownerData.firstName.isEmpty()) {
                String fullName = ownerData.firstName + (ownerData.lastName != null ? " " + ownerData.lastName : "");
                binding.tvShopName.setText(fullName);
            }

            // Business Type
            if (ownerData.businessType != null && !ownerData.businessType.isEmpty()) {
                binding.tvBusinessType.setText(ownerData.businessType);
            }

            // Location
            if (ownerData.location != null && !ownerData.location.isEmpty()) {
                binding.tvLocation.setText("📍 " + ownerData.location);
            }

            // Bio
            if (ownerData.bio != null && !ownerData.bio.isEmpty()) {
                binding.tvBio.setText(ownerData.bio);
            }

            // Sourcing Preferences (from sign up)
            if (ownerData.sourcing != null && !ownerData.sourcing.isEmpty()) {
                binding.tvSourcing.setText(ownerData.sourcing);
            }

            // Phone
            if (ownerData.phone != null && !ownerData.phone.isEmpty()) {
                binding.tvPhone.setText("📱 Phone: " + ownerData.phone);
            }
        }

        if (email != null && !email.isEmpty()) {
            binding.tvEmail.setText("✉️ Email: " + email);
        }

        binding.bottomNavigation.setSelectedItemId(R.id.nav_my_shop);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_my_shop) {
                return true;
            } else if (itemId == R.id.nav_home) {
                String role = session.getUserRole();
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
