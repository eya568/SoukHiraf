package com.example.myapplication.ui.adapters;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;
import com.example.myapplication.ui.shop.ShopOwnerProfileActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/**
 * Adapter managing the customer marketplace home header.
 * Handles dynamic shop name display, category filter chip selection, real-time search filtering,
 * and role-aware profile button navigation (Shop Owner vs. Artisan profile).
 */
public class HeaderAdapter extends RecyclerView.Adapter<HeaderAdapter.HeaderViewHolder> {

    public interface OnHeaderActionListener {
        void onCategorySelected(String category);
        void onSearchQueryChanged(String query);
    }

    private final OnHeaderActionListener listener;
    private final String shopName;

    public HeaderAdapter(String shopName, OnHeaderActionListener listener) {
        this.shopName = shopName;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HeaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_header, parent, false);
        return new HeaderViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull HeaderViewHolder holder, int position) {
        holder.bind(shopName);
    }

    @Override
    public int getItemCount() {
        return 1;
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvShopName;
        private final ChipGroup chipGroupMaking;
        private final EditText etSearch;

        public HeaderViewHolder(@NonNull View itemView, OnHeaderActionListener listener) {
            super(itemView);
            tvShopName = itemView.findViewById(R.id.tvShopName);
            chipGroupMaking = itemView.findViewById(R.id.chipGroupMaking);
            etSearch = itemView.findViewById(R.id.etSearch);

            // Role-aware profile button navigation
            View btnProfile = itemView.findViewById(R.id.btnProfile);
            if (btnProfile != null) {
                btnProfile.setOnClickListener(v -> {
                    SessionManager sessionManager = new SessionManager(v.getContext());
                    String role = sessionManager.getUserRole();
                    Intent intent;
                    if ("SHOP_OWNER".equalsIgnoreCase(role)) {
                        intent = new Intent(v.getContext(), ShopOwnerProfileActivity.class);
                    } else {
                        intent = new Intent(v.getContext(), ArtisanProfileActivity.class);
                    }
                    v.getContext().startActivity(intent);
                });
            }

            if (chipGroupMaking != null && listener != null) {
                chipGroupMaking.setOnCheckedChangeListener((group, checkedId) -> {
                    Chip chip = group.findViewById(checkedId);
                    if (chip != null) {
                        listener.onCategorySelected(chip.getText().toString());
                    } else {
                        listener.onCategorySelected("All");
                    }
                });
            }

            // Real-time search query text watcher callback
            if (etSearch != null && listener != null) {
                etSearch.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        listener.onSearchQueryChanged(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            }
        }

        public void bind(String shopName) {
            if (shopName != null && !shopName.isEmpty() && tvShopName != null) {
                tvShopName.setText(shopName);
            }
        }
    }
}
