package com.example.myapplication.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.mindrot.jbcrypt.BCrypt;

public class DatabaseSeeder {

    public static void seedDatabase(SQLiteDatabase db) {
        // Check if users already seeded
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users", null);
        if (cursor != null) {
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();
            if (count > 0) {
                return; // Already seeded
            }
        }

        String hashedPwd = BCrypt.hashpw("password123", BCrypt.gensalt(12));

        // 1. Artisan 1: Baking (Amira's Kitchen)
        ContentValues artisan1 = new ContentValues();
        artisan1.put("email", "baking@soukhirfa.com");
        artisan1.put("password", hashedPwd);
        artisan1.put("role", "ARTISAN");
        artisan1.put("first_name", "Amira");
        artisan1.put("last_name", "Ben Ali");
        artisan1.put("phone", "98123456");
        artisan1.put("location", "Tunis");
        artisan1.put("shop_name", "Amira's Kitchen");
        artisan1.put("business_type", "Home Baker");
        artisan1.put("sourcing", "Baking Goods");
        artisan1.put("bio", "Handmade cookies, artisan cupcakes, and traditional sweets crafted with love.");
        long artisan1Id = db.insert("users", null, artisan1);

        // Products for Baking (referencing user's PNG images in drawable)
        long p1 = insertProduct(db, (int) artisan1Id, "Chocolate Chip Cookie", "Freshly baked artisan chocolate chip cookie with a gooey center.", "Baking", "12 DT", "New", "android.resource://com.example.myapplication/drawable/ic_cookie", "Amira's Kitchen");
        long p2 = insertProduct(db, (int) artisan1Id, "Assorted Cupcake Box", "Box of 9 delicious decorated cupcakes with buttercream frosting.", "Baking", "35 DT", "4.9", "android.resource://com.example.myapplication/drawable/ic_cupcake_box", "Amira's Kitchen");
        insertProduct(db, (int) artisan1Id, "Jam Sandwich Cookies", "Traditional buttery star and heart cookies filled with raspberry and apricot jam.", "Baking", "18 DT", "4.8", "android.resource://com.example.myapplication/drawable/ic_jam_cookies", "Amira's Kitchen");

        // Orders & Reviews for Baking
        insertOrder(db, (int) p1, (int) artisan1Id, "Boutique Tunis · Tunis", "2× Chocolate Chip Cookie — One-time", "28 Apr 2024", "NEW");
        long orderAmira = insertOrder(db, (int) p2, (int) artisan1Id, "Café Carthage · Carthage", "1× Assorted Cupcake Box — One-time", "25 Apr 2024", "COMPLETED");
        insertReview(db, orderAmira, (int) artisan1Id, "Café Carthage", 5.0f, "Absolute perfection! The cupcakes were fresh and delicious.", "26 Apr 2024");


        // 2. Artisan 2: Crochet (Knots & Stitches)
        ContentValues artisan2 = new ContentValues();
        artisan2.put("email", "crochet@soukhirfa.com");
        artisan2.put("password", hashedPwd);
        artisan2.put("role", "ARTISAN");
        artisan2.put("first_name", "Leila");
        artisan2.put("last_name", "Trabelsi");
        artisan2.put("phone", "98765432");
        artisan2.put("location", "Sousse");
        artisan2.put("shop_name", "Knots & Stitches");
        artisan2.put("business_type", "Crochet & Textiles");
        artisan2.put("sourcing", "Textiles");
        artisan2.put("bio", "Hand-crocheted bags, aesthetic pouches, and cozy yarn creations.");
        long artisan2Id = db.insert("users", null, artisan2);

        // Products for Crochet (referencing user's PNG images in drawable)
        long p4 = insertProduct(db, (int) artisan2Id, "Apple Pouch Bag", "Hand-crocheted drawstring pouch bag featuring a cute apple appliqué.", "Textiles", "45 DT", "New", "android.resource://com.example.myapplication/drawable/ic_apple_bag", "Knots & Stitches");
        long p5 = insertProduct(db, (int) artisan2Id, "Polka Dot Shoulder Bag", "Cream and brown polka dot aesthetic crochet shoulder bag with a large button.", "Textiles", "65 DT", "5.0", "android.resource://com.example.myapplication/drawable/ic_polka_bag", "Knots & Stitches");
        insertProduct(db, (int) artisan2Id, "Green Gingham Bag", "Chic green and white checkered gingham crochet crossbody bag.", "Textiles", "60 DT", "4.7", "android.resource://com.example.myapplication/drawable/ic_gingham_bag", "Knots & Stitches");

        // Orders & Reviews for Crochet
        insertOrder(db, (int) p4, (int) artisan2Id, "Sousse Boutique · Sousse", "1× Apple Pouch Bag — One-time", "27 Apr 2024", "IN_PROGRESS");
        long orderLeila = insertOrder(db, (int) p5, (int) artisan2Id, "Marina Gift Shop · Port El Kantaoui", "1× Polka Dot Shoulder Bag — One-time", "22 Apr 2024", "COMPLETED");
        insertReview(db, orderLeila, (int) artisan2Id, "Marina Gift Shop", 5.0f, "Such a gorgeous handmade bag! Highly recommended.", "23 Apr 2024");


        // 3. Artisan 3: Woodwork (Wooden Craft Studio)
        ContentValues artisan3 = new ContentValues();
        artisan3.put("email", "woodwork@soukhirfa.com");
        artisan3.put("password", hashedPwd);
        artisan3.put("role", "ARTISAN");
        artisan3.put("first_name", "Karim");
        artisan3.put("last_name", "Mejri");
        artisan3.put("phone", "22334455");
        artisan3.put("location", "Sfax");
        artisan3.put("shop_name", "Wooden Craft Studio");
        artisan3.put("business_type", "Woodwork & Carving");
        artisan3.put("sourcing", "Woodwork");
        artisan3.put("bio", "Hand-carved wooden trays, egg holders, stools, and sculptural animal carvings.");
        long artisan3Id = db.insert("users", null, artisan3);

        // Products for Woodwork (referencing user's PNG images in drawable)
        long p7 = insertProduct(db, (int) artisan3Id, "Acacia Serving Tray", "Hand-crafted solid acacia wood serving tray with sleek handles.", "Woodwork", "75 DT", "4.9", "android.resource://com.example.myapplication/drawable/ic_wooden_tray", "Wooden Craft Studio");
        insertProduct(db, (int) artisan3Id, "Wooden Egg Holder", "Rustic carved oak wood egg tray holding up to 8 eggs.", "Woodwork", "40 DT", "New", "android.resource://com.example.myapplication/drawable/ic_egg_holder", "Wooden Craft Studio");
        insertProduct(db, (int) artisan3Id, "Heart Footstool", "Handcrafted solid wood small footstool with a heart cutout design.", "Woodwork", "95 DT", "4.8", "android.resource://com.example.myapplication/drawable/ic_footstool", "Wooden Craft Studio");
        long p10 = insertProduct(db, (int) artisan3Id, "Hand-Carved Duck Figurine", "Whittled and hand-painted wooden mallard duck figurine.", "Woodwork", "30 DT", "5.0", "android.resource://com.example.myapplication/drawable/ic_wooden_duck", "Wooden Craft Studio");

        // Orders & Reviews for Woodwork
        long orderKarim = insertOrder(db, (int) p7, (int) artisan3Id, "Carthage Decor · Tunis", "1× Acacia Serving Tray — One-time", "20 Apr 2024", "COMPLETED");
        insertReview(db, orderKarim, (int) artisan3Id, "Carthage Decor", 5.0f, "Exceptional craftsmanship. The wood grain is stunning.", "21 Apr 2024");
        insertOrder(db, (int) p10, (int) artisan3Id, "Artisan Souk · Sfax", "2× Hand-Carved Duck Figurine — One-time", "28 Apr 2024", "NEW");
    }

