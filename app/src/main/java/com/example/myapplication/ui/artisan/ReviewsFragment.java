package com.example.myapplication.ui.artisan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Review;
import com.example.myapplication.ui.adapters.ReviewAdapter;

import java.util.ArrayList;
import java.util.List;

public class ReviewsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reviews, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.rvReviews);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        List<Review> reviewList = new ArrayList<>();
        reviewList.add(new Review("Café Bloom", "2 days ago", "Amira's macaron boxes are always fresh and delivered on time. Our customers love them!", R.drawable.place_holder_artisan, 5.0f));
        reviewList.add(new Review("Maison Tunis", "1 week ago", "Excellent communication and quality craftsmanship. Highly recommended for local shops.", R.drawable.place_holder_artisan, 5.0f));
        reviewList.add(new Review("Le Petit Coin", "2 weeks ago", "Great products and beautiful packaging. Will order again!", R.drawable.place_holder_artisan, 4.5f));

        ReviewAdapter adapter = new ReviewAdapter(reviewList);
        recyclerView.setAdapter(adapter);

        return view;
    }
}
