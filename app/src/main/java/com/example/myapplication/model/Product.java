package com.example.myapplication.model;

public class Product {
    private String name;
    private String artisanName;
    private String rating;
    private String price;
    private int imageResId;

    public Product(String name, String artisanName, String rating, String price, int imageResId) {
        this.name = name;
        this.artisanName = artisanName;
        this.rating = rating;
        this.price = price;
        this.imageResId = imageResId;
    }

    public String getName() { return name; }
    public String getArtisanName() { return artisanName; }
    public String getRating() { return rating; }
    public String getPrice() { return price; }
    public int getImageResId() { return imageResId; }
}