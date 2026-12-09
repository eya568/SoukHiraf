package com.example.myapplication.ui.shop;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Product;
import com.example.myapplication.util.ImageUtils;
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
import java.util.Calendar;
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
        TextView tvMinOrder = findViewById(R.id.tvDetailMinOrder);
        TextView tvLeadTime = findViewById(R.id.tvDetailLeadTime);
        TextView tvAvailability = findViewById(R.id.tvDetailAvailability);
        TextView tvDeliveryInfo = findViewById(R.id.tvDetailDeliveryInfo);
        TextView tvMaterials = findViewById(R.id.tvDetailMaterials);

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

        if (tvMinOrder != null) {
            tvMinOrder.setText(String.format(Locale.getDefault(), "Min Order: %s %s",
                    finalProduct.getFormattedMinOrderQuantity(), finalProduct.getUnit()));
        }

        if (tvLeadTime != null) {
            if (finalProduct.getLeadTimeDays() <= 0) {
                tvLeadTime.setText(String.format(Locale.getDefault(), "Lead Time: %s", getString(R.string.unspecified)));
            } else {
                tvLeadTime.setText(String.format(Locale.getDefault(), "Lead Time: %d days", finalProduct.getLeadTimeDays()));
            }
        }

        if (tvAvailability != null) {
            String avail = finalProduct.getAvailability();
            if ("LIMITED".equalsIgnoreCase(avail)) {
                tvAvailability.setText(String.format(Locale.getDefault(), "Availability: Limited Capacity (Weekly: %d)",
                        finalProduct.getWeeklyCapacity()));
            } else {
                tvAvailability.setText(String.format(Locale.getDefault(), "Availability: %s", avail));
            }
        }

        if (tvDeliveryInfo != null) {
            String zones = finalProduct.getDeliveryZones() != null && !finalProduct.getDeliveryZones().trim().isEmpty()
                    ? finalProduct.getDeliveryZones() : getString(R.string.unspecified);
            tvDeliveryInfo.setText(String.format(Locale.getDefault(), "Delivery: %s (Zones: %s) · Fee: %.2f DT",
                    finalProduct.getDeliveryOptions(), zones, finalProduct.getDeliveryFee()));
        }

        if (tvMaterials != null) {
            if (finalProduct.getMaterialsOrIngredients() != null && !finalProduct.getMaterialsOrIngredients().trim().isEmpty()) {
                tvMaterials.setVisibility(View.VISIBLE);
                tvMaterials.setText(String.format(Locale.getDefault(), "Materials / Ingredients: %s",
                        finalProduct.getMaterialsOrIngredients()));
            } else {
                tvMaterials.setVisibility(View.GONE);
            }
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
        RadioGroup radioGroupDelivery = view.findViewById(R.id.radioGroupDelivery);
        RadioButton radioPickup = view.findViewById(R.id.radioPickup);
        RadioButton radioDelivery = view.findViewById(R.id.radioDelivery);
        TextView tvDeliveryFee = view.findViewById(R.id.tvOrderDeliveryFee);
        TextView tvEstimatedReady = view.findViewById(R.id.tvEstimatedReadyDate);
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
            Object resolvedTarget = ImageUtils.resolveImageLoadTarget(this, firstImageUri);
            Object loadTarget = resolvedTarget != null ? resolvedTarget : R.drawable.placeholder_image;

            Glide.with(this)
                    .load(loadTarget)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.placeholder_image)
                    .into(ivImage);
        }

        // Delivery options setup
        String deliveryOpts = product.getDeliveryOptions();
        if ("PICKUP".equalsIgnoreCase(deliveryOpts)) {
            if (radioDelivery != null) radioDelivery.setVisibility(View.GONE);
            if (radioPickup != null) radioPickup.setChecked(true);
        } else if ("DELIVERY".equalsIgnoreCase(deliveryOpts)) {
            if (radioPickup != null) radioPickup.setVisibility(View.GONE);
            if (radioDelivery != null) radioDelivery.setChecked(true);
        }

        if (tvDeliveryFee != null) {
            tvDeliveryFee.setText(String.format(Locale.getDefault(), "Delivery Fee: %.2f DT", product.getDeliveryFee()));
        }

        // Estimated ready date
        if (tvEstimatedReady != null) {
            if (product.getLeadTimeDays() <= 0) {
                tvEstimatedReady.setText(String.format(Locale.getDefault(), "Estimated Ready Date: %s", getString(R.string.unspecified)));
            } else {
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.DAY_OF_YEAR, product.getLeadTimeDays());
                String readyDateStr = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(calendar.getTime());
                tvEstimatedReady.setText(String.format(Locale.getDefault(), "Estimated Ready Date: %s", readyDateStr));
            }
        }

        final double[] quantity = {product.getMinOrderQuantity()};
        final double step = "kg".equalsIgnoreCase(product.getUnit()) ? 0.5 : 1.0;
        if (tvQty != null) tvQty.setText(product.getFormattedMinOrderQuantity());

        boolean isDeliverySelected = radioDelivery != null && radioDelivery.isChecked();
        updateTotalPrice(tvTotalPrice, product.getPrice(), quantity[0], product.getDeliveryFee(), isDeliverySelected);

        if (radioGroupDelivery != null) {
            radioGroupDelivery.setOnCheckedChangeListener((group, checkedId) -> {
                boolean deliverySel = (checkedId == R.id.radioDelivery);
                updateTotalPrice(tvTotalPrice, product.getPrice(), quantity[0], product.getDeliveryFee(), deliverySel);
            });
        }

        if (btnMinus != null) {
            btnMinus.setOnClickListener(v -> {
                if (quantity[0] > product.getMinOrderQuantity() + 0.001) {
                    quantity[0] = Math.max(product.getMinOrderQuantity(), quantity[0] - step);
                    if (tvQty != null) tvQty.setText(formatQty(quantity[0]));
                    boolean deliverySel = radioDelivery != null && radioDelivery.isChecked();
                    updateTotalPrice(tvTotalPrice, product.getPrice(), quantity[0], product.getDeliveryFee(), deliverySel);
                } else {
                    Toast.makeText(this, String.format(Locale.getDefault(), "Minimum order quantity is %s", product.getFormattedMinOrderQuantity()), Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnPlus != null) {
            btnPlus.setOnClickListener(v -> {
                quantity[0] += step;
                if (tvQty != null) tvQty.setText(formatQty(quantity[0]));
                boolean deliverySel = radioDelivery != null && radioDelivery.isChecked();
                updateTotalPrice(tvTotalPrice, product.getPrice(), quantity[0], product.getDeliveryFee(), deliverySel);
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

                // Minimum order validation
                if (quantity[0] < product.getMinOrderQuantity() - 0.001) {
                    Toast.makeText(this, String.format(Locale.getDefault(), "Minimum order quantity is %s", product.getFormattedMinOrderQuantity()), Toast.LENGTH_SHORT).show();
                    return;
                }

                // Weekly capacity validation for LIMITED availability
                if ("LIMITED".equalsIgnoreCase(product.getAvailability()) && product.getWeeklyCapacity() > 0) {
                    int currentWeekly = db.getWeeklyOrderedQuantity(product.getId());
                    if (currentWeekly + (int)Math.ceil(quantity[0]) > product.getWeeklyCapacity()) {
                        int available = Math.max(0, product.getWeeklyCapacity() - currentWeekly);
                        Toast.makeText(this, String.format(Locale.getDefault(), "Weekly capacity exceeded. Available: %d", available), Toast.LENGTH_LONG).show();
                        return;
                    }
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

                boolean deliveryChosen = radioDelivery != null && radioDelivery.isChecked();
                if (deliveryChosen) {
                    frequency += " (Delivery)";
                } else {
                    frequency += " (Pickup)";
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
                String details = formatQty(quantity[0]) + " " + product.getUnit() + "× " + product.getName() + " — " + frequency;
                String timeAgo = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
                  boolean inserted = db.insertOrder(product.getId(), product.getArtisanId(), userId, customerName, details, timeAgo, "New");

                if (inserted) {
                    Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Error placing order.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private String formatQty(double q) {
        if (q == (long) q) {
            return String.format(Locale.getDefault(), "%d", (long) q);
        } else {
            return String.format(Locale.getDefault(), "%.2f", q).replaceAll("0+$", "").replaceAll("\\.$", "");
        }
    }

    private void updateTotalPrice(TextView tvTotalPrice, String priceStr, double qty, double deliveryFee, boolean isDelivery) {
        if (tvTotalPrice == null || priceStr == null) return;
        try {
            String cleaned = priceStr.replaceAll("[^0-9.]", "").trim();
            if (!cleaned.isEmpty()) {
                float unitPrice = Float.parseFloat(cleaned);
                double total = (unitPrice * qty) + (isDelivery ? deliveryFee : 0.0);
                tvTotalPrice.setText(String.format(Locale.getDefault(), "Total: %.2f DT", total));
                tvTotalPrice.setVisibility(View.VISIBLE);
                return;
            }
        } catch (Exception ignored) {}
        tvTotalPrice.setVisibility(View.GONE);
    }
}
