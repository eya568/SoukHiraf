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

        if (artisanData != null && tvStory != null) {
            if (artisanData.bio != null && !artisanData.bio.isEmpty()) {
                tvStory.setText(artisanData.bio);
            } else {
                tvStory.setText("No story or bio provided yet.");
            }
        }

        return view;
    }
}
