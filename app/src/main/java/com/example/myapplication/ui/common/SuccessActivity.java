package com.example.myapplication.ui.common;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.databinding.ActivitySuccessBinding;
import com.example.myapplication.ui.artisan.ArtisanHomeActivity;
import com.example.myapplication.ui.shop.HomeActivity;

public class SuccessActivity extends AppCompatActivity {

    private ActivitySuccessBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String role = getIntent().getStringExtra("role");

        if ("SHOP_OWNER".equals(role)) {
            binding.tvSuccessSubtitle.setText("Welcome to Souk Hirfa.\nYour shop is ready.\nDiscover artisans near you.");
        } else {
            binding.tvSuccessSubtitle.setText("Welcome to Souk Hirfa.\nYour artisan profile is ready.\nStart showcasing your crafts.");
        }

        runnable = () -> {
            if ("SHOP_OWNER".equals(role)) {
                Intent intent = new Intent(SuccessActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(SuccessActivity.this, ArtisanHomeActivity.class);
                startActivity(intent);
                finish();
            }
        };

        handler.postDelayed(runnable, 3000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}
