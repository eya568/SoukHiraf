package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.myapplication.R;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.ProductImagePagerAdapter;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT = "product";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        Product product = (Product) getIntent().getSerializableExtra(EXTRA_PRODUCT);
        if (product == null) {
            finish();
            return;
        }

        ViewPager2 vpImages = findViewById(R.id.vpImages);
        TabLayout tabIndicator = findViewById(R.id.tabIndicator);
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);
        View btnBack = findViewById(R.id.btnBack);
        View btnViewArtisan = findViewById(R.id.btnViewArtisanProfile);
        View btnContact = findViewById(R.id.btnContactArtisan);

        tvName.setText(product.getName());
        tvPrice.setText(product.getPrice());

        if (product.getCategory() != null && !product.getCategory().isEmpty()) {
            tvCategory.setVisibility(View.VISIBLE);
            tvCategory.setText(product.getCategory());
        } else {
            tvCategory.setVisibility(View.GONE);
        }

        tvDescription.setText(
                (product.getDescription() != null && !product.getDescription().isEmpty())
                        ? product.getDescription()
                        : "No description provided.");

        List<String> imageUris = new ArrayList<>();
        if (product.getImageUri() != null && !product.getImageUri().isEmpty()) {
            for (String u : product.getImageUri().split(",")) {
                if (!u.trim().isEmpty()) imageUris.add(u.trim());
            }
        }
        if (imageUris.isEmpty()) {
            imageUris.add(String.valueOf(R.drawable.place_holder_artisan));
        }

        vpImages.setAdapter(new ProductImagePagerAdapter(imageUris));

        new TabLayoutMediator(tabIndicator, vpImages,
                (tab, position) -> {}).attach();

        btnBack.setOnClickListener(v -> finish());

        btnViewArtisan.setOnClickListener(v -> {
            Intent intent = new Intent(this, ArtisanProfileActivity.class);
            intent.putExtra("ARTISAN_ID", product.getArtisanId());
            intent.putExtra("ARTISAN_NAME", product.getArtisanName());
            startActivity(intent);
        });

        btnContact.setOnClickListener(v -> {
            // Placeholder: open a chat or contact flow later
        });
    }
}