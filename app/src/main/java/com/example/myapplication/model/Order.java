package com.example.myapplication.model;

public class Order {
    private int id;
    private int artisanId;
    private int customerId;
    private String customerName;
    private String orderDetails;
    private String timeAgo;
    private String status;

    public Order(int id, int artisanId, int customerId, String customerName, String orderDetails, String timeAgo, String status) {
        this.id = id;
        this.artisanId = artisanId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.orderDetails = orderDetails;
        this.timeAgo = timeAgo;
        this.status = status;
    }

    public Order(int id, int artisanId, String customerName, String orderDetails, String timeAgo, String status) {
        this(id, artisanId, 0, customerName, orderDetails, timeAgo, status);
    }

    public int getId() { return id; }
    public int getArtisanId() { return artisanId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getOrderDetails() { return orderDetails; }
    public String getTimeAgo() { return timeAgo; }
    public String getStatus() { return status; }
}
