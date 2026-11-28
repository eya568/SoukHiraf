package com.example.myapplication.ui.common;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityLoadingScreenBinding;
import com.example.myapplication.ui.artisan.ArtisanHomeActivity;
import com.example.myapplication.ui.shop.HomeActivity;

public class LoadingScreen extends AppCompatActivity {
    private ActivityLoadingScreenBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoadingScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        runnable = () -> {
            SessionManager sessionManager = new SessionManager(LoadingScreen.this);
            Intent intent;
            if (sessionManager.isLoggedIn()) {
                String role = sessionManager.getUserRole();
                if ("ARTISAN".equalsIgnoreCase(role)) {
                    intent = new Intent(LoadingScreen.this, ArtisanHomeActivity.class);
                } else {
                    intent = new Intent(LoadingScreen.this, HomeActivity.class);
                }
            } else {
                intent = new Intent(LoadingScreen.this, WelcomeActivity.class);
            }
            startActivity(intent);
            finish();
        };
        handler.postDelayed(runnable, 2000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}
