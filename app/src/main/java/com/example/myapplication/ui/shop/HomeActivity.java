package com.example.myapplication.ui.shop;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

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
            public void onCategorySelected(String categoryTag) {
                currentCategory = categoryTag != null ? categoryTag : "ALL";
                resetAndReload();
            }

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
            public void onZoneSelected(String zone) {
                currentZone = zone;
                resetAndReload();
            }

            @Override
            public void onSortSelected(String sortBy) {
                currentSortBy = sortBy != null ? sortBy : "LATEST";
                resetAndReload();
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
                if (headerAdapter != null) {
                    headerAdapter.resetFilters();
                }
                resetAndReload();
            });
        }

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_home);

        // Initial Load
        loadProducts(true);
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
        isLoading = true;

        executor.execute(() -> {
            List<Product> fetched = db.getFilteredProducts(q, c, z, s, limit, myOffset);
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