    private static long insertProduct(SQLiteDatabase db, int artisanId, String name, String description,
                                      String category, String price, String rating, String imageUri, String artisanName) {
        ContentValues values = new ContentValues();
        values.put("artisan_id", artisanId);
        values.put("name", name);
        values.put("description", description);
        values.put("category", category);
        values.put("price", price);
        values.put("rating", rating);
        values.put("image_uri", imageUri);
        values.put("is_deleted", 0);
        return db.insert("products", null, values);
    }

    private static long insertOrder(SQLiteDatabase db, int productId, int artisanId, String customerName, String details, String timeAgo, String status) {
        ContentValues values = new ContentValues();
        values.put("product_id", productId);
        values.put("artisan_id", artisanId);
        values.put("customer_name", customerName);
        values.put("order_details", details);
        values.put("time_ago", timeAgo);
        values.put("status", status);
        return db.insert("orders", null, values);
    }

    private static void insertReview(SQLiteDatabase db, long orderId, int artisanId, String userName, float rating, String comment, String date) {
        ContentValues values = new ContentValues();
        values.put("order_id", orderId);
        values.put("artisan_id", artisanId);
        values.put("user_name", userName);
        values.put("rating", String.valueOf(rating));
        values.put("comment", comment);
        values.put("date", date);
        db.insert("reviews", null, values);
    }
}
