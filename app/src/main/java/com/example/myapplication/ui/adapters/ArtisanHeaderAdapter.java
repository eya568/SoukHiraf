package com.example.myapplication.ui.adapters;

import android.content.Context;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.ui.artisan.ArtisanOrdersActivity;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;

public class ArtisanHeaderAdapter extends RecyclerView.Adapter<ArtisanHeaderAdapter.HeaderViewHolder> {

    public interface OnHeaderActionListener {
        void onSearchQueryChanged(String query);
    }

    private final String shopName;
    private final OnHeaderActionListener listener;

    public ArtisanHeaderAdapter(String shopName, OnHeaderActionListener listener) {
        this.shopName = shopName;
        this.listener = listener;
    }

    public ArtisanHeaderAdapter(String shopName) {
        this(shopName, null);
    }

    public ArtisanHeaderAdapter() {
        this("Amira's Kitchen", null);
    }

    @NonNull
    @Override
    public HeaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artisan_header, parent, false);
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
        private final EditText etSearch;

        public HeaderViewHolder(@NonNull View itemView, OnHeaderActionListener listener) {
            super(itemView);
            tvShopName = itemView.findViewById(R.id.tvShopName);
            etSearch = itemView.findViewById(R.id.etSearchRequests);

            View btnProfile = itemView.findViewById(R.id.btnProfile);
            if (btnProfile != null) {
                btnProfile.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), ArtisanProfileActivity.class);
                    v.getContext().startActivity(intent);
                });
            }

            View tvSeeAll = itemView.findViewById(R.id.tvSeeAllOrders);
            if (tvSeeAll != null) {
                tvSeeAll.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), ArtisanOrdersActivity.class);
                    v.getContext().startActivity(intent);
                });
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

                etSearch.setOnEditorActionListener((v, actionId, event) -> {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                        }
                        return true;
                    }
                    return false;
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
