package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityShopOwnerOrdersBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.ShopOwnerOrderAdapter;
import com.example.myapplication.ui.common.SettingsActivity;
import com.example.myapplication.util.NavigationUtils;

import java.util.List;

public class ShopOwnerOrdersActivity extends AppCompatActivity {

    private ActivityShopOwnerOrdersBinding binding;
    private ShopOwnerOrderAdapter orderAdapter;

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
        List<Order> orderList = db.getOrdersForCustomer(finalShopName);

        updateOrdersUI(orderList);

        orderAdapter = new ShopOwnerOrderAdapter(orderList, () -> {
            List<Order> updated = db.getOrdersForCustomer(finalShopName);
            updateOrdersUI(updated);
        });

        binding.rvShopOrders.setAdapter(orderAdapter);
        binding.rvShopOrders.setLayoutManager(new LinearLayoutManager(this));

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_orders);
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
        List<Order> updated = db.getOrdersForCustomer(baseName);
        updateOrdersUI(updated);
    }
}
