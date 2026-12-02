package com.example.myapplication.ui.shop;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityHomeOwnerBinding;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.adapters.HeaderAdapter;
import com.example.myapplication.ui.adapters.ProductAdapter;
import com.example.myapplication.util.NavigationUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeOwnerBinding binding;
    private ProductAdapter productAdapter;
    private HeaderAdapter headerAdapter;
    private ConcatAdapter concatAdapter;
    private DatabaseHelper db;

    // Filter & Pagination State
    private String currentQuery = "";
    private String currentCategory = "ALL";
    private String currentZone = null;
    private String currentSortBy = "LATEST";
    private double currentMinPrice = 0.0;
    private double currentMaxPrice = 150.0;
    private float currentMinRating = 0.0f;
    private final List<String> currentOptions = new ArrayList<>();

    private int offset = 0;
    private final int limit = 10;
    private boolean isLoading = false;
    private boolean isLastPage = false;

    private int requestId = 0;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeOwnerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionManager sessionManager = new SessionManager(this);
        String email = sessionManager.getUserEmail();
        db = DatabaseHelper.getInstance(this);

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

        productAdapter = new ProductAdapter(new ArrayList<>());

        headerAdapter = new HeaderAdapter(shopName, new HeaderAdapter.OnHeaderActionListener() {
            @Override
            public void onSearchQueryChanged(String query) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                searchRunnable = () -> {
                    currentQuery = query != null ? query : "";
                    resetAndReload();
                };
                searchHandler.postDelayed(searchRunnable, 300); // 300ms debounce
            }

            @Override
            public void onFilterButtonClicked() {
                showAdvancedFiltersDialog();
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

        // Pre-fetch threshold on scroll (4 items before bottom)
        binding.rvMain.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (dy <= 0) return;

                int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
                int totalItemCount = layoutManager.getItemCount();

                if (!isLoading && !isLastPage) {
                    if (lastVisibleItemPosition >= totalItemCount - 4) {
                        loadMoreProducts();
                    }
                }
            }
        });

        // Empty state reset button
        View resetBtn = binding.getRoot().findViewById(R.id.btnResetFilters);
        if (resetBtn != null) {
            resetBtn.setOnClickListener(v -> {
                currentQuery = "";
                currentCategory = "ALL";
                currentZone = null;
                currentSortBy = "LATEST";
                currentMinPrice = 0.0;
                currentMaxPrice = 150.0;
                currentMinRating = 0.0f;
                currentOptions.clear();
                if (headerAdapter != null) {
                    headerAdapter.clearSearch();
                }
                resetAndReload();
            });
        }

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_home);

        // Initial Load
        loadProducts(true);
    }

    private void showAdvancedFiltersDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_advanced_filters, null);
        dialog.setContentView(view);
        dialog.show();

        ChipGroup chipGroupCategory = view.findViewById(R.id.chipGroupCategory);
        if (chipGroupCategory != null) {
            chipGroupCategory.removeAllViews();
            String[] cats = {"ALL", "Baking", "Candles", "Art", "Ceramics", "Textiles", "Woodwork", "Jewelry"};
            String[] catLabels = {"All", "Baking Goods", "Candles", "Art", "Ceramics", "Textiles", "Woodwork", "Jewelry"};
            for (int i = 0; i < cats.length; i++) {
                Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, chipGroupCategory, false);
                chip.setText(catLabels[i]);
                chip.setTag(cats[i]);
                chip.setCheckable(true);
                chip.setChecked(cats[i].equalsIgnoreCase(currentCategory));
                chipGroupCategory.addView(chip);
            }
        }

        EditText etMinPrice = view.findViewById(R.id.etMinPrice);
        EditText etMaxPrice = view.findViewById(R.id.etMaxPrice);
        ChipGroup chipGroupRating = view.findViewById(R.id.chipGroupRating);
        ChipGroup chipGroupCity = view.findViewById(R.id.chipGroupCity);
        if (chipGroupCity != null) {
            chipGroupCity.removeAllViews();
            Chip allChip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, chipGroupCity, false);
            allChip.setText("All");
            allChip.setTag("All");
            allChip.setCheckable(true);
            allChip.setChecked(currentZone == null);
            chipGroupCity.addView(allChip);

            List<String> locations = db.getDistinctArtisanLocations();
            for (String loc : locations) {
                Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, chipGroupCity, false);
                chip.setText(loc);
                chip.setTag(loc);
                chip.setCheckable(true);
                chip.setChecked(loc.equalsIgnoreCase(currentZone));
                chipGroupCity.addView(chip);
            }
        }

        ChipGroup chipGroupOptions = view.findViewById(R.id.chipGroupOptions);
        MaterialButton btnApply = view.findViewById(R.id.btnApplyFilterDialog);
        MaterialButton btnReset = view.findViewById(R.id.btnResetFilterDialog);

        if (etMinPrice != null) etMinPrice.setText(String.valueOf((int) currentMinPrice));
        if (etMaxPrice != null) etMaxPrice.setText(String.valueOf((int) currentMaxPrice));

        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                if (etMinPrice != null && !etMinPrice.getText().toString().trim().isEmpty()) {
                    try { currentMinPrice = Double.parseDouble(etMinPrice.getText().toString().trim()); } catch (Exception ignored) {}
                }
                if (etMaxPrice != null && !etMaxPrice.getText().toString().trim().isEmpty()) {
                    try { currentMaxPrice = Double.parseDouble(etMaxPrice.getText().toString().trim()); } catch (Exception ignored) {}
                }

                if (chipGroupCategory != null) {
                    int checkedId = chipGroupCategory.getCheckedChipId();
                    if (checkedId != View.NO_ID) {
                        Chip chip = chipGroupCategory.findViewById(checkedId);
                        if (chip != null && chip.getTag() != null) {
                            currentCategory = chip.getTag().toString();
                        }
                    } else {
                        currentCategory = "ALL";
                    }
                }

                if (chipGroupRating != null) {
                    int checkedId = chipGroupRating.getCheckedChipId();
                    if (checkedId != View.NO_ID) {
                        Chip chip = chipGroupRating.findViewById(checkedId);
                        if (chip != null && chip.getTag() != null) {
                            try {
                                currentMinRating = Float.parseFloat(chip.getTag().toString());
                            } catch (Exception ignored) { currentMinRating = 0.0f; }
                        }
                    } else {
                        currentMinRating = 0.0f;
                    }
                }

                if (chipGroupCity != null) {
                    int checkedId = chipGroupCity.getCheckedChipId();
                    if (checkedId != View.NO_ID) {
                        Chip chip = chipGroupCity.findViewById(checkedId);
                        if (chip != null && chip.getTag() != null) {
                            String cityTag = chip.getTag().toString();
                            currentZone = "All".equalsIgnoreCase(cityTag) ? null : cityTag;
                        }
                    }
                }

                if (chipGroupOptions != null) {
                    currentOptions.clear();
                    List<Integer> checkedIds = chipGroupOptions.getCheckedChipIds();
                    for (int id : checkedIds) {
                        Chip chip = chipGroupOptions.findViewById(id);
                        if (chip != null && chip.getTag() != null) {
                            currentOptions.add(chip.getTag().toString());
                        }
                    }
                }

                dialog.dismiss();
                resetAndReload();
            });
        }

        if (btnReset != null) {
            btnReset.setOnClickListener(v -> {
                currentMinPrice = 0.0;
                currentMaxPrice = 150.0;
                currentMinRating = 0.0f;
                currentCategory = "ALL";
                currentZone = null;
                currentOptions.clear();
                if (headerAdapter != null) {
                    headerAdapter.clearSearch();
                }
                dialog.dismiss();
                resetAndReload();
            });
        }
    }

    private void resetAndReload() {
        offset = 0;
        isLastPage = false;
        loadProducts(true);
    }

    private void loadProducts(boolean refresh) {
        if (!refresh && (isLoading || isLastPage)) return;
        final int myRequest = refresh ? ++requestId : requestId;
        final int myOffset = refresh ? 0 : offset;
        final String q = currentQuery, c = currentCategory, z = currentZone, s = currentSortBy;
        final double minP = currentMinPrice, maxP = currentMaxPrice;
        final float minR = currentMinRating;
        final List<String> opts = new ArrayList<>(currentOptions);
        isLoading = true;

        executor.execute(() -> {
            List<Product> fetched = db.getFilteredProducts(
                    q, c, z, s, minP, maxP, minR, opts, limit, myOffset
            );
            runOnUiThread(() -> {
                if (isFinishing() || myRequest != requestId) return; // Stale request ignored
                isLoading = false;
                if (refresh) {
                    productAdapter.updateList(fetched);
                } else {
                    productAdapter.appendList(fetched);
                }
                isLastPage = fetched.size() < limit;
                offset = myOffset + fetched.size();

                View emptyState = binding.getRoot().findViewById(R.id.llEmptyState);
                if (emptyState != null) {
                    emptyState.setVisibility(productAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                }
            });
        });
    }

    private void loadMoreProducts() {
        loadProducts(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdown();
        }
        if (searchHandler != null) {
            searchHandler.removeCallbacksAndMessages(null);
        }
    }
}
