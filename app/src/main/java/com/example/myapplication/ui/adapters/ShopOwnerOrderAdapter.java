package com.example.myapplication.ui.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.DatabaseHelper;
import com.example.myapplication.data.SessionManager;
import com.example.myapplication.model.Order;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

        holder.btnMessageArtisan.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Opening chat with artisan...", Toast.LENGTH_SHORT).show();
        });

        holder.itemView.setOnClickListener(v -> showShopOwnerOrderDialog(v.getContext(), order));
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
            btnPrimary.setText("Cancel Order");
            btnPrimary.setVisibility(View.VISIBLE);
            btnPrimary.setOnClickListener(v -> {
                boolean updated = db.updateOrderStatus(order.getId(), "CANCELLED", role);
                if (updated) {
                    Toast.makeText(context, "Order Cancelled", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (listener != null) listener.onOrderStatusUpdated();
                } else {
                    Toast.makeText(context, "Unable to cancel order.", Toast.LENGTH_SHORT).show();
                }
            });
        } else if ("READY".equals(status)) {
            btnPrimary.setText("Confirm Received (Complete)");
            btnPrimary.setVisibility(View.VISIBLE);
            btnPrimary.setOnClickListener(v -> {
                boolean updated = db.updateOrderStatus(order.getId(), "COMPLETED", role);
                if (updated) {
                    Toast.makeText(context, "Order Confirmed & Completed!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (listener != null) listener.onOrderStatusUpdated();
                } else {
                    Toast.makeText(context, "Unable to complete order.", Toast.LENGTH_SHORT).show();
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
        TextView tvArtisanName, tvPlacedInfo, tvOrderStatus, tvItemBreakdown, tvTotalPrice, tvLocationNote;
        ImageView ivArtisanAvatar, btnMessageArtisan;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvArtisanName = itemView.findViewById(R.id.tvArtisanName);
            tvPlacedInfo = itemView.findViewById(R.id.tvPlacedInfo);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvItemBreakdown = itemView.findViewById(R.id.tvItemBreakdown);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            tvLocationNote = itemView.findViewById(R.id.tvLocationNote);
            ivArtisanAvatar = itemView.findViewById(R.id.ivArtisanAvatar);
            btnMessageArtisan = itemView.findViewById(R.id.btnMessageArtisan);
        }

        public void bind(Order order) {
            tvArtisanName.setText(order.getCustomerName());
            tvPlacedInfo.setText("Placed recently · Delivery scheduled");
            tvItemBreakdown.setText(order.getOrderDetails());
            tvTotalPrice.setText("560 DT");

            String status = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "PENDING";
            tvOrderStatus.setText(status);

            if ("COMPLETED".equals(status)) {
                tvOrderStatus.setTextColor(Color.parseColor("#2E7D32"));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_tag_green);
            } else if ("READY".equals(status)) {
                tvOrderStatus.setTextColor(Color.parseColor("#673AB7"));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else if ("IN_PROGRESS".equals(status)) {
                tvOrderStatus.setTextColor(Color.parseColor("#D97706"));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else if ("ACCEPTED".equals(status)) {
                tvOrderStatus.setTextColor(Color.parseColor("#89471F"));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else if ("REJECTED".equals(status) || "CANCELLED".equals(status)) {
                tvOrderStatus.setTextColor(Color.parseColor("#D32F2F"));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_search_bar);
            } else { // PENDING / NEW
                tvOrderStatus.setTextColor(Color.parseColor("#C05A38"));
                tvOrderStatus.setBackgroundResource(R.drawable.bg_tag_orange);
            }

            ivArtisanAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }
    }
}
