package com.example.myapplication.model;

import java.io.Serializable;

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

    public Product(int id, int artisanId, String name, String description, String category, String price, String rating, String imageUri, String artisanName, boolean isDeleted) {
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
    }

    public Product(int id, int artisanId, String name, String description, String category, String price, String rating, String imageUri, String artisanName) {
        this(id, artisanId, name, description, category, price, rating, imageUri, artisanName, false);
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
}
