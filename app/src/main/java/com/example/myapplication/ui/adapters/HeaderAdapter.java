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

/**
 * Adapter managing the customer marketplace home header.
 * Handles dynamic shop name display, real-time search filtering, and opening the advanced filter bottom sheet.
 */
public class HeaderAdapter extends RecyclerView.Adapter<HeaderAdapter.HeaderViewHolder> {

    public interface OnHeaderActionListener {
        void onSearchQueryChanged(String query);
        void onFilterButtonClicked();
    }

    private final OnHeaderActionListener listener;
    private final String shopName;
    private HeaderViewHolder holderRef;

    public HeaderAdapter(String shopName, OnHeaderActionListener listener) {
        this.shopName = shopName;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HeaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_header, parent, false);
        holderRef = new HeaderViewHolder(view, listener);
        return holderRef;
    }

    @Override
    public void onBindViewHolder(@NonNull HeaderViewHolder holder, int position) {
        holder.bind(shopName);
    }

    @Override
    public int getItemCount() {
        return 1;
    }

    public void clearSearch() {
        if (holderRef != null) {
            holderRef.clearSearch();
        }
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvShopName;
        private final EditText etSearch;

        public HeaderViewHolder(@NonNull View itemView, OnHeaderActionListener listener) {
            super(itemView);
            tvShopName = itemView.findViewById(R.id.tvShopName);
            etSearch = itemView.findViewById(R.id.etSearch);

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

            View btnOpenFilters = itemView.findViewById(R.id.btnOpenFilters);
            if (btnOpenFilters != null && listener != null) {
                btnOpenFilters.setOnClickListener(v -> listener.onFilterButtonClicked());
            }

            if (etSearch != null && listener != null) {
                etSearch.addTextChangedListener(new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        listener.onSearchQueryChanged(s.toString());
                    }
                    @Override public void afterTextChanged(Editable s) {}
                });
            }
        }

        public void bind(String shopName) {
            if (shopName != null && !shopName.isEmpty() && tvShopName != null) {
                tvShopName.setText(shopName);
            }
        }

        public void clearSearch() {
            if (etSearch != null) {
                etSearch.setText("");
            }
        }
    }
}
