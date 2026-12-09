package com.example.myapplication.ui.common;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityEditProfileBinding;
import com.example.myapplication.util.ValidationUtils;

public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private ActivityResultLauncher<PickVisualMediaRequest> pickAvatarLauncher;
    private String selectedAvatarUriString = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        SessionManager session = new SessionManager(this);
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        String userRole = session.getUserRole();
        int userId = db.getUserId(session.getUserEmail());

        // Adapt Labels for Artisan vs Shop Owner
        boolean isArtisan = "ARTISAN".equalsIgnoreCase(userRole);
        if (isArtisan) {
            binding.lblShopName.setText("Shop Name / Full Name");
            binding.lblBusinessType.setText("Business Type / Specialty");
        } else {
            binding.lblShopName.setText("Business / Shop Name");
            binding.lblBusinessType.setText("Sourcing Preferences");
        }

        // Setup Photo Picker
        pickAvatarLauncher = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                try {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {}
                selectedAvatarUriString = uri.toString();
                Glide.with(this)
                        .load(selectedAvatarUriString)
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.placeholder_image)
                        .into(binding.ivProfileAvatar);
            }
        });

        binding.btnChangeAvatar.setOnClickListener(v -> pickAvatarLauncher.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()
        ));

        // Pre-populate user data
        DatabaseHelper.ArtisanProfileData data = db.getArtisanById(userId);
        if (data != null) {
            if (data.shopName != null) binding.etShopName.setText(data.shopName);
            if (isArtisan) {
                if (data.businessType != null) binding.etBusinessType.setText(data.businessType);
            } else {
                if (data.sourcing != null) binding.etBusinessType.setText(data.sourcing);
            }
            if (data.bio != null) binding.etBio.setText(data.bio);
            if (data.phone != null) binding.etPhone.setText(data.phone);
            if (data.location != null) binding.etLocation.setText(data.location);
            if (data.profileImage != null && !data.profileImage.trim().isEmpty()) {
                selectedAvatarUriString = data.profileImage;
                Glide.with(this)
                        .load(selectedAvatarUriString)
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.placeholder_image)
                        .into(binding.ivProfileAvatar);
            }
        }

        binding.btnSaveChanges.setOnClickListener(v -> {
            String shopName = binding.etShopName.getText().toString().trim();
            String businessTypeOrSourcing = binding.etBusinessType.getText().toString().trim();
            String bio = binding.etBio.getText().toString().trim();
            String phone = binding.etPhone.getText().toString().trim();
            String location = binding.etLocation.getText().toString().trim();

            String newPass = binding.etNewPassword.getText().toString().trim();
            String confirmPass = binding.etConfirmPassword.getText().toString().trim();

            // Form validation using project ValidationUtils
            boolean isNameValid = ValidationUtils.checkField(
                    binding.etShopName, ValidationUtils.isValidText(shopName), "Name cannot be empty");

            boolean isBizValid = ValidationUtils.checkField(
                    binding.etBusinessType, ValidationUtils.isValidText(businessTypeOrSourcing),
                    isArtisan ? "Business Specialty is required" : "Sourcing Preferences are required");

            boolean isBioValid = ValidationUtils.checkField(
                    binding.etBio, ValidationUtils.isValidText(bio), "Bio / Description is required");

            boolean isPhoneValid = ValidationUtils.checkField(
                    binding.etPhone, ValidationUtils.isValidPhoneNumber(phone), "Valid 8-digit Phone Number is required");

            boolean isLocValid = ValidationUtils.checkField(
                    binding.etLocation, ValidationUtils.isValidText(location), "Location / City is required");

            if (!isNameValid || !isBizValid || !isBioValid || !isPhoneValid || !isLocValid) {
                return;
            }

            if (!newPass.isEmpty()) {
                if (!newPass.equals(confirmPass)) {
                    binding.etConfirmPassword.setError("Passwords do not match");
                    binding.etConfirmPassword.requestFocus();
                    return;
                }
                db.updateUserPassword(userId, newPass);
            }

            String bizType = isArtisan ? businessTypeOrSourcing : null;
            String sourcing = !isArtisan ? businessTypeOrSourcing : null;

            boolean success = db.updateUserProfile(
                    userId, shopName, bizType, bio, phone, location, sourcing, selectedAvatarUriString
            );

            if (success) {
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
