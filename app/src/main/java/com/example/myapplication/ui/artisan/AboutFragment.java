package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.view.ContextThemeWrapper;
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
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class AboutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);

        int artisanId = 0;
        if (getActivity() != null && getActivity().getIntent() != null) {
            artisanId = getActivity().getIntent().getIntExtra("ARTISAN_ID", 0);
        }

        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        if (artisanId == 0) {
            SessionManager session = new SessionManager(requireContext());
            artisanId = db.getUserId(session.getUserEmail());
        }

        DatabaseHelper.ArtisanProfileData artisanData = db.getArtisanById(artisanId);
        TextView tvStory = view.findViewById(R.id.tvStory);
        ChipGroup chipGroupZones = view.findViewById(R.id.chipGroupZones);
        ChipGroup chipGroupSpecialities = view.findViewById(R.id.chipGroupSpecialities);

        if (artisanData != null) {
            if (tvStory != null) {
                if (artisanData.bio != null && !artisanData.bio.isEmpty()) {
                    tvStory.setText(artisanData.bio);
                } else {
                    tvStory.setText("No story or bio provided yet.");
                }
            }

            // Dynamic Delivery Zone from Artisan Location
            if (chipGroupZones != null && artisanData.location != null && !artisanData.location.isEmpty()) {
                chipGroupZones.removeAllViews();
                String[] zones = artisanData.location.split(",");
                for (String zone : zones) {
                    ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(requireContext(), R.style.SoukChipStyle_Tunis);
                    Chip chip = new Chip(contextThemeWrapper);
                    chip.setText(zone.trim());
                    chip.setCheckable(false);
                    chip.setClickable(false);
                    chipGroupZones.addView(chip);
                }
            }

            // Dynamic Specialities from Artisan Sourcing / Business Type
            if (chipGroupSpecialities != null && artisanData.sourcing != null && !artisanData.sourcing.isEmpty()) {
                chipGroupSpecialities.removeAllViews();
                String[] specialities = artisanData.sourcing.split(",");
                for (String spec : specialities) {
                    ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(requireContext(), R.style.SoukChipStyle_Tunis);
                    Chip chip = new Chip(contextThemeWrapper);
                    chip.setText(spec.trim());
                    chip.setCheckable(false);
                    chip.setClickable(false);
                    chipGroupSpecialities.addView(chip);
                }
            }
        }

        return view;
    }
}
