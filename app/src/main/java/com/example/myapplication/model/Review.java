package com.example.myapplication.model;

public class Review {
    private String userName;
    private String date;
    private String comment;
    private int userImageResId;
    private float rating;

    public Review(String userName, String date, String comment, int userImageResId, float rating) {
        this.userName = userName;
        this.date = date;
        this.comment = comment;
        this.userImageResId = userImageResId;
        this.rating = rating;
    }

    public String getUserName() { return userName; }
    public String getDate() { return date; }
    public String getComment() { return comment; }
    public int getUserImageResId() { return userImageResId; }
    public float getRating() { return rating; }
}