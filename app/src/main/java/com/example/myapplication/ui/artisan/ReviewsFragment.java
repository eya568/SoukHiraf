package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Review;
import com.example.myapplication.ui.adapters.ReviewAdapter;

import java.util.List;

public class ReviewsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reviews, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.rvReviews);
        TextView tvEmpty = view.findViewById(R.id.tvEmptyReviews);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        int artisanId = 0;
        if (getActivity() != null && getActivity().getIntent() != null) {
            artisanId = getActivity().getIntent().getIntExtra("ARTISAN_ID", 0);
        }

        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        if (artisanId == 0) {
            SessionManager session = new SessionManager(requireContext());
            artisanId = db.getUserId(session.getUserEmail());
        }

        List<Review> reviewList = db.getReviewsByArtisanId(artisanId);
        if (reviewList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            if (tvEmpty != null) tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            if (tvEmpty != null) tvEmpty.setVisibility(View.GONE);
            ReviewAdapter adapter = new ReviewAdapter(reviewList);
            recyclerView.setAdapter(adapter);
        }

        return view;
    }
}
