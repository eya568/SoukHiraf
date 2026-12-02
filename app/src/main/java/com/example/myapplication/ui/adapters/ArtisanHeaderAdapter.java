package com.example.myapplication.ui.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;

public class ArtisanHeaderAdapter extends RecyclerView.Adapter<ArtisanHeaderAdapter.HeaderViewHolder> {

    @NonNull
    @Override
    public HeaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artisan_header, parent, false);
        return new HeaderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HeaderViewHolder holder, int position) {
        // Static header layout; no dynamic data binding needed at this position.
    }

    @Override
    public int getItemCount() {
        return 1; // Single header view item
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            // Wire profile button click listener to launch artisan profile activity
            View btnProfile = itemView.findViewById(R.id.btnProfile);
            if (btnProfile != null) {
                btnProfile.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), ArtisanProfileActivity.class);
                    v.getContext().startActivity(intent);
                });
            }
        }
    }
}
