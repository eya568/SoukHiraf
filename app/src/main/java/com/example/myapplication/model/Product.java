package com.example.myapplication.model;

public class Product {
    private int id;
    private int artisanId;
    private String name;
    private String price;
    private String rating;
    private String imageUri;
    private String artisanName;

    public Product(int id, int artisanId, String name, String price, String rating, String imageUri, String artisanName) {
        this.id = id;
        this.artisanId = artisanId;
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.imageUri = imageUri;
        this.artisanName = artisanName;
    }

    public int getId() { return id; }
    public int getArtisanId() { return artisanId; }
    public String getName() { return name; }
    public String getPrice() { return price; }
    public String getRating() { return rating; }
    public String getImageUri() { return imageUri; }
    public String getArtisanName() { return artisanName; }
}