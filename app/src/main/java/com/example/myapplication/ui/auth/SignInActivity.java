package com.example.myapplication.ui.auth;

import static com.example.myapplication.util.ValidationUtils.checkField;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivitySignInBinding;
import com.example.myapplication.ui.artisan.ArtisanHomeActivity;
import com.example.myapplication.ui.shop.HomeActivity;
import com.example.myapplication.util.ValidationUtils;

public class SignInActivity extends AppCompatActivity {

    private ActivitySignInBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main,
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        binding.tvCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SignInActivity.this,
                    SignUpStep1Activity.class
            );
            startActivity(intent);
        });

        binding.btnSignIn.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString();

            boolean isEmailValid = checkField(
                    binding.etEmail,
                    ValidationUtils.isValidEmail(email),
                    "Enter a valid email"
            );

            boolean isPasswordValid = checkField(
                    binding.etPassword,
                    !password.isEmpty(),
                    "Password is required"
            );

            if (!isEmailValid || !isPasswordValid) {
                return;
            }

            DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);

            boolean isValidUser = dbHelper.checkUser(email, password);

            if (isValidUser) {
                String role = dbHelper.getUserRole(email);
                new SessionManager(this).createLoginSession(email, role);
                if ("ARTISAN".equalsIgnoreCase(role)) {
                    Intent intent = new Intent(SignInActivity.this, ArtisanHomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Intent intent = new Intent(SignInActivity.this, HomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
            } else {
                Toast.makeText(
                        this,
                        "Invalid email or password",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
