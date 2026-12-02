package com.example.myapplication.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Review;

import com.example.myapplication.util.TimeUtils;

import java.util.List;

/**
 * Adapter responsible for displaying customer reviews and star rating breakdowns for artisans.
 * Formats numerical ratings into visual star strings (★/☆) and binds review comments, user names, and dates.
 */
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final List<Review> reviewList;

    public ReviewAdapter(List<Review> reviewList) {
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review_card, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);
        holder.tvUserName.setText(review.getUserName());
        holder.tvReviewDate.setText(TimeUtils.getFormattedTimeAgo(review.getDate()));
        holder.tvComment.setText(review.getComment());
        holder.ivAvatar.setImageResource(review.getUserImageResId());

        // Convert numerical rating (1-5) into visual star representation
        float rating = review.getRating();
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < (int) rating; i++) {
            stars.append("★");
        }
        for (int i = (int) rating; i < 5; i++) {
            stars.append("☆");
        }
        if (holder.tvRatingStars != null) {
            holder.tvRatingStars.setText(stars.toString());
        }
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvReviewDate, tvComment, tvRatingStars;
        ImageView ivAvatar;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvReviewDate = itemView.findViewById(R.id.tvReviewDate);
            tvComment = itemView.findViewById(R.id.tvComment);
            tvRatingStars = itemView.findViewById(R.id.tvRatingStars);
            ivAvatar = itemView.findViewById(R.id.ivUserAvatar);
        }
    }
}
