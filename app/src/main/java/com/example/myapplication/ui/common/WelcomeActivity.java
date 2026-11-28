package com.example.myapplication.ui.common;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.databinding.ActivityWelcomeBinding;
import com.example.myapplication.ui.auth.SignInActivity;
import com.example.myapplication.ui.auth.SignUpStep1Activity;

public class WelcomeActivity extends AppCompatActivity {
    private ActivityWelcomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnJoin.setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, SignUpStep1Activity.class))
        );

        binding.tvSignIn.setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, SignInActivity.class))
        );
    }
}
