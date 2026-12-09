package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Product;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AboutFragment extends Fragment {

    private View rootView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_about, container, false);
        loadAboutData();
        return rootView;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAboutData();
    }

    private void loadAboutData() {
        if (rootView == null || getContext() == null) return;

        int artisanId = 0;
        if (getActivity() != null && getActivity().getIntent() != null) {
            artisanId = getActivity().getIntent().getIntExtra("ARTISAN_ID", 0);
        }

        DatabaseHelper db = DatabaseHelper.getInstance(getContext());
        if (artisanId == 0) {
            SessionManager session = new SessionManager(getContext());
            artisanId = db.getUserId(session.getUserEmail());
        }

        DatabaseHelper.ArtisanProfileData artisanData = db.getArtisanById(artisanId);
        TextView tvStory = rootView.findViewById(R.id.tvStory);
        ChipGroup chipGroupZones = rootView.findViewById(R.id.chipGroupZones);
        ChipGroup chipGroupSpecialities = rootView.findViewById(R.id.chipGroupSpecialities);

        if (artisanData != null) {
            if (tvStory != null) {
                if (artisanData.bio != null && !artisanData.bio.isEmpty()) {
                    tvStory.setText(artisanData.bio);
                } else {
                    tvStory.setText(R.string.no_story_or_bio_provided_yet);
                }
            }

            // Dynamic Delivery Zone from Artisan Products
            if (chipGroupZones != null) {
                chipGroupZones.removeAllViews();
                List<Product> artisanProducts = db.getProductsByArtisanId(artisanId);
                Set<String> uniqueZones = new HashSet<>();
                if (artisanProducts != null) {
                    for (Product prod : artisanProducts) {
                        String zonesStr = prod.getDeliveryZones();
                        if (zonesStr != null && !zonesStr.trim().isEmpty()) {
                            for (String zone : zonesStr.split(",")) {
                                String trimmed = zone.trim();
                                if (!trimmed.isEmpty()) {
                                    uniqueZones.add(trimmed);
                                }
                            }
                        }
                    }
                }
                if (!uniqueZones.isEmpty()) {
                    for (String zone : uniqueZones) {
                        Chip chip = (Chip) LayoutInflater.from(getContext()).inflate(R.layout.item_chip, chipGroupZones, false);
                        chip.setText(zone);
                        chip.setCheckable(false);
                        chip.setClickable(false);
                        chipGroupZones.addView(chip);
                    }
                }
            }

            // Dynamic Specialities from Artisan Sourcing / Business Type
            if (chipGroupSpecialities != null && artisanData.sourcing != null && !artisanData.sourcing.isEmpty()) {
                chipGroupSpecialities.removeAllViews();
                String[] specialities = artisanData.sourcing.split(",");
                for (String spec : specialities) {
                    Chip chip = (Chip) LayoutInflater.from(getContext()).inflate(R.layout.item_chip, chipGroupSpecialities, false);
                    chip.setText(spec.trim());
                    chip.setCheckable(false);
                    chip.setClickable(false);
                    chipGroupSpecialities.addView(chip);
                }
            }
        }
    }
}
