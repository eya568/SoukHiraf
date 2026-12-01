package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityHomeOwnerBinding;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.HeaderAdapter;
import com.example.myapplication.ui.adapters.ProductAdapter;
import com.example.myapplication.ui.common.SettingsActivity;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeOwnerBinding binding;
    private ProductAdapter productAdapter;
    private HeaderAdapter headerAdapter;
    private ConcatAdapter concatAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeOwnerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionManager sessionManager = new SessionManager(this);
        String email = sessionManager.getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        String shopName = "Bloom Boutique";
        int userId = db.getUserId(email);
        if (userId != -1) {
            DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);
            if (ownerData != null && ownerData.shopName != null && !ownerData.shopName.isEmpty()) {
                shopName = ownerData.shopName;
            } else if (ownerData != null && ownerData.firstName != null && !ownerData.firstName.isEmpty()) {
                shopName = ownerData.firstName + "'s Boutique";
            }
        }

        List<Product> productList = db.getAllProducts();
        productAdapter = new ProductAdapter(productList);

        headerAdapter = new HeaderAdapter(shopName, new HeaderAdapter.OnHeaderActionListener() {
            @Override
            public void onCategorySelected(String category) {
                List<Product> filteredList = db.getProductsByCategory(category);
                if (productAdapter != null) {
                    productAdapter.updateList(filteredList);
                }
            }

            @Override
            public void onSearchQueryChanged(String query) {
                List<Product> searchResults = db.searchProducts(query);
                if (productAdapter != null) {
                    productAdapter.updateList(searchResults);
                }
            }
        });

        concatAdapter = new ConcatAdapter(headerAdapter, productAdapter);
        binding.rvMain.setAdapter(concatAdapter);

        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return position == 0 ? 2 : 1;
            }
        });
        binding.rvMain.setLayoutManager(layoutManager);

        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(this, ShopOwnerOrdersActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.nav_messages) {
                return true;
            } else if (itemId == R.id.nav_my_shop) {
                startActivity(new Intent(this, ShopOwnerProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }
            return false;
        });
    }
}
