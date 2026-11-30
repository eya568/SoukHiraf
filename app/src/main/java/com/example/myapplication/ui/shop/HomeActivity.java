package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityHomeOwnerBinding;
import com.example.myapplication.model.Artisan;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.ArtisanAdapter;
import com.example.myapplication.ui.adapters.HeaderAdapter;
import com.example.myapplication.ui.adapters.ProductAdapter;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;
import com.example.myapplication.ui.common.SettingsActivity;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeOwnerBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeOwnerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        HeaderAdapter headerAdapter = new HeaderAdapter();

        // ✅ Now we use the Product model!
        List<Product> productList = new ArrayList<>();
        productList.add(new Product("Amira's Kitchen Cookies", "Amira's Kitchen", "⭐⭐⭐⭐", "35 DT+", R.drawable.placeholder_image));
        productList.add(new Product("Lumi Studio Candles", "Lumi Studio", "⭐⭐⭐", "18 DT+", R.drawable.placeholder_image));
        productList.add(new Product("Pottery Haven Vases", "Pottery Haven", "⭐⭐⭐⭐⭐", "35 DT+", R.drawable.placeholder_image));
        productList.add(new Product("Goody Shop Scarves", "Goody Shop", "⭐⭐⭐", "35 DT+", R.drawable.placeholder_image));

        ProductAdapter productAdapter = new ProductAdapter(productList);

        ConcatAdapter concatAdapter = new ConcatAdapter(headerAdapter, productAdapter);
        binding.rvMain.setAdapter(concatAdapter);



        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return position == 0 ? 2 : 1;
            }
        });
        binding.rvMain.setLayoutManager(layoutManager);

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
