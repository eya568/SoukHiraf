package com.example.myapplication.ui.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.model.Product;
import com.example.myapplication.ui.shop.ProductDetailsActivity;

import java.util.ArrayList;
import java.util.List;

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

        String imageUri = product.getImageUri();
        if (imageUri != null && imageUri.contains(",")) {
            imageUri = imageUri.split(",")[0];
        }

        Glide.with(holder.itemView.getContext())
                .load(imageUri)
                .placeholder(R.drawable.place_holder_artisan)
                .error(R.drawable.place_holder_artisan)
                .into(holder.ivImage);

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
        TextView tvName, tvCraft, tvPrice;
        ImageView ivImage;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvArtisanName);
            tvCraft = itemView.findViewById(R.id.tvArtisanCraft);
            tvPrice = itemView.findViewById(R.id.tvArtisanPrice);
            ivImage = itemView.findViewById(R.id.ivArtisanImage);
        }
    }
}
