package com.example.myapplication.model;

import java.io.Serializable;
import java.util.Locale;

public class Product implements Serializable {
    private int id;
    private int artisanId;
    private String name;
    private String description;
    private String category;
    private String price;
    private String rating;
    private String imageUri;
    private String artisanName;
    private boolean isDeleted;

    // Wholesale & Specification Fields
    private double minOrderQuantity;
    private String unit;
    private int leadTimeDays;
    private String availability;
    private int weeklyCapacity;
    private String deliveryOptions;
    private String deliveryZones;
    private double deliveryFee;
    private String materialsOrIngredients;

    public Product(int id, int artisanId, String name, String description, String category, String price,
                   String rating, String imageUri, String artisanName, boolean isDeleted,
                   double minOrderQuantity, String unit, int leadTimeDays, String availability,
                   int weeklyCapacity, String deliveryOptions, String deliveryZones, double deliveryFee,
                   String materialsOrIngredients) {
        this.id = id;
        this.artisanId = artisanId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.rating = rating;
        this.imageUri = imageUri;
        this.artisanName = artisanName;
        this.isDeleted = isDeleted;
        this.minOrderQuantity = minOrderQuantity > 0.0 ? minOrderQuantity : 1.0;
        this.unit = unit != null && !unit.trim().isEmpty() ? unit : "piece";
        this.leadTimeDays = Math.max(leadTimeDays, 0);
        this.availability = availability != null && !availability.trim().isEmpty() ? availability : "IN_STOCK";
        this.weeklyCapacity = Math.max(weeklyCapacity, 0);
        this.deliveryOptions = deliveryOptions != null && !deliveryOptions.trim().isEmpty() ? deliveryOptions : "BOTH";
        this.deliveryZones = deliveryZones != null ? deliveryZones : "";
        this.deliveryFee = Math.max(deliveryFee, 0.0);
        this.materialsOrIngredients = materialsOrIngredients != null ? materialsOrIngredients : "";
    }

    public Product(int id, int artisanId, String name, String description, String category, String price,
                   String rating, String imageUri, String artisanName, boolean isDeleted) {
        this(id, artisanId, name, description, category, price, rating, imageUri, artisanName, isDeleted,
                1.0, "piece", 0, "IN_STOCK", 0, "BOTH", "", 0.0, "");
    }

    public Product(int id, int artisanId, String name, String description, String category, String price,
                   String rating, String imageUri, String artisanName) {
        this(id, artisanId, name, description, category, price, rating, imageUri, artisanName, false,
                1.0, "piece", 0, "IN_STOCK", 0, "BOTH", "", 0.0, "");
    }

    public int getId() { return id; }
    public int getArtisanId() { return artisanId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getPrice() { return price; }
    public String getRating() { return rating; }
    public String getImageUri() { return imageUri; }
    public String getArtisanName() { return artisanName; }
    public boolean isDeleted() { return isDeleted; }

    public double getMinOrderQuantity() { return minOrderQuantity; }
    public String getFormattedMinOrderQuantity() {
        if (minOrderQuantity == (long) minOrderQuantity) {
            return String.format(Locale.getDefault(), "%d", (long) minOrderQuantity);
        } else {
            return String.format(Locale.getDefault(), "%.2f", minOrderQuantity).replaceAll("0+$", "").replaceAll("\\.$", "");
        }
    }
    public String getUnit() { return unit; }
    public int getLeadTimeDays() { return leadTimeDays; }
    public String getAvailability() { return availability; }
    public int getWeeklyCapacity() { return weeklyCapacity; }
    public String getDeliveryOptions() { return deliveryOptions; }
    public String getDeliveryZones() { return deliveryZones; }
    public double getDeliveryFee() { return deliveryFee; }
    public String getMaterialsOrIngredients() { return materialsOrIngredients; }
}
