package com.example.myapplication.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Artisan;

import java.util.List;

/**
 * Adapter responsible for displaying artisan profile summary cards in RecyclerView feeds.
 * Binds artisan metadata (name, craft speciality, pricing tiers, and local drawable imagery).
 */
public class ArtisanAdapter extends RecyclerView.Adapter<ArtisanAdapter.ArtisanViewHolder> {

    private final List<Artisan> artisanList;

    public ArtisanAdapter(List<Artisan> artisanList) {
        this.artisanList = artisanList;
    }

    @NonNull
    @Override
    public ArtisanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate custom artisan card layout (called only when RecyclerView needs a brand-new row view)
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artisan_card, parent, false);
        return new ArtisanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtisanViewHolder holder, int position) {
        // Fills the recycled row with data corresponding to the adapter position
        Artisan currentArtisan = artisanList.get(position);
        holder.tvName.setText(currentArtisan.getName());
        holder.tvCraft.setText(currentArtisan.getCraft());
        holder.tvPrice.setText(currentArtisan.getPrice());
        holder.ivImage.setImageResource(currentArtisan.getImageResId());
    }

    @Override
    public int getItemCount() {
        return artisanList.size();
    }

    /**
     * ViewHolder implements the View-Holder pattern.
     * Caches references to child views via findViewById() during initial inflation.
     * This avoids expensive, repetitive layout tree traversals during fast scrolling,
     * preventing UI stutter (jank) and ensuring smooth performance.
     */
    public static class ArtisanViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCraft, tvPrice;
        ImageView ivImage;

        public ArtisanViewHolder(@NonNull View itemView) {
            super(itemView);
            // Cache view references to avoid redundant findViewById lookups during scrolling
            tvName = itemView.findViewById(R.id.tvArtisanName);
            tvCraft = itemView.findViewById(R.id.tvArtisanCraft);
            tvPrice = itemView.findViewById(R.id.tvArtisanPrice);
            ivImage = itemView.findViewById(R.id.ivArtisanImage);
        }
    }
}
