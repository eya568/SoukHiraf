package com.example.myapplication.model;

public class Order {
    private String customerName;
    private String orderDetails;
    private String timeAgo;
    private int imageResId;

    public Order(String customerName, String orderDetails, String timeAgo, int imageResId) {
        this.customerName = customerName;
        this.orderDetails = orderDetails;
        this.timeAgo = timeAgo;
        this.imageResId = imageResId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getOrderDetails() {
        return orderDetails;
    }

    public String getTimeAgo() {
        return timeAgo;
    }

    public int getImageResId() {
        return imageResId;
    }
}
