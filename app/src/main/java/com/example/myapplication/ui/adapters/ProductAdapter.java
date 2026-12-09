package com.example.myapplication.ui.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.shop.ProductDetailsActivity;
import com.example.myapplication.util.ImageUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter responsible for rendering marketplace product cards in grids/lists.
 * Resolves artisan shop ownership names, loads product preview images via Glide,
 * manages status/new badges, and handles click navigation to ProductDetailsActivity.
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final List<Product> productList;
    private final OnProductClickListener listener;

    public ProductAdapter(List<Product> productList, OnProductClickListener listener) {
        this.productList = new ArrayList<>(productList != null ? productList : new ArrayList<>());
        this.listener = listener;
    }

    public ProductAdapter(List<Product> productList) {
        this(productList, null);
    }

    public void updateList(List<Product> newProducts) {
        this.productList.clear();
        if (newProducts != null) {
            this.productList.addAll(newProducts);
        }
        notifyDataSetChanged();
    }

    public void appendList(List<Product> newProducts) {
        if (newProducts != null && !newProducts.isEmpty()) {
            int startPosition = this.productList.size();
            this.productList.addAll(newProducts);
            notifyItemRangeInserted(startPosition, newProducts.size());
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artisan_card, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvName.setText(product.getName());

        // Resolve artisan shop name dynamically from database
        DatabaseHelper db = DatabaseHelper.getInstance(holder.itemView.getContext());
        DatabaseHelper.ArtisanProfileData artisan = db.getArtisanById(product.getArtisanId());
        String artisanName = null;
        if (artisan != null) {
            if (artisan.shopName != null && !artisan.shopName.isEmpty()) {
                artisanName = artisan.shopName;
            } else if (artisan.firstName != null && !artisan.firstName.isEmpty()) {
                artisanName = artisan.firstName + "'s Shop";
            }
        }
        if (artisanName == null || artisanName.isEmpty()) {
            artisanName = product.getArtisanName() != null ? product.getArtisanName() : "Artisan Craft";
        }
        holder.tvCraft.setText(artisanName);
        holder.tvPrice.setText(product.getPrice() != null ? product.getPrice() : "");

        Context context = holder.itemView.getContext();
        Object loadTarget = ImageUtils.resolveImageLoadTarget(context, product.getImageUri());
        if (loadTarget == null && artisan != null && artisan.profileImage != null) {
            loadTarget = ImageUtils.resolveImageLoadTarget(context, artisan.profileImage);
        }
        if (loadTarget == null) {
            loadTarget = R.drawable.placeholder_image;
        }

        // Load product thumbnail using Glide image loading library
        Glide.with(context)
                .load(loadTarget)
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.placeholder_image)
                .into(holder.ivImage);

        // Hide top-left chip entirely as requested
        if (holder.tvCardBadge != null) {
            holder.tvCardBadge.setVisibility(View.GONE);
        }

        // Bottom rating display: Show "Not reviewed yet" if unreviewed, else show dynamic star rating
        if (holder.tvArtisanRating != null) {
            String ratingBadge = db.getProductRatingBadge(product.getId());
            if ("New".equalsIgnoreCase(ratingBadge) || ratingBadge == null || ratingBadge.trim().isEmpty()) {
                holder.tvArtisanRating.setText(R.string.not_reviewed_yet);
                holder.tvArtisanRating.setTextColor(ContextCompat.getColor(context, R.color.sub_text));
            } else {
                String cleanRating = ratingBadge.replace("⭐", "").replace("★", "").trim();
                try {
                    float val = Float.parseFloat(cleanRating);
                    if (val == (int) val) {
                        holder.tvArtisanRating.setText(String.format(Locale.getDefault(), "★ %d.0", (int) val));
                    } else {
                        holder.tvArtisanRating.setText(String.format(Locale.getDefault(), "★ %.1f", val));
                    }
                } catch (Exception e) {
                    holder.tvArtisanRating.setText("★ " + cleanRating);
                }
                holder.tvArtisanRating.setTextColor(Color.parseColor("#FFC107"));
            }
            holder.tvArtisanRating.setVisibility(View.VISIBLE);
        }

        // Handle item click navigation to product details
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            } else {
                Intent intent = new Intent(v.getContext(), ProductDetailsActivity.class);
                intent.putExtra(ProductDetailsActivity.EXTRA_PRODUCT, product);
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCraft, tvPrice, tvCardBadge, tvArtisanRating;
        ImageView ivImage;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvArtisanName);
            tvCraft = itemView.findViewById(R.id.tvArtisanCraft);
            tvPrice = itemView.findViewById(R.id.tvArtisanPrice);
            tvCardBadge = itemView.findViewById(R.id.tvCardBadge);
            tvArtisanRating = itemView.findViewById(R.id.tvArtisanRating);
            ivImage = itemView.findViewById(R.id.ivArtisanImage);
        }
    }
}
