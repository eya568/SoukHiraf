package com.example.myapplication.ui.artisan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityArtisanOrdersBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.OrderAdapter;
import com.example.myapplication.ui.common.SettingsActivity;
import com.example.myapplication.util.NavigationUtils;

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

        updateOrdersUI(orderList);

        orderAdapter = new OrderAdapter(orderList, () -> {
            List<Order> updated = db.getOrdersByArtisanId(artisanId);
            updateOrdersUI(updated);
        });

        binding.rvArtisanOrders.setAdapter(orderAdapter);
        binding.rvArtisanOrders.setLayoutManager(new LinearLayoutManager(this));

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_orders);
    }

    private void updateOrdersUI(List<Order> orders) {
        if (orderAdapter != null) {
            orderAdapter.updateList(orders);
        }
        if (orders == null || orders.isEmpty()) {
            binding.rvArtisanOrders.setVisibility(View.GONE);
            binding.tvEmptyOrders.setVisibility(View.VISIBLE);
        } else {
            binding.rvArtisanOrders.setVisibility(View.VISIBLE);
            binding.tvEmptyOrders.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessionManager session = new SessionManager(this);
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        int artisanId = db.getUserId(session.getUserEmail());
        List<Order> updated = db.getOrdersByArtisanId(artisanId);
        updateOrdersUI(updated);
    }
}
