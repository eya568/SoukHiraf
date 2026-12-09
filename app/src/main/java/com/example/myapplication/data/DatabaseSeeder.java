package com.example.myapplication.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.mindrot.jbcrypt.BCrypt;

public class DatabaseSeeder {

    public static void seedDatabase(SQLiteDatabase db) {
        // Run updates for existing databases to ensure clean drawable names are set
        try {
            db.execSQL("UPDATE products SET image_uri = 'ic_cookie' WHERE name LIKE '%Chocolate Chip Cookie%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_cupcake_box' WHERE name LIKE '%Cupcake Box%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_jam_cookies' WHERE name LIKE '%Jam Sandwich%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_apple_bag' WHERE name LIKE '%Apple Pouch%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_polka_bag' WHERE name LIKE '%Polka Dot%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_gingham_bag' WHERE name LIKE '%Gingham Bag%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_wooden_tray' WHERE name LIKE '%Acacia Serving Tray%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_egg_holder' WHERE name LIKE '%Wooden Egg Holder%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_footstool' WHERE name LIKE '%Heart Footstool%'");
            db.execSQL("UPDATE products SET image_uri = 'ic_wooden_duck' WHERE name LIKE '%Duck Figurine%'");

            db.execSQL("UPDATE users SET profile_image = 'cooking_artisan' WHERE shop_name = 'Amira''s Kitchen'");
            db.execSQL("UPDATE users SET profile_image = 'knitting_artisan' WHERE shop_name = 'Knots & Stitches'");
            db.execSQL("UPDATE users SET profile_image = 'woodwork_artisan' WHERE shop_name = 'Wooden Craft Studio'");
            db.execSQL("UPDATE users SET profile_image = 'shop_owner_bakeries' WHERE shop_name = 'Butter Bell'");
            db.execSQL("UPDATE users SET profile_image = 'shop_owner_woodwork' WHERE shop_name = 'Craft & Oak'");
            db.execSQL("UPDATE users SET profile_image = 'shop_owner_knitting' WHERE shop_name = 'Cozy Yarn Boutique'");
        } catch (Exception ignored) {}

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

        // ==================== ARTISANS ====================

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
        artisan1.put("profile_image", "cooking_artisan");
        long artisan1Id = db.insert("users", null, artisan1);

        // 2. Artisan 2: Crochet & Textiles (Knots & Stitches)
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
        artisan2.put("profile_image", "knitting_artisan");
        long artisan2Id = db.insert("users", null, artisan2);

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
        artisan3.put("profile_image", "woodwork_artisan");
        long artisan3Id = db.insert("users", null, artisan3);


        // ==================== SHOP OWNERS ====================

        // 4. Shop Owner 1: Butter Bell (Bakeries)
        ContentValues shopOwner1 = new ContentValues();
        shopOwner1.put("email", "butterbell@soukhirfa.com");
        shopOwner1.put("password", hashedPwd);
        shopOwner1.put("role", "SHOP_OWNER");
        shopOwner1.put("first_name", "Sarra");
        shopOwner1.put("last_name", "Gharbi");
        shopOwner1.put("phone", "71123456");
        shopOwner1.put("location", "Tunis");
        shopOwner1.put("shop_name", "Butter Bell");
        shopOwner1.put("business_type", "Artisanal Bakery & Cafe");
        shopOwner1.put("sourcing", "Baking Goods");
        shopOwner1.put("bio", "Boutique gourmet bakery sourcing freshly baked artisan cookies, cupcakes, and sweets.");
        shopOwner1.put("profile_image", "shop_owner_bakeries");
        long shopOwner1Id = db.insert("users", null, shopOwner1);

        // 5. Shop Owner 2: Craft & Oak (Woodwork)
        ContentValues shopOwner2 = new ContentValues();
        shopOwner2.put("email", "craftandoak@soukhirfa.com");
        shopOwner2.put("password", hashedPwd);
        shopOwner2.put("role", "SHOP_OWNER");
        shopOwner2.put("first_name", "Youssef");
        shopOwner2.put("last_name", "Khelil");
        shopOwner2.put("phone", "74123456");
        shopOwner2.put("location", "Sfax");
        shopOwner2.put("shop_name", "Craft & Oak");
        shopOwner2.put("business_type", "Home & Living Concept Store");
        shopOwner2.put("sourcing", "Woodwork");
        shopOwner2.put("bio", "Curated home decor store showcasing hand-carved wooden trays, furniture, and artisan crafts.");
        shopOwner2.put("profile_image", "shop_owner_woodwork");
        long shopOwner2Id = db.insert("users", null, shopOwner2);

        // 6. Shop Owner 3: Cozy Yarn Boutique (Knitting / Textiles)
        ContentValues shopOwner3 = new ContentValues();
        shopOwner3.put("email", "cozyyarn@soukhirfa.com");
        shopOwner3.put("password", hashedPwd);
        shopOwner3.put("role", "SHOP_OWNER");
        shopOwner3.put("first_name", "Meriem");
        shopOwner3.put("last_name", "Ayari");
        shopOwner3.put("phone", "73987654");
        shopOwner3.put("location", "Sousse");
        shopOwner3.put("shop_name", "Cozy Yarn Boutique");
        shopOwner3.put("business_type", "Fashion & Accessories Boutique");
        shopOwner3.put("sourcing", "Textiles");
        shopOwner3.put("bio", "Chic seaside boutique sourcing hand-crocheted bags, yarn accessories, and handmade pouches.");
        shopOwner3.put("profile_image", "shop_owner_knitting");
        long shopOwner3Id = db.insert("users", null, shopOwner3);


        // ==================== PRODUCTS ====================

        // Products for Baking (Amira's Kitchen)
        long p1 = insertProduct(db, (int) artisan1Id, "Chocolate Chip Cookie", "Freshly baked artisan chocolate chip cookie with a gooey center.", "Baking", "12 DT", "New", "ic_cookie", "Amira's Kitchen");
        long p2 = insertProduct(db, (int) artisan1Id, "Assorted Cupcake Box", "Box of 9 delicious decorated cupcakes with buttercream frosting.", "Baking", "35 DT", "4.9", "ic_cupcake_box", "Amira's Kitchen");
        insertProduct(db, (int) artisan1Id, "Jam Sandwich Cookies", "Traditional buttery star and heart cookies filled with raspberry and apricot jam.", "Baking", "18 DT", "4.8", "ic_jam_cookies", "Amira's Kitchen");

        // Products for Textiles (Knots & Stitches)
        long p4 = insertProduct(db, (int) artisan2Id, "Apple Pouch Bag", "Hand-crocheted drawstring pouch bag featuring a cute apple appliqué.", "Textiles", "45 DT", "New", "ic_apple_bag", "Knots & Stitches");
        long p5 = insertProduct(db, (int) artisan2Id, "Polka Dot Shoulder Bag", "Cream and brown polka dot aesthetic crochet shoulder bag with a large button.", "Textiles", "65 DT", "5.0", "ic_polka_bag", "Knots & Stitches");
        insertProduct(db, (int) artisan2Id, "Green Gingham Bag", "Chic green and white checkered gingham crochet crossbody bag.", "Textiles", "60 DT", "4.7", "ic_gingham_bag", "Knots & Stitches");

        // Products for Woodwork (Wooden Craft Studio)
        long p7 = insertProduct(db, (int) artisan3Id, "Acacia Serving Tray", "Hand-crafted solid acacia wood serving tray with sleek handles.", "Woodwork", "75 DT", "4.9", "ic_wooden_tray", "Wooden Craft Studio");
        insertProduct(db, (int) artisan3Id, "Wooden Egg Holder", "Rustic carved oak wood egg tray holding up to 8 eggs.", "Woodwork", "40 DT", "New", "ic_egg_holder", "Wooden Craft Studio");
        insertProduct(db, (int) artisan3Id, "Heart Footstool", "Handcrafted solid wood small footstool with a heart cutout design.", "Woodwork", "95 DT", "4.8", "ic_footstool", "Wooden Craft Studio");
        long p10 = insertProduct(db, (int) artisan3Id, "Hand-Carved Duck Figurine", "Whittled and hand-painted wooden mallard duck figurine.", "Woodwork", "30 DT", "5.0", "ic_wooden_duck", "Wooden Craft Studio");


        // ==================== ORDERS & REVIEWS ====================

        // Baking Orders & Reviews
        insertOrder(db, (int) p1, (int) artisan1Id, (int) shopOwner1Id, "Butter Bell · Tunis", "2× Chocolate Chip Cookie — One-time", "28 Apr 2024", "NEW");
        long orderAmira = insertOrder(db, (int) p2, (int) artisan1Id, (int) shopOwner1Id, "Butter Bell · Tunis", "1× Assorted Cupcake Box — One-time", "25 Apr 2024", "COMPLETED");
        insertReview(db, orderAmira, (int) artisan1Id, "Butter Bell", 5.0f, "Absolute perfection! The cupcakes were fresh and delicious.", "26 Apr 2024");

        // Textiles Orders & Reviews
        insertOrder(db, (int) p4, (int) artisan2Id, (int) shopOwner3Id, "Cozy Yarn Boutique · Sousse", "1× Apple Pouch Bag — One-time", "27 Apr 2024", "IN_PROGRESS");
        long orderLeila = insertOrder(db, (int) p5, (int) artisan2Id, (int) shopOwner3Id, "Cozy Yarn Boutique · Sousse", "1× Polka Dot Shoulder Bag — One-time", "22 Apr 2024", "COMPLETED");
        insertReview(db, orderLeila, (int) artisan2Id, "Cozy Yarn Boutique", 5.0f, "Such a gorgeous handmade bag! Highly recommended.", "23 Apr 2024");

        // Woodwork Orders & Reviews
        long orderKarim = insertOrder(db, (int) p7, (int) artisan3Id, (int) shopOwner2Id, "Craft & Oak · Sfax", "1× Acacia Serving Tray — One-time", "20 Apr 2024", "COMPLETED");
        insertReview(db, orderKarim, (int) artisan3Id, "Craft & Oak", 5.0f, "Exceptional craftsmanship. The wood grain is stunning.", "21 Apr 2024");
        insertOrder(db, (int) p10, (int) artisan3Id, (int) shopOwner2Id, "Craft & Oak · Sfax", "2× Hand-Carved Duck Figurine — One-time", "28 Apr 2024", "NEW");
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

    private static long insertOrder(SQLiteDatabase db, int productId, int artisanId, int customerId, String customerName, String details, String timeAgo, String status) {
        ContentValues values = new ContentValues();
        values.put("product_id", productId);
        values.put("artisan_id", artisanId);
        values.put("customer_id", customerId);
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
