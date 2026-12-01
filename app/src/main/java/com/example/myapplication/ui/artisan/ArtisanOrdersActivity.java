package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityArtisanOrdersBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.OrderAdapter;
import com.example.myapplication.ui.common.SettingsActivity;

import java.util.List;

public class ArtisanOrdersActivity extends AppCompatActivity {

    private ActivityArtisanOrdersBinding binding;
    private OrderAdapter orderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityArtisanOrdersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        SessionManager session = new SessionManager(this);
        String email = session.getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        int artisanId = db.getUserId(email);

        List<Order> orderList = db.getOrdersByArtisanId(artisanId);
        orderAdapter = new OrderAdapter(orderList, () -> {
            List<Order> updated = db.getOrdersByArtisanId(artisanId);
            orderAdapter.updateList(updated);
        });

        binding.rvArtisanOrders.setAdapter(orderAdapter);
        binding.rvArtisanOrders.setLayoutManager(new LinearLayoutManager(this));

        binding.bottomNavigation.setSelectedItemId(R.id.nav_orders);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, ArtisanHomeActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_orders) {
                return true;
            } else if (itemId == R.id.nav_messages) {
                return true;
            } else if (itemId == R.id.nav_my_shop) {
                startActivity(new Intent(this, ArtisanProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (orderAdapter != null) {
            SessionManager session = new SessionManager(this);
            DatabaseHelper db = DatabaseHelper.getInstance(this);
            int artisanId = db.getUserId(session.getUserEmail());
            List<Order> updated = db.getOrdersByArtisanId(artisanId);
            orderAdapter.updateList(updated);
        }
    }
}
