package com.example.myapplication.ui.shop;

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
import com.example.myapplication.databinding.ActivityShopOwnerOrdersBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.ShopOwnerOrderAdapter;
import com.example.myapplication.util.NavigationUtils;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class ShopOwnerOrdersActivity extends AppCompatActivity {

    private ActivityShopOwnerOrdersBinding binding;
    private ShopOwnerOrderAdapter orderAdapter;

    private String currentSearchQuery = "";
    private String currentStatusFilter = "ALL";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShopOwnerOrdersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        SessionManager session = new SessionManager(this);
        String email = session.getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        String baseName = email != null ? email : "My Shop";
        int userId = db.getUserId(email);
        if (userId != -1) {
            DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);
            if (ownerData != null && ownerData.shopName != null && !ownerData.shopName.isEmpty()) {
                baseName = ownerData.shopName;
            } else if (ownerData != null && ownerData.firstName != null && !ownerData.firstName.isEmpty()) {
                baseName = ownerData.firstName;
            }
        }

        final String finalShopName = baseName;

        orderAdapter = new ShopOwnerOrderAdapter(new ArrayList<>(), () -> refreshOrders(db, finalShopName));
        binding.rvShopOrders.setAdapter(orderAdapter);
        binding.rvShopOrders.setLayoutManager(new LinearLayoutManager(this));

        // Search TextWatcher
        binding.etOrderSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> {
                    currentSearchQuery = s != null ? s.toString() : "";
                    refreshOrders(db, finalShopName);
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
            refreshOrders(db, finalShopName);
        });

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_orders);

        refreshOrders(db, finalShopName);
    }

    private void refreshOrders(DatabaseHelper db, String shopName) {
        List<Order> orderList = db.getOrdersForCustomer(shopName, currentSearchQuery, currentStatusFilter);
        updateOrdersUI(orderList);
    }

    private void updateOrdersUI(List<Order> orders) {
        if (orderAdapter != null) {
            orderAdapter.updateList(orders);
        }
        if (orders == null || orders.isEmpty()) {
            binding.rvShopOrders.setVisibility(View.GONE);
            binding.tvEmptyOrders.setVisibility(View.VISIBLE);
        } else {
            binding.rvShopOrders.setVisibility(View.VISIBLE);
            binding.tvEmptyOrders.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessionManager session = new SessionManager(this);
        String email = session.getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        String baseName = email != null ? email : "My Shop";
        int userId = db.getUserId(email);
        if (userId != -1) {
            DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);
            if (ownerData != null && ownerData.shopName != null && !ownerData.shopName.isEmpty()) {
                baseName = ownerData.shopName;
            } else if (ownerData != null && ownerData.firstName != null && !ownerData.firstName.isEmpty()) {
                baseName = ownerData.firstName;
            }
        }
        refreshOrders(db, baseName);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchHandler != null) {
            searchHandler.removeCallbacksAndMessages(null);
        }
    }
}
