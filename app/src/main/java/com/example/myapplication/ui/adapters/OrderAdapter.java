package com.example.myapplication.ui.adapters;

import android.content.Context;
import android.graphics.Color;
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
import com.example.myapplication.util.TimeUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter responsible for managing artisan order pipeline cards and state transition workflows.
 * Handles dynamic status badge styling, review badge replacement, and bottom sheet action dialogs
 * enforcing order state machine rules (New -> Accepted -> In Progress -> Ready -> Completed).
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderStatusUpdatedListener {
        void onOrderStatusUpdated();
    }

    private final List<Order> orderList;
    private final OnOrderStatusUpdatedListener listener;

    public OrderAdapter(List<Order> orderList, OnOrderStatusUpdatedListener listener) {
        this.orderList = new ArrayList<>(orderList != null ? orderList : new ArrayList<>());
        this.listener = listener;
    }

    public OrderAdapter(List<Order> orderList) {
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_card, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order);

        // Open status update action sheet when clicking order card
        holder.itemView.setOnClickListener(v -> showUpdateStatusDialog(v.getContext(), order));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    /**
     * Displays a role-aware bottom sheet dialog for advancing or cancelling order lifecycle states.
     * Validates database product availability before allowing artisans to accept orders.
     */
    private void showUpdateStatusDialog(Context context, Order order) {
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

        String currentStatus = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "NEW";
        tvStatusValue.setText(currentStatus);

        SessionManager session = new SessionManager(context);
        String role = session.getUserRole();
        DatabaseHelper db = DatabaseHelper.getInstance(context);

        if ("COMPLETED".equals(currentStatus) || "REJECTED".equals(currentStatus) || "CANCELLED".equals(currentStatus)) {
            btnPrimary.setVisibility(View.GONE);
            btnSecondary.setVisibility(View.GONE);
            tvSummary.append("\n\n[Order is finalized (" + currentStatus + ")]");
        } else if ("ARTISAN".equalsIgnoreCase(role)) {
            // --- LOGIC: Artisan Order Status Management ---
            if ("NEW".equals(currentStatus) || "PENDING".equals(currentStatus)) {
                btnPrimary.setText("Accept Order");
                btnPrimary.setVisibility(View.VISIBLE);
                btnSecondary.setText("Decline / Cancel");
                btnSecondary.setVisibility(View.VISIBLE);

                // Accept Order action
                btnPrimary.setOnClickListener(v -> {
                    boolean updated = db.updateOrderStatus(order.getId(), "ACCEPTED", role);
                    if (updated) {
                        Toast.makeText(context, "Order Accepted!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    } else {
                        Toast.makeText(context, "Cannot accept order: Product is no longer available or order was cancelled.", Toast.LENGTH_LONG).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    }
                });

                // Decline / Cancel Order action
                btnSecondary.setOnClickListener(v -> {
                    boolean updated = db.updateOrderStatus(order.getId(), "CANCELLED", role);
                    if (updated) {
                        Toast.makeText(context, "Order Declined.", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    }
                });
            } else if ("ACCEPTED".equals(currentStatus)) {
                btnPrimary.setText("Start Production");
                btnPrimary.setVisibility(View.VISIBLE);
                btnSecondary.setText("Cancel Order");
                btnSecondary.setVisibility(View.VISIBLE);

                // Start Production action
                btnPrimary.setOnClickListener(v -> {
                    boolean updated = db.updateOrderStatus(order.getId(), "IN_PROGRESS", role);
                    if (updated) {
                        Toast.makeText(context, "Production Started (In Progress)", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    }
                });

                btnSecondary.setOnClickListener(v -> {
                    boolean updated = db.updateOrderStatus(order.getId(), "CANCELLED", role);
                    if (updated) {
                        Toast.makeText(context, "Order Cancelled.", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    }
                });
            } else if ("IN_PROGRESS".equals(currentStatus)) {
                btnPrimary.setText("Mark as Ready (Shipped / Ready for Pickup)");
                btnPrimary.setVisibility(View.VISIBLE);
                btnSecondary.setVisibility(View.GONE);

                // Mark as Ready action
                btnPrimary.setOnClickListener(v -> {
                    boolean updated = db.updateOrderStatus(order.getId(), "READY", role);
                    if (updated) {
                        Toast.makeText(context, "Order marked as Ready!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    }
                });
            } else if ("READY".equals(currentStatus)) {
                btnPrimary.setVisibility(View.GONE);
                btnSecondary.setVisibility(View.GONE);
                tvSummary.append("\n\n[Waiting for customer confirmation of receipt]");
            }
        } else {
            // --- LOGIC: Customer Order Actions & Confirm Receipt ---
            if ("NEW".equals(currentStatus) || "PENDING".equals(currentStatus) || "ACCEPTED".equals(currentStatus)) {
                btnPrimary.setText("Cancel Order");
                btnPrimary.setVisibility(View.VISIBLE);
                btnSecondary.setVisibility(View.GONE);

                btnPrimary.setOnClickListener(v -> {
                    boolean updated = db.updateOrderStatus(order.getId(), "CANCELLED", role);
                    if (updated) {
                        Toast.makeText(context, "Order Cancelled.", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    }
                });
            } else if ("READY".equals(currentStatus)) {
                btnPrimary.setText("Confirm Received (Complete)");
                btnPrimary.setVisibility(View.VISIBLE);
                btnSecondary.setVisibility(View.GONE);

                // Confirm Received / Mark Completed action
                btnPrimary.setOnClickListener(v -> {
                    boolean updated = db.updateOrderStatus(order.getId(), "COMPLETED", role);
                    if (updated) {
                        Toast.makeText(context, "Order Confirmed & Completed!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) listener.onOrderStatusUpdated();
                    }
                });
            } else {
                btnPrimary.setVisibility(View.GONE);
                btnSecondary.setVisibility(View.GONE);
                tvSummary.append("\n\n[Order is in production pipeline]");
            }
        }
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails, tvTime, tvStatus, tvReviewedBadge;
        ImageView ivImage;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvOrderTitle);
            tvDetails = itemView.findViewById(R.id.tvOrderDetails);
            tvTime = itemView.findViewById(R.id.tvOrderTime);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvReviewedBadge = itemView.findViewById(R.id.tvReviewedBadge);
            ivImage = itemView.findViewById(R.id.ivOrderImage);
        }

        public void bind(Order order) {
            tvTitle.setText(order.getCustomerName());
            tvDetails.setText(order.getOrderDetails());
            // Format order timestamp dynamically using TimeUtils relative formatting
            tvTime.setText(TimeUtils.getFormattedTimeAgo(order.getTimeAgo()));

            if (tvStatus != null) {
                String status = order.getStatus() != null ? order.getStatus() : "NEW";
                tvStatus.setText(status);

                int pL = tvStatus.getPaddingLeft();
                int pT = tvStatus.getPaddingTop();
                int pR = tvStatus.getPaddingRight();
                int pB = tvStatus.getPaddingBottom();

                if ("COMPLETED".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_completed));
                    tvStatus.setBackgroundResource(R.drawable.bg_tag_green);
                } else if ("READY".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_ready));
                    tvStatus.setBackgroundResource(R.drawable.bg_search_bar);
                } else if ("IN_PROGRESS".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_in_progress));
                    tvStatus.setBackgroundResource(R.drawable.bg_search_bar);
                } else if ("ACCEPTED".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_accepted));
                    tvStatus.setBackgroundResource(R.drawable.bg_search_bar);
                } else if ("REJECTED".equalsIgnoreCase(status) || "CANCELLED".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_cancelled));
                    tvStatus.setBackgroundResource(R.drawable.bg_search_bar);
                } else {
                    tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                    tvStatus.setBackgroundResource(R.drawable.bg_tag_orange);
                }
                tvStatus.setPadding(pL > 0 ? pL : 24, pT > 0 ? pT : 8, pR > 0 ? pR : 24, pB > 0 ? pB : 8);
            }

            // Check if order has been reviewed; if so, replace status tag with review star badge
            DatabaseHelper db = DatabaseHelper.getInstance(itemView.getContext());
            Review review = db.getReviewForOrder(order.getId());

            if (review != null) {
                if (tvStatus != null) tvStatus.setVisibility(View.GONE);
                if (tvReviewedBadge != null) {
                    tvReviewedBadge.setVisibility(View.VISIBLE);
                    int rCount = Math.max(0, Math.min(5, (int) review.getRating()));
                    StringBuilder sb = new StringBuilder("Reviewed ");
                    for (int i = 0; i < rCount; i++) {
                        sb.append("⭐");
                    }
                    tvReviewedBadge.setText(sb.toString());
                }
            } else {
                if (tvStatus != null) tvStatus.setVisibility(View.VISIBLE);
                if (tvReviewedBadge != null) {
                    tvReviewedBadge.setVisibility(View.GONE);
                }
            }

            if (ivImage != null) {
                int customerId = db.getUserId(order.getCustomerName());
                DatabaseHelper.ArtisanProfileData shopOwner = db.getArtisanById(customerId);
                String profileImg = (shopOwner != null) ? shopOwner.profileImage : null;
                Glide.with(itemView.getContext())
                        .load(profileImg != null && !profileImg.trim().isEmpty() ? profileImg.trim() : R.drawable.profile_picture)
                        .placeholder(R.drawable.profile_picture)
                        .error(R.drawable.profile_picture)
                        .into(ivImage);
            }
        }
    }
}
