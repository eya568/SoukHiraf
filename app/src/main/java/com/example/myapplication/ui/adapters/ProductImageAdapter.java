package com.example.myapplication.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.util.ImageUtils;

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
        Context context = holder.itemView.getContext();
        Object resolvedTarget = ImageUtils.resolveImageLoadTarget(context, imageUris.get(position));
        Object loadTarget = resolvedTarget != null ? resolvedTarget : R.drawable.placeholder_image;

        Glide.with(context)
                .load(loadTarget)
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.placeholder_image)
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
