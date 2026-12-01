package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityShopOwnerOrdersBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.ShopOwnerOrderAdapter;
import com.example.myapplication.ui.common.SettingsActivity;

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

        int userId = db.getUserId(email);
        DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);
        String shopName = "Bloom Boutique";
        if (ownerData != null && ownerData.shopName != null && !ownerData.shopName.isEmpty()) {
            shopName = ownerData.shopName;
        }

        final String finalShopName = shopName;
        List<Order> orderList = db.getOrdersForCustomer(finalShopName);
        orderAdapter = new ShopOwnerOrderAdapter(orderList, () -> {
            List<Order> updated = db.getOrdersForCustomer(finalShopName);
            orderAdapter.updateList(updated);
        });

        binding.rvShopOrders.setAdapter(orderAdapter);
        binding.rvShopOrders.setLayoutManager(new LinearLayoutManager(this));

        binding.bottomNavigation.setSelectedItemId(R.id.nav_orders);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_orders) {
                return true;
            } else if (itemId == R.id.nav_messages) {
                return true;
            } else if (itemId == R.id.nav_my_shop) {
                startActivity(new Intent(this, ShopOwnerProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                Intent intent = new Intent(this, SettingsActivity.class);
                startActivity(intent);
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
            int userId = db.getUserId(session.getUserEmail());
            DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);
            String shopName = (ownerData != null && ownerData.shopName != null) ? ownerData.shopName : "Bloom Boutique";
            List<Order> updated = db.getOrdersForCustomer(shopName);
            orderAdapter.updateList(updated);
        }
    }
}
