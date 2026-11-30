package com.example.myapplication.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.mindrot.jbcrypt.BCrypt;

public class DatabaseHelper {

    private static final String DATABASE_NAME = "mydatabase.db";
    private static final String TABLE_USERS = "users";
    private static final String TABLE_PRODUCTS = "products";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_REVIEWS = "reviews";

    // --- PRODUCTS COLUMNS ---
    private static final String COL_PRODUCT_ID = "id";
    private static final String COL_PRODUCT_ARTISAN_ID = "artisan_id";
    private static final String COL_PRODUCT_NAME = "name";
    private static final String COL_PRODUCT_PRICE = "price";
    private static final String COL_PRODUCT_RATING = "rating";
    private static final String COL_PRODUCT_IMAGE_URI = "image_uri";

    // --- ORDERS COLUMNS ---
    private static final String COL_ORDER_ID = "id";
    private static final String COL_ORDER_ARTISAN_ID = "artisan_id";
    private static final String COL_ORDER_CUSTOMER_NAME = "customer_name";
    private static final String COL_ORDER_DETAILS = "order_details";
    private static final String COL_ORDER_TIME_AGO = "time_ago";
    private static final String COL_ORDER_STATUS = "status";

    // --- REVIEWS COLUMNS ---
    private static final String COL_REVIEW_ID = "id";
    private static final String COL_REVIEW_ARTISAN_ID = "artisan_id";
    private static final String COL_REVIEW_USER_NAME = "user_name";
    private static final String COL_REVIEW_RATING = "rating";
    private static final String COL_REVIEW_COMMENT = "comment";
    private static final String COL_REVIEW_DATE = "date";
    // Column Names
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_ROLE = "role";
    private static final String COLUMN_FIRST_NAME = "first_name";
    private static final String COLUMN_LAST_NAME = "last_name";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_SHOP_NAME = "shop_name";
    private static final String COLUMN_BUSINESS_TYPE = "business_type";
    private static final String COLUMN_SOURCING = "sourcing";
    private static final String COLUMN_BIO = "bio";

    private SQLiteDatabase database;
    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        database = context.openOrCreateDatabase(DATABASE_NAME, Context.MODE_PRIVATE, null);

        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EMAIL + " TEXT UNIQUE, " +
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_ROLE + " TEXT, " +
                COLUMN_FIRST_NAME + " TEXT, " +
                COLUMN_LAST_NAME + " TEXT, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_SHOP_NAME + " TEXT, " +
                COLUMN_BUSINESS_TYPE + " TEXT, " +
                COLUMN_SOURCING + " TEXT, " +
                COLUMN_BIO + " TEXT);");
        //product
        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCTS + " (" +
                COL_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PRODUCT_ARTISAN_ID + " INTEGER, " + // Foreign Key to Users
                COL_PRODUCT_NAME + " TEXT, " +
                COL_PRODUCT_PRICE + " TEXT, " +
                COL_PRODUCT_RATING + " TEXT, " +
                COL_PRODUCT_IMAGE_URI + " TEXT);");
