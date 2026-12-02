package com.example.myapplication.ui.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;

public class ArtisanHeaderAdapter extends RecyclerView.Adapter<ArtisanHeaderAdapter.HeaderViewHolder> {

    private final String shopName;

    public ArtisanHeaderAdapter(String shopName) {
        this.shopName = shopName;
    }

    public ArtisanHeaderAdapter() {
        this("Amira's Kitchen");
    }

    @NonNull
    @Override
    public HeaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artisan_header, parent, false);
        return new HeaderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HeaderViewHolder holder, int position) {
        holder.bind(shopName);
    }

    @Override
    public int getItemCount() {
        return 1; // Single header view item
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvShopName;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvShopName = itemView.findViewById(R.id.tvShopName);
            // Wire profile button click listener to launch artisan profile activity
            View btnProfile = itemView.findViewById(R.id.btnProfile);
            if (btnProfile != null) {
                btnProfile.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), ArtisanProfileActivity.class);
                    v.getContext().startActivity(intent);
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
