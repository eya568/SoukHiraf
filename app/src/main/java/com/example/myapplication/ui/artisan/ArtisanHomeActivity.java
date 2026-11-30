package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityArtisanHomeBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.ArtisanHeaderAdapter;
import com.example.myapplication.ui.adapters.OrderAdapter;
import com.example.myapplication.ui.common.SettingsActivity;

import java.util.ArrayList;
import java.util.List;

public class ArtisanHomeActivity extends AppCompatActivity {

    private ActivityArtisanHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityArtisanHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Header adapter
        ArtisanHeaderAdapter headerAdapter = new ArtisanHeaderAdapter();

        // Adapter with dummy data
        List<Order> orderList = new ArrayList<>();
        orderList.add(new Order("Café Bloom · La Marsa", "20× Macaron box — weekly", "2h ago", R.drawable.ic_baking));
        orderList.add(new Order("Café Bloom · La Marsa", "20× Macaron box — weekly", "2h ago", R.drawable.ic_baking));
        orderList.add(new Order("Café Bloom · La Marsa", "20× Macaron box — weekly", "2h ago", R.drawable.ic_baking));

        // Order adapter
        OrderAdapter orderAdapter = new OrderAdapter(orderList);

        // Combine
        ConcatAdapter concatAdapter = new ConcatAdapter(headerAdapter, orderAdapter);
        binding.rvMain.setAdapter(concatAdapter);
        binding.rvMain.setLayoutManager(new LinearLayoutManager(this));

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_orders) {
                return true;
            } else if (itemId == R.id.nav_messages) {
                return true;
            } else if (itemId == R.id.nav_my_shop) {
                startActivity(new Intent(this, ArtisanProfileActivity.class));
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }
}
