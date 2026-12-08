package com.example.myapplication.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Order;
import com.example.myapplication.model.Review;
import com.example.myapplication.util.ImageUtils;
import com.example.myapplication.util.TimeUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter responsible for managing customer (shop owner) order history cards.
 * Handles review submission and editing dialogs for completed orders, dynamic status badge color coding,
 * and time-ago formatting via TimeUtils.
 */
public class ShopOwnerOrderAdapter extends RecyclerView.Adapter<ShopOwnerOrderAdapter.OrderViewHolder> {

    public interface OnOrderStatusUpdatedListener {
        void onOrderStatusUpdated();
    }

    private final List<Order> orderList;
    private final OnOrderStatusUpdatedListener listener;

    public ShopOwnerOrderAdapter(List<Order> orderList, OnOrderStatusUpdatedListener listener) {
        this.orderList = new ArrayList<>(orderList != null ? orderList : new ArrayList<>());
        this.listener = listener;
    }

    public ShopOwnerOrderAdapter(List<Order> orderList) {
        this(orderList, null);
    }

    public void updateList(List<Order> newOrders) {
        this.orderList.clear();
        if (newOrders != null) {
            this.orderList.addAll(newOrders);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop_owner_order_card, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order);

        Context context = holder.itemView.getContext();
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        String status = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "NEW";

        // Show review action button on completed orders
        if ("COMPLETED".equals(status)) {
            holder.btnReview.setVisibility(View.VISIBLE);
            boolean alreadyReviewed = db.hasReviewedOrder(order.getId());
            if (alreadyReviewed) {
                holder.btnReview.setText(R.string.edit_review_button);
            } else {
                holder.btnReview.setText(R.string.leave_review_button);
            }
            holder.btnReview.setOnClickListener(v -> showLeaveReviewDialog(context, order));
        } else {
            holder.btnReview.setVisibility(View.GONE);
            holder.btnReview.setOnClickListener(null);
        }

        holder.btnMessageArtisan.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), R.string.messages_coming_soon, Toast.LENGTH_SHORT).show();
        });

        holder.itemView.setOnClickListener(v -> showShopOwnerOrderDialog(v.getContext(), order));
    }

    /**
     * Displays a bottom sheet dialog allowing shop owners to submit or edit 1-5 star reviews on completed orders.
     */
    private void showLeaveReviewDialog(Context context, Order order) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_leave_review, null);
        dialog.setContentView(view);

        TextView tvTitle = view.findViewById(R.id.tvReviewDialogTitle);
        ImageView[] stars = new ImageView[]{
                view.findViewById(R.id.star1),
                view.findViewById(R.id.star2),
                view.findViewById(R.id.star3),
                view.findViewById(R.id.star4),
                view.findViewById(R.id.star5)
        };
        EditText etComment = view.findViewById(R.id.etReviewComment);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveReview);

        DatabaseHelper db = DatabaseHelper.getInstance(context);
        SessionManager session = new SessionManager(context);

        String userEmail = session.getUserEmail();
        int userId = db.getUserId(userEmail);
        DatabaseHelper.ArtisanProfileData ownerData = db.getArtisanById(userId);
        String shopOwnerName = userEmail;
        if (ownerData != null && ownerData.shopName != null && !ownerData.shopName.isEmpty()) {
            shopOwnerName = ownerData.shopName;
        }

        final int[] selectedRating = {5};

        boolean alreadyReviewed = db.hasReviewedOrder(order.getId());
        if (alreadyReviewed) {
            if (tvTitle != null) tvTitle.setText(R.string.edit_review);
            Review existingReview = db.getReviewForOrder(order.getId());
            if (existingReview != null) {
                selectedRating[0] = Math.max(1, (int) existingReview.getRating());
                etComment.setText(existingReview.getComment());
            }
            btnSave.setText(R.string.update_review);
        }

        Runnable updateStarDisplay = () -> {
            for (int i = 0; i < stars.length; i++) {
                if (stars[i] != null) {
                    stars[i].setAlpha(i < selectedRating[0] ? 1.0f : 0.3f);
                }
            }
        };
        updateStarDisplay.run();

        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i + 1;
            if (stars[i] != null) {
                stars[i].setOnClickListener(v -> {
                    selectedRating[0] = starIndex;
                    updateStarDisplay.run();
                });
            }
        }

        final String finalShopOwnerName = shopOwnerName;
        btnSave.setOnClickListener(v -> {
            String comment = etComment.getText().toString().trim();
            if (comment.isEmpty()) {
                etComment.setError(context.getString(R.string.error_write_comment));
                return;
            }

            boolean success;
            if (alreadyReviewed) {
                success = db.updateReviewForOrder(order.getId(), selectedRating[0], comment);
            } else {
                String currentDate = String.valueOf(System.currentTimeMillis());
                success = db.insertReview(order.getId(), order.getArtisanId(), finalShopOwnerName, selectedRating[0], comment, currentDate);
            }

            if (success) {
                Toast.makeText(context, alreadyReviewed ? R.string.review_updated : R.string.review_submitted, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (listener != null) listener.onOrderStatusUpdated();
            } else {
                Toast.makeText(context, R.string.cannot_save_review_completed, Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showShopOwnerOrderDialog(Context context, Order order) {
        String status = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "NEW";

        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_update_order_status, null);
        dialog.setContentView(view);
        dialog.show();

        TextView tvCustomer = view.findViewById(R.id.tvOrderCustomer);
        TextView tvSummary = view.findViewById(R.id.tvOrderSummary);
        TextView tvStatusValue = view.findViewById(R.id.tvCurrentStatusValue);
        MaterialButton btnPrimary = view.findViewById(R.id.btnPrimaryAction);
        MaterialButton btnSecondary = view.findViewById(R.id.btnSecondaryAction);

        tvCustomer.setText(order.getCustomerName());
        tvSummary.setText(order.getOrderDetails());
        tvStatusValue.setText(status);

        SessionManager session = new SessionManager(context);
        String role = session.getUserRole();
        DatabaseHelper db = DatabaseHelper.getInstance(context);

        btnSecondary.setVisibility(View.GONE);

        if ("NEW".equals(status) || "PENDING".equals(status) || "ACCEPTED".equals(status)) {
            btnPrimary.setText(R.string.cancel_order);
            btnPrimary.setVisibility(View.VISIBLE);
            btnPrimary.setOnClickListener(v -> {
                boolean updated = db.updateOrderStatus(order.getId(), "CANCELLED", role);
                if (updated) {
                    Toast.makeText(context, R.string.order_cancelled, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (listener != null) listener.onOrderStatusUpdated();
                } else {
                    Toast.makeText(context, R.string.unable_to_cancel, Toast.LENGTH_SHORT).show();
                }
            });
        } else if ("READY".equals(status)) {
            btnPrimary.setText(R.string.confirm_received);
            btnPrimary.setVisibility(View.VISIBLE);
            btnPrimary.setOnClickListener(v -> {
                boolean updated = db.updateOrderStatus(order.getId(), "COMPLETED", role);
                if (updated) {
                    Toast.makeText(context, R.string.order_confirmed_completed, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (listener != null) listener.onOrderStatusUpdated();
                } else {
                    Toast.makeText(context, R.string.unable_to_complete, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            btnPrimary.setVisibility(View.GONE);
            tvSummary.append("\n\n[Order status: " + status + "]");
        }
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvArtisanName, tvPlacedInfo, tvOrderStatus, tvItemBreakdown, tvTotalPrice, tvLocationNote, tvReviewedBadge;
        ImageView ivArtisanAvatar, btnMessageArtisan;
        MaterialButton btnReview;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvArtisanName = itemView.findViewById(R.id.tvArtisanName);
            tvPlacedInfo = itemView.findViewById(R.id.tvPlacedInfo);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvReviewedBadge = itemView.findViewById(R.id.tvReviewedBadge);
            tvItemBreakdown = itemView.findViewById(R.id.tvItemBreakdown);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            tvLocationNote = itemView.findViewById(R.id.tvLocationNote);
            ivArtisanAvatar = itemView.findViewById(R.id.ivArtisanAvatar);
            btnMessageArtisan = itemView.findViewById(R.id.btnMessageArtisan);
            btnReview = itemView.findViewById(R.id.btnReview);
        }

        public void bind(Order order) {
            DatabaseHelper db = DatabaseHelper.getInstance(itemView.getContext());

            // 1. Dynamic Artisan Name & Location resolution
            String artisanName = null;
            String location = null;
            DatabaseHelper.ArtisanProfileData artisan = db.getArtisanById(order.getArtisanId());
            if (artisan != null) {
                if (artisan.shopName != null && !artisan.shopName.isEmpty()) {
                    artisanName = artisan.shopName;
                } else if (artisan.firstName != null && !artisan.firstName.isEmpty()) {
                    artisanName = artisan.firstName + "'s Shop";
                }
                location = artisan.location;
            }
            if (artisanName == null || artisanName.isEmpty()) {
                artisanName = order.getCustomerName() != null ? order.getCustomerName() : "Artisan";
            }
            tvArtisanName.setText(artisanName);

            if (ivArtisanAvatar != null) {
                String profileImg = (artisan != null) ? artisan.profileImage : null;
                Object target = ImageUtils.resolveImageLoadTarget(itemView.getContext(), profileImg);
                if (target == null) target = R.drawable.profile_picture;

                Glide.with(itemView.getContext())
                        .load(target)
                        .placeholder(R.drawable.profile_picture)
                        .error(R.drawable.profile_picture)
                        .into(ivArtisanAvatar);
            }

            // 2. Dynamic Time Info formatted via TimeUtils
            String timeAgo = TimeUtils.getFormattedTimeAgo(order.getTimeAgo());
            tvPlacedInfo.setText(timeAgo);

            // 3. Dynamic Order Breakdown
            String details = order.getOrderDetails() != null ? order.getOrderDetails() : "";
            tvItemBreakdown.setText(details);

            // 4. Dynamic Location
            if (location != null && !location.isEmpty()) {
                tvLocationNote.setText("📍 " + location);
            }

            // 5. Status & Review Badge Handling (No duplicate status badges)
            String status = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "PENDING";
            tvOrderStatus.setText(status);

            if ("COMPLETED".equals(status)) {
                tvOrderStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_completed));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_tag_green);
            } else if ("READY".equals(status)) {
                tvOrderStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_ready));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else if ("IN_PROGRESS".equals(status)) {
                tvOrderStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_in_progress));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else if ("ACCEPTED".equals(status)) {
                tvOrderStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_accepted));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else if ("REJECTED".equals(status) || "CANCELLED".equals(status)) {
                tvOrderStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_cancelled));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else { // PENDING / NEW
                tvOrderStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_tag_orange);
            }

            // Replace status tag with review badge if a review exists for this order
            Review review = db.getReviewForOrder(order.getId());
            if (review != null) {
                if (tvOrderStatus != null) tvOrderStatus.setVisibility(View.GONE);
                if (tvReviewedBadge != null) {
                    tvReviewedBadge.setVisibility(View.VISIBLE);
                    int count = Math.max(0, Math.min(5, (int) review.getRating()));
                    StringBuilder sb = new StringBuilder("Reviewed ");
                    for (int i = 0; i < count; i++) {
                        sb.append("⭐");
                    }
                    tvReviewedBadge.setText(sb.toString());
                }
            } else {
                if (tvOrderStatus != null) tvOrderStatus.setVisibility(View.VISIBLE);
                if (tvReviewedBadge != null) {
                    tvReviewedBadge.setVisibility(View.GONE);
                }
            }

            ivArtisanAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }
    }
}
