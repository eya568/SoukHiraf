package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.ProductImagePagerAdapter;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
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
        MaterialButton btnContact = findViewById(R.id.btnContactArtisan);

        tvName.setText(product.getName());
        tvPrice.setText(product.getPrice());

        if (btnContact != null) {
            btnContact.setText("Place Order / Inquiry");
        }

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

        if (btnContact != null) {
            btnContact.setOnClickListener(v -> showPlaceOrderDialog(product));
        }
    }

    private void showPlaceOrderDialog(Product product) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_place_order, null);
        dialog.setContentView(view);
        dialog.show();

        ImageView ivImage = view.findViewById(R.id.ivOrderProductImage);
        TextView tvName = view.findViewById(R.id.tvOrderProductName);
        TextView tvPrice = view.findViewById(R.id.tvOrderProductPrice);
        View btnMinus = view.findViewById(R.id.btnQuantityMinus);
        View btnPlus = view.findViewById(R.id.btnQuantityPlus);
        TextView tvQty = view.findViewById(R.id.tvQuantity);
        ChipGroup chipGroupFreq = view.findViewById(R.id.chipGroupFrequency);
        EditText etNotes = view.findViewById(R.id.etOrderNotes);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirmOrder);

        tvName.setText(product.getName());
        tvPrice.setText(product.getPrice());

        String imageUri = product.getImageUri();
        if (imageUri != null && imageUri.contains(",")) {
            imageUri = imageUri.split(",")[0];
        }

        Glide.with(this)
                .load(imageUri)
                .placeholder(R.drawable.place_holder_artisan)
                .error(R.drawable.place_holder_artisan)
                .into(ivImage);

        final int[] quantity = {10};
        tvQty.setText(String.valueOf(quantity[0]));

        btnMinus.setOnClickListener(v -> {
            if (quantity[0] > 1) {
                quantity[0]--;
                tvQty.setText(String.valueOf(quantity[0]));
            }
        });

        btnPlus.setOnClickListener(v -> {
            quantity[0]++;
            tvQty.setText(String.valueOf(quantity[0]));
        });

        btnConfirm.setOnClickListener(v -> {
            String frequency = "One-time";
            int checkedId = chipGroupFreq.getCheckedChipId();
            if (checkedId != View.NO_ID) {
                Chip chip = chipGroupFreq.findViewById(checkedId);
                if (chip != null) {
                    frequency = chip.getText().toString();
                }
            }

            SessionManager session = new SessionManager(this);
            DatabaseHelper db = DatabaseHelper.getInstance(this);

            int userId = db.getUserId(session.getUserEmail());
            String customerName = "Shop Customer";
            if (userId != -1) {
                DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);
                if (ownerData != null && ownerData.shopName != null && !ownerData.shopName.isEmpty()) {
                    customerName = ownerData.shopName;
                    if (ownerData.location != null && !ownerData.location.isEmpty()) {
                        customerName += " · " + ownerData.location;
                    }
                } else if (ownerData != null && ownerData.firstName != null) {
                    customerName = ownerData.firstName + "'s Shop";
                }
            }

            String details = quantity[0] + "× " + product.getName() + " — " + frequency;
            boolean inserted = db.insertOrder(product.getArtisanId(), customerName, details, "Just now", "New");

            if (inserted) {
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Error placing order.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
