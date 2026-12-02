package com.example.myapplication.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;

import java.util.List;

/**
 * Adapter for displaying thumbnail image previews during product creation and editing.
 * Loads image URIs using Glide and hides remove buttons when previewing in non-editable views.
 */
public class ProductImageAdapter extends RecyclerView.Adapter<ProductImageAdapter.ImageViewHolder> {

    private final List<String> imageUris;

    public ProductImageAdapter(List<String> imageUris) {
        this.imageUris = imageUris;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_image_preview, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String uri = imageUris.get(position);
        Glide.with(holder.itemView.getContext())
                .load(uri)
                .placeholder(R.drawable.place_holder_artisan)
                .error(R.drawable.place_holder_artisan)
                .into(holder.ivThumb);

        if (holder.btnRemoveThumb != null) {
            holder.btnRemoveThumb.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return imageUris.size();
    }

    public static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb, btnRemoveThumb;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            btnRemoveThumb = itemView.findViewById(R.id.btnRemoveThumb);
        }
    }
}
