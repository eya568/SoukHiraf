package com.example.myapplication.util;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.ui.artisan.ArtisanHomeActivity;
import com.example.myapplication.ui.artisan.ArtisanOrdersActivity;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;
import com.example.myapplication.ui.common.SettingsActivity;
import com.example.myapplication.ui.shop.HomeActivity;
import com.example.myapplication.ui.shop.ShopOwnerOrdersActivity;
import com.example.myapplication.ui.shop.ShopOwnerProfileActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NavigationUtils {

    public static void setupBottomNavigation(Activity activity, BottomNavigationView bottomNav, int currentSelectedItemId) {
        if (bottomNav == null || activity == null) return;

        bottomNav.setSelectedItemId(currentSelectedItemId);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == currentSelectedItemId) {
                return true;
            }

            SessionManager session = new SessionManager(activity);
            String role = session.getUserRole();
            boolean isArtisan = "ARTISAN".equalsIgnoreCase(role);

            Class<?> targetClass = null;

            if (itemId == R.id.nav_home) {
                targetClass = isArtisan ? ArtisanHomeActivity.class : HomeActivity.class;
            } else if (itemId == R.id.nav_orders) {
                targetClass = isArtisan ? ArtisanOrdersActivity.class : ShopOwnerOrdersActivity.class;
            } else if (itemId == R.id.nav_my_shop) {
                targetClass = isArtisan ? ArtisanProfileActivity.class : ShopOwnerProfileActivity.class;
            } else if (itemId == R.id.nav_settings) {
                targetClass = SettingsActivity.class;
            } else if (itemId == R.id.nav_messages) {
                Toast.makeText(activity, "Messages feature coming soon!", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (targetClass != null) {
                Intent intent = new Intent(activity, targetClass);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                activity.finish();
                return true;
            }
            return false;
        });
    }
}
