package com.example.myapplication.model;

public class Product {
    private String name;
    private int artisanId;
    private String artisanName;
    private String rating;
    private String price;
    private int imageResId;

    public Product(String name, int artisanId, String artisanName, String rating, String price, int imageResId) {
        this.name = name;
        this.artisanId = artisanId;
        this.artisanName = artisanName;
        this.rating = rating;
        this.price = price;
        this.imageResId = imageResId;
    }

    public String getName() { return name; }
    public int getArtisanId() { return artisanId; }
    public String getArtisanName() { return artisanName; }
    public String getRating() { return rating; }
    public String getPrice() { return price; }
    public int getImageResId() { return imageResId; }
}