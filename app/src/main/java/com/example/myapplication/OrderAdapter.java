package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
//REcycleView.Adapter
//a class that lets us display a list of items
//OrderVIewHolder
//class qui contint les red aux comp graphique d'une carte
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private List<Order> orderList;
    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }
//Create a cart
    //false -> don't attach to root (parent)
    //Because recycler view will do that for us
    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_card, parent, false);
        return new OrderViewHolder(view);
    }
//Bind the data to the cart
    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }
    //recuperation des composants definis dans le layout
    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails, tvTime;
        ImageView ivImage;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvOrderTitle);
            tvDetails = itemView.findViewById(R.id.tvOrderDetails);
            tvTime = itemView.findViewById(R.id.tvOrderTime);
            ivImage = itemView.findViewById(R.id.ivOrderImage);
        }
        public void bind(Order order) {
            tvTitle.setText(order.getCustomerName());
            tvDetails.setText(order.getOrderDetails());
            tvTime.setText(order.getTimeAgo());
            ivImage.setImageResource(order.getImageResId());
        }
    }

}