//order
        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ORDERS + " (" +
                COL_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ORDER_ARTISAN_ID + " INTEGER, " + // Foreign Key to Users
                COL_ORDER_CUSTOMER_NAME + " TEXT, " +
                COL_ORDER_DETAILS + " TEXT, " +
                COL_ORDER_TIME_AGO + " TEXT, " +
                COL_ORDER_STATUS + " TEXT);");
        //review
        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_REVIEWS + " (" +
                COL_REVIEW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_REVIEW_ARTISAN_ID + " INTEGER, " + // Foreign Key to Users
                COL_REVIEW_USER_NAME + " TEXT, " +
                COL_REVIEW_RATING + " TEXT, " +
                COL_REVIEW_COMMENT + " TEXT, " +
                COL_REVIEW_DATE + " TEXT);");
    }

    public boolean isEmailExists(String email) {
        Cursor cursor = database.rawQuery(
                "SELECT 1 FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{email}
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public boolean insertUser(String email, String password, String role, String firstName,
                              String lastName, String phone, String shopName,
                              String businessType, String sourcing, String bio) {

        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);

        values.put(COLUMN_PASSWORD, BCrypt.hashpw(password, BCrypt.gensalt(12)));
        values.put(COLUMN_ROLE, role);
        values.put(COLUMN_FIRST_NAME, firstName);
        values.put(COLUMN_LAST_NAME, lastName);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_SHOP_NAME, shopName);
        values.put(COLUMN_BUSINESS_TYPE, businessType);
        values.put(COLUMN_SOURCING, sourcing);
        values.put(COLUMN_BIO, bio);

        long result = database.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public String getUserRole(String email) {
        Cursor cursor = database.rawQuery(
                "SELECT " + COLUMN_ROLE + " FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{email}
        );
        try {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
            return null;
        } finally {
            cursor.close();
        }
    }
    public int getUserId(String email) {
        Cursor cursor = database.rawQuery(
                "SELECT " + COLUMN_ID + " FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{email}
        );
        int id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    public boolean checkUser(String email, String password) {
        Cursor cursor = database.rawQuery(
                "SELECT " + COLUMN_PASSWORD +
                        " FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{email}
        );

        try {
            if (cursor.moveToFirst()) {
                String storedHash = cursor.getString(0);
                return BCrypt.checkpw(password, storedHash);
            }
            return false;
        } finally {
            cursor.close();
        }
    }
    public boolean insertProduct(int artisanId, String name, String price, String rating, String imageUri) {
        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_ARTISAN_ID, artisanId);
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_PRODUCT_PRICE, price);
        values.put(COL_PRODUCT_RATING, rating);
        values.put(COL_PRODUCT_IMAGE_URI, imageUri);

        long result = database.insert(TABLE_PRODUCTS, null, values);
        return result != -1;
    }
    public java.util.List<com.example.myapplication.model.Product> getAllProducts() {
        java.util.List<com.example.myapplication.model.Product> productList = new java.util.ArrayList<>();

        String query = "SELECT p.*, u." + COLUMN_SHOP_NAME +
                " FROM " + TABLE_PRODUCTS + " p" +
                " INNER JOIN " + TABLE_USERS + " u ON p." + COL_PRODUCT_ARTISAN_ID + " = u." + COLUMN_ID;

        Cursor cursor = database.rawQuery(query, null);

        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID));
                    int artisanId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ARTISAN_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME));
                    String price = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_PRICE));
                    String rating = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_RATING));
                    String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_IMAGE_URI));
                    String artisanName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SHOP_NAME));

                    com.example.myapplication.model.Product product = new com.example.myapplication.model.Product(
                            id, artisanId, name, price, rating, imageUri, artisanName
                    );
                    productList.add(product);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return productList;
    }

    public java.util.List<com.example.myapplication.model.Product> getProductsByArtisanId(int artisanId) {
        java.util.List<com.example.myapplication.model.Product> productList = new java.util.ArrayList<>();

        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PRODUCT_ARTISAN_ID + " = ?",
                new String[]{String.valueOf(artisanId)}
        );

        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID));
                    int artId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ARTISAN_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME));
                    String price = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_PRICE));
                    String rating = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_RATING));
                    String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_IMAGE_URI));

                    com.example.myapplication.model.Product product = new com.example.myapplication.model.Product(
                            id, artId, name, price, rating, imageUri, null
                    );
                    productList.add(product);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return productList;
    }

    public static class ArtisanProfileData {
        public String shopName, businessType, bio, firstName, lastName, phone;

        public ArtisanProfileData(String shopName, String businessType, String bio,
                                  String firstName, String lastName, String phone) {
            this.shopName = shopName;
            this.businessType = businessType;
            this.bio = bio;
            this.firstName = firstName;
            this.lastName = lastName;
            this.phone = phone;
        }
    }

    public ArtisanProfileData getArtisanById(int artisanId) {
        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_ID + " = ?",
                new String[]{String.valueOf(artisanId)}
        );

        try {
            if (cursor.moveToFirst()) {
                return new ArtisanProfileData(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SHOP_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUSINESS_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BIO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
                );
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public java.util.List<com.example.myapplication.model.Order> getOrdersByArtisanId(int artisanId) {
        java.util.List<com.example.myapplication.model.Order> orderList = new java.util.ArrayList<>();

        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + TABLE_ORDERS + " WHERE " + COL_ORDER_ARTISAN_ID + " = ?",
                new String[]{String.valueOf(artisanId)}
        );

        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORDER_ID));
                    int artId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORDER_ARTISAN_ID));
                    String customerName = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_CUSTOMER_NAME));
                    String details = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_DETAILS));
                    String timeAgo = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_TIME_AGO));
                    String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_STATUS));

                    com.example.myapplication.model.Order order = new com.example.myapplication.model.Order(
                            id, artId, customerName, details, timeAgo, status
                    );
                    orderList.add(order);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return orderList;
    }
}
