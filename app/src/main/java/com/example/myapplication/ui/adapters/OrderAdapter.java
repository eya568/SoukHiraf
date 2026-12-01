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
import com.example.myapplication.model.Order;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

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

        holder.itemView.setOnClickListener(v -> {
            showUpdateStatusDialog(v.getContext(), order);
        });
    }

    private void showUpdateStatusDialog(Context context, Order order) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_update_order_status, null);
        dialog.setContentView(view);
        dialog.show();

        TextView tvCustomer = view.findViewById(R.id.tvOrderCustomer);
        TextView tvSummary = view.findViewById(R.id.tvOrderSummary);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupStatus);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveStatus);

        tvCustomer.setText(order.getCustomerName());
        tvSummary.setText(order.getOrderDetails());

        if ("In Progress".equalsIgnoreCase(order.getStatus())) {
            chipGroup.check(R.id.chipInProgress);
        } else if ("Completed".equalsIgnoreCase(order.getStatus())) {
            chipGroup.check(R.id.chipCompleted);
        } else {
            chipGroup.check(R.id.chipNew);
        }

        btnSave.setOnClickListener(v -> {
            String selectedStatus = "New";
            int checkedId = chipGroup.getCheckedChipId();
            if (checkedId == R.id.chipInProgress) {
                selectedStatus = "In Progress";
            } else if (checkedId == R.id.chipCompleted) {
                selectedStatus = "Completed";
            }

            DatabaseHelper db = DatabaseHelper.getInstance(context);
            boolean updated = db.updateOrderStatus(order.getId(), selectedStatus);

            if (updated) {
                Toast.makeText(context, "Order status updated to: " + selectedStatus, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (listener != null) {
                    listener.onOrderStatusUpdated();
                }
            } else {
                Toast.makeText(context, "Error updating status.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails, tvTime, tvStatus;
        ImageView ivImage;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvOrderTitle);
            tvDetails = itemView.findViewById(R.id.tvOrderDetails);
            tvTime = itemView.findViewById(R.id.tvOrderTime);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
            ivImage = itemView.findViewById(R.id.ivOrderImage);
        }

        public void bind(Order order) {
            tvTitle.setText(order.getCustomerName());
            tvDetails.setText(order.getOrderDetails());
            tvTime.setText(order.getTimeAgo());

            if (tvStatus != null) {
                String status = order.getStatus() != null ? order.getStatus() : "New";
                tvStatus.setText(status);

                if ("Completed".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(Color.parseColor("#2E7D32"));
                    tvStatus.setBackgroundResource(R.drawable.bg_tag_green);
                } else if ("In Progress".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(Color.parseColor("#1565C0"));
                    tvStatus.setBackgroundResource(R.drawable.bg_search_bar);
                } else {
                    tvStatus.setTextColor(Color.parseColor("#E65100"));
                    tvStatus.setBackgroundResource(R.drawable.bg_tag_orange);
                }
            }

            ivImage.setImageResource(R.drawable.ic_baking);
        }
    }
}
