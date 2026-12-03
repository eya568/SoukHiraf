package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityArtisanOrdersBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.OrderAdapter;
import com.example.myapplication.util.NavigationUtils;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class ArtisanOrdersActivity extends AppCompatActivity {

    private ActivityArtisanOrdersBinding binding;
    private OrderAdapter orderAdapter;

    private String currentSearchQuery = "";
    private String currentStatusFilter = "ALL";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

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

        orderAdapter = new OrderAdapter(new ArrayList<>(), () -> refreshOrders(db, artisanId));
        binding.rvArtisanOrders.setAdapter(orderAdapter);
        binding.rvArtisanOrders.setLayoutManager(new LinearLayoutManager(this));

        // Search TextWatcher
        binding.etOrderSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> {
                    currentSearchQuery = s != null ? s.toString() : "";
                    refreshOrders(db, artisanId);
                };
                searchHandler.postDelayed(searchRunnable, 300);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Status Filter Chips
        binding.chipGroupOrderStatus.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null && chip.getTag() != null) {
                currentStatusFilter = chip.getTag().toString();
            } else {
                currentStatusFilter = "ALL";
            }
            refreshOrders(db, artisanId);
        });

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_orders);

        refreshOrders(db, artisanId);
    }

    private void refreshOrders(DatabaseHelper db, int artisanId) {
        List<Order> orderList = db.getOrdersByArtisanId(artisanId, currentSearchQuery, currentStatusFilter);
        updateOrdersUI(orderList);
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
        refreshOrders(db, artisanId);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchHandler != null) {
            searchHandler.removeCallbacksAndMessages(null);
        }
    }
}
