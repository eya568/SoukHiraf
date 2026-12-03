package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.databinding.ActivityArtisanHomeBinding;
import com.example.myapplication.model.Order;
import com.example.myapplication.ui.adapters.ArtisanHeaderAdapter;
import com.example.myapplication.ui.adapters.OrderAdapter;
import com.example.myapplication.util.NavigationUtils;

import java.util.List;

public class ArtisanHomeActivity extends AppCompatActivity {

    private ActivityArtisanHomeBinding binding;
    private OrderAdapter orderAdapter;
    private String currentSearchQuery = "";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityArtisanHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SessionManager session = new SessionManager(this);
        String email = session.getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        int artisanId = db.getUserId(email);

        String shopName = "Amira's Kitchen";
        DatabaseHelper.ArtisanProfileData artisanData = db.getArtisanById(artisanId);
        if (artisanData != null) {
            if (artisanData.shopName != null && !artisanData.shopName.isEmpty()) {
                shopName = artisanData.shopName;
            } else if (artisanData.firstName != null && !artisanData.firstName.isEmpty()) {
                shopName = artisanData.firstName + "'s Kitchen";
            }
        }

        ArtisanHeaderAdapter headerAdapter = new ArtisanHeaderAdapter(shopName, query -> {
            if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
            searchRunnable = () -> {
                currentSearchQuery = query != null ? query : "";
                filterOrders(db, artisanId);
            };
            searchHandler.postDelayed(searchRunnable, 300); // 300ms debounce
        });

        List<Order> orderList = db.getOrdersByArtisanId(artisanId, currentSearchQuery, null);

        orderAdapter = new OrderAdapter(orderList, () -> filterOrders(db, artisanId));

        ConcatAdapter concatAdapter = new ConcatAdapter(headerAdapter, orderAdapter);
        binding.rvMain.setAdapter(concatAdapter);
        binding.rvMain.setLayoutManager(new LinearLayoutManager(this));

        NavigationUtils.setupBottomNavigation(this, binding.bottomNavigation, R.id.nav_home);
    }

    private void filterOrders(DatabaseHelper db, int artisanId) {
        List<Order> updatedOrders = db.getOrdersByArtisanId(artisanId, currentSearchQuery, null);
        if (orderAdapter != null) {
            orderAdapter.updateList(updatedOrders);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (orderAdapter != null) {
            SessionManager session = new SessionManager(this);
            DatabaseHelper db = DatabaseHelper.getInstance(this);
            int artisanId = db.getUserId(session.getUserEmail());
            filterOrders(db, artisanId);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchHandler != null) {
            searchHandler.removeCallbacksAndMessages(null);
        }
    }
}
