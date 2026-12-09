package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityShopOwnerProfileBinding;
import com.example.myapplication.ui.common.EditProfileActivity;
import com.example.myapplication.util.NavigationUtils;

public class ShopOwnerProfileActivity extends AppCompatActivity {

    private ActivityShopOwnerProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShopOwnerProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (binding.btnEditProfile != null) {
            binding.btnEditProfile.setOnClickListener(v -> {
                Intent intent = new Intent(this, EditProfileActivity.class);
                startActivity(intent);
            });
        }

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_my_shop);

        loadOwnerProfileData();
    }

    private void loadOwnerProfileData() {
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
            } else {
                binding.tvShopName.setText("Shop Owner");
            }

            // Business Type
            if (ownerData.businessType != null && !ownerData.businessType.isEmpty()) {
                binding.tvBusinessType.setText(ownerData.businessType);
                binding.tvBusinessType.setVisibility(View.VISIBLE);
            } else {
                binding.tvBusinessType.setVisibility(View.GONE);
            }

            // Location
            if (ownerData.location != null && !ownerData.location.isEmpty()) {
                binding.tvLocation.setText("📍 " + ownerData.location);
                binding.tvLocation.setVisibility(View.VISIBLE);
            } else {
                binding.tvLocation.setVisibility(View.GONE);
            }

            // Bio
            if (ownerData.bio != null && !ownerData.bio.isEmpty()) {
                binding.tvBio.setText(ownerData.bio);
            } else {
                binding.tvBio.setText("No description provided.");
            }

            // Sourcing Preferences
            if (ownerData.sourcing != null && !ownerData.sourcing.isEmpty()) {
                binding.tvSourcing.setText(ownerData.sourcing);
            } else {
                binding.tvSourcing.setText("None specified");
            }

            // Phone
            if (ownerData.phone != null && !ownerData.phone.isEmpty()) {
                binding.tvPhone.setText("📱 Phone: " + ownerData.phone);
            } else {
                binding.tvPhone.setText("📱 Phone: Not provided");
            }

            // Profile Picture
            if (ownerData.profileImage != null && !ownerData.profileImage.trim().isEmpty()) {
                Glide.with(this)
                        .load(ownerData.profileImage)
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.placeholder_image)
                        .into(binding.ivProfile);
            }
        } else {
            binding.tvShopName.setText("Shop Owner");
            binding.tvBusinessType.setVisibility(View.GONE);
            binding.tvLocation.setVisibility(View.GONE);
            binding.tvBio.setText("No description provided.");
            binding.tvSourcing.setText("None specified");
            binding.tvPhone.setText("📱 Phone: Not provided");
        }

        if (email != null && !email.isEmpty()) {
            binding.tvEmail.setText("✉️ Email: " + email);
        } else {
            binding.tvEmail.setText("✉️ Email: Not provided");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOwnerProfileData();
    }
}
