package com.example.myapplication.ui.adapters;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.ui.artisan.ArtisanProfileActivity;
import com.example.myapplication.ui.shop.ShopOwnerProfileActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter managing the customer marketplace home header.
 * Handles dynamic shop name display, category filter chip selection (with stable language-agnostic tags),
 * real-time search filtering, zone filtering, sorting options, and role-aware profile button navigation.
 */
public class HeaderAdapter extends RecyclerView.Adapter<HeaderAdapter.HeaderViewHolder> {

    public interface OnHeaderActionListener {
        void onCategorySelected(String categoryTag);
        void onSearchQueryChanged(String query);
        void onZoneSelected(String zone);
        void onSortSelected(String sortBy);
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

    public void resetFilters() {
        if (holderRef != null) {
            holderRef.reset();
        }
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvShopName;
        private final ChipGroup chipGroupMaking;
        private final EditText etSearch;
        private final Spinner spinnerZone;
        private final Spinner spinnerSort;

        public HeaderViewHolder(@NonNull View itemView, OnHeaderActionListener listener) {
            super(itemView);
            tvShopName = itemView.findViewById(R.id.tvShopName);
            chipGroupMaking = itemView.findViewById(R.id.chipGroupMaking);
            etSearch = itemView.findViewById(R.id.etSearch);
            spinnerZone = itemView.findViewById(R.id.spinnerZone);
            spinnerSort = itemView.findViewById(R.id.spinnerSort);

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
                    if (chip != null && chip.getTag() != null) {
                        listener.onCategorySelected(chip.getTag().toString());
                    } else {
                        listener.onCategorySelected("ALL");
                    }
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
            }

            // Zone Spinner setup
            if (spinnerZone != null) {
                List<String> zones = new ArrayList<>();
                zones.add(itemView.getContext().getString(R.string.zone_all));
                try {
                    DatabaseHelper db = DatabaseHelper.getInstance(itemView.getContext());
                    zones.addAll(db.getDistinctArtisanLocations());
                } catch (Exception ignored) {}

                ArrayAdapter<String> zoneAdapter = new ArrayAdapter<>(itemView.getContext(), R.layout.item_spinner, zones);
                zoneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerZone.setAdapter(zoneAdapter);
                spinnerZone.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (listener != null) {
                            // Position 0 is "All Tunisia" -> pass null
                            String zone = (position == 0) ? null : zones.get(position);
                            listener.onZoneSelected(zone);
                        }
                    }
                    @Override public void onNothingSelected(AdapterView<?> parent) {}
                });
            }

            // Sort Spinner setup
            if (spinnerSort != null) {
                String[] sortLabels = {
                        itemView.getContext().getString(R.string.sort_latest),
                        itemView.getContext().getString(R.string.sort_price_asc),
                        itemView.getContext().getString(R.string.sort_price_desc),
                        itemView.getContext().getString(R.string.sort_top_rated)
                };
                String[] sortValues = {"LATEST", "PRICE_ASC", "PRICE_DESC", "TOP_RATED"};

                ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(itemView.getContext(), R.layout.item_spinner, sortLabels);
                sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerSort.setAdapter(sortAdapter);
                spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (listener != null) {
                            listener.onSortSelected(sortValues[position]);
                        }
                    }
                    @Override public void onNothingSelected(AdapterView<?> parent) {}
                });
            }
        }

        public void bind(String shopName) {
            if (shopName != null && !shopName.isEmpty() && tvShopName != null) {
                tvShopName.setText(shopName);
            }
        }

        public void reset() {
            if (chipGroupMaking != null) {
                chipGroupMaking.check(R.id.chipAll);
            }
            if (spinnerZone != null) {
                spinnerZone.setSelection(0);
            }
            if (spinnerSort != null) {
                spinnerSort.setSelection(0);
            }
            if (etSearch != null) {
                etSearch.setText("");
            }
        }
    }
}
