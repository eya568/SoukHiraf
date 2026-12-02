package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProductDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT = "product";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        Product product = null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                product = getIntent().getSerializableExtra(EXTRA_PRODUCT, Product.class);
            } else {
                product = (Product) getIntent().getSerializableExtra(EXTRA_PRODUCT);
            }
        } catch (Exception e) {
            Log.e("ProductDetailsActivity", "Error getting product", e);
        }

        if (product == null) {
            finish();
            return;
        }

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        Product dbProduct = db.getProductById(product.getId());
        if (dbProduct != null) {
            product = dbProduct;
        }

        final Product finalProduct = product;

        ViewPager2 vpImages = findViewById(R.id.vpImages);
        TabLayout tabIndicator = findViewById(R.id.tabIndicator);
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);
        View btnBack = findViewById(R.id.btnBack);
        View btnViewArtisan = findViewById(R.id.btnViewArtisanProfile);
        MaterialButton btnContact = findViewById(R.id.btnContactArtisan);

        if (tvName != null) tvName.setText(finalProduct.getName() != null ? finalProduct.getName() : "");
        if (tvPrice != null) tvPrice.setText(finalProduct.getPrice() != null ? finalProduct.getPrice() : "");

        if (tvCategory != null) {
            if (finalProduct.getCategory() != null && !finalProduct.getCategory().isEmpty()) {
                tvCategory.setVisibility(View.VISIBLE);
                tvCategory.setText(finalProduct.getCategory());
            } else {
                tvCategory.setVisibility(View.GONE);
            }
        }

        if (tvDescription != null) {
            tvDescription.setText(
                    (finalProduct.getDescription() != null && !finalProduct.getDescription().isEmpty())
                            ? finalProduct.getDescription()
                            : "No description provided.");
        }

        List<String> imageUris = new ArrayList<>();
        if (finalProduct.getImageUri() != null && !finalProduct.getImageUri().isEmpty()) {
            for (String u : finalProduct.getImageUri().split(",")) {
                if (!u.trim().isEmpty()) imageUris.add(u.trim());
            }
        }


        if (vpImages != null) {
            vpImages.setAdapter(new ProductImagePagerAdapter(imageUris));
        }

        if (tabIndicator != null && vpImages != null) {
            new TabLayoutMediator(tabIndicator, vpImages,
                    (tab, position) -> {}).attach();
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnViewArtisan != null) {
            btnViewArtisan.setOnClickListener(v -> {
                Intent intent = new Intent(this, ArtisanProfileActivity.class);
                intent.putExtra("ARTISAN_ID", finalProduct.getArtisanId());
                intent.putExtra("ARTISAN_NAME", finalProduct.getArtisanName());
                startActivity(intent);
            });
        }

        // Role gating and archival check for Place Order button
        try {
            SessionManager sessionManager = new SessionManager(this);
            String userRole = sessionManager.getUserRole();

            if ((userRole == null || userRole.trim().isEmpty()) && sessionManager.getUserEmail() != null) {
                userRole = db.getUserRole(sessionManager.getUserEmail());
            }

            boolean isDeleted = db.isProductDeleted(finalProduct.getId());

            if (btnContact != null) {
                if (isDeleted) {
                    btnContact.setVisibility(View.GONE);
                    Toast.makeText(this, "This product has been archived and is no longer available.", Toast.LENGTH_LONG).show();
                } else if (userRole != null && userRole.toUpperCase(Locale.ROOT).contains("SHOP")) {
                    btnContact.setVisibility(View.VISIBLE);
                    btnContact.setText("Place Order / Inquiry");
                    btnContact.setOnClickListener(v -> showPlaceOrderDialog(finalProduct));
                } else {
                    btnContact.setVisibility(View.GONE);
                }
            }
        } catch (Exception e) {
            if (btnContact != null) btnContact.setVisibility(View.GONE);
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
        TextView tvTotalPrice = view.findViewById(R.id.tvOrderTotalPrice);
        View btnMinus = view.findViewById(R.id.btnQuantityMinus);
        View btnPlus = view.findViewById(R.id.btnQuantityPlus);
        TextView tvQty = view.findViewById(R.id.tvQuantity);
        ChipGroup chipGroupFreq = view.findViewById(R.id.chipGroupFrequency);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirmOrder);

        if (tvName != null) tvName.setText(product.getName());
        if (tvPrice != null) tvPrice.setText(product.getPrice());

        String imageUri = product.getImageUri();
        String firstImageUri = null;
        if (imageUri != null && !imageUri.trim().isEmpty()) {
            String[] uris = imageUri.split(",");
            if (uris.length > 0 && !uris[0].trim().isEmpty()) {
                firstImageUri = uris[0].trim();
            }
        }

        if (ivImage != null) {
            Glide.with(this)
                    .load(firstImageUri != null ? firstImageUri : R.drawable.placeholder_image)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.placeholder_image)
                    .into(ivImage);
        }

        final int[] quantity = {10};
        if (tvQty != null) tvQty.setText(String.valueOf(quantity[0]));
        updateTotalPrice(tvTotalPrice, product.getPrice(), quantity[0]);

        if (btnMinus != null) {
            btnMinus.setOnClickListener(v -> {
                if (quantity[0] > 1) {
                    quantity[0]--;
                    if (tvQty != null) tvQty.setText(String.valueOf(quantity[0]));
                    updateTotalPrice(tvTotalPrice, product.getPrice(), quantity[0]);
                }
            });
        }

        if (btnPlus != null) {
            btnPlus.setOnClickListener(v -> {
                quantity[0]++;
                if (tvQty != null) tvQty.setText(String.valueOf(quantity[0]));
                updateTotalPrice(tvTotalPrice, product.getPrice(), quantity[0]);
            });
        }

        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                DatabaseHelper db = DatabaseHelper.getInstance(this);
                if (db.isProductDeleted(product.getId())) {
                    Toast.makeText(this, "This product is no longer available for ordering.", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    return;
                }

                // --- LOGIC: Order Frequency Extraction ---
                String frequency = "One-time";
                if (chipGroupFreq != null) {
                    int checkedId = chipGroupFreq.getCheckedChipId();
                    if (checkedId != View.NO_ID) {
                        Chip chip = chipGroupFreq.findViewById(checkedId);
                        if (chip != null) {
                            frequency = chip.getText().toString();
                        }
                    }
                }

                SessionManager session = new SessionManager(this);

                // --- LOGIC: Resolve Customer / Shop Name ---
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

                // --- LOGIC: Database Order Insertion ---
                String details = quantity[0] + "× " + product.getName() + " — " + frequency;
                String timeAgo = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
                boolean inserted = db.insertOrder(product.getId(), product.getArtisanId(), customerName, details, timeAgo, "New");

                if (inserted) {
                    Toast.makeText(this, "@string/order_placed_successfully", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "@string/error_placing_order", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateTotalPrice(TextView tvTotalPrice, String priceStr, int qty) {
        if (tvTotalPrice == null || priceStr == null) return;
        try {
            String cleaned = priceStr.replaceAll("[^0-9.]", "").trim();
            if (!cleaned.isEmpty()) {
                float unitPrice = Float.parseFloat(cleaned);
                float total = unitPrice * qty;
                boolean hasPlus = priceStr.contains("+");
                String suffix = hasPlus ? " DT+" : " DT";
                tvTotalPrice.setText(String.format(Locale.getDefault(), "Total: %.2f%s", total, suffix));
                tvTotalPrice.setVisibility(View.VISIBLE);
                return;
            }
        } catch (Exception ignored) {}
        tvTotalPrice.setVisibility(View.GONE);
    }
}
