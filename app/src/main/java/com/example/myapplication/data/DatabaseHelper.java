
package com.example.myapplication.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplication.R;
import com.example.myapplication.model.Order;
import com.example.myapplication.model.Product;
import com.example.myapplication.model.Review;

import org.mindrot.jbcrypt.BCrypt;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mydatabase.db";
    private static final int DATABASE_VERSION = 9;

    private static final String TABLE_USERS = "users";
    private static final String TABLE_PRODUCTS = "products";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_REVIEWS = "reviews";

    private static final String ROLE_ARTISAN = "artisan";

    private static DatabaseHelper instance;

    private final SQLiteDatabase database;


    // --- -USERS COLUMNS ---


    private static final String COLUMN_ID = "id";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_ROLE = "role";
    private static final String COLUMN_FIRST_NAME = "first_name";
    private static final String COLUMN_LAST_NAME = "last_name";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_SHOP_NAME = "shop_name";
    private static final String COLUMN_BUSINESS_TYPE = "business_type";
    private static final String COLUMN_SOURCING = "sourcing";
    private static final String COLUMN_BIO = "bio";
    private static final String COLUMN_PROFILE_IMAGE = "profile_image";


    //  --- PRODUCTS COLUMNS ---

    private static final String COL_PRODUCT_ID = "id";
    private static final String COL_PRODUCT_ARTISAN_ID = "artisan_id";
    private static final String COL_PRODUCT_NAME = "name";
    private static final String COL_PRODUCT_DESCRIPTION = "description";
    private static final String COL_PRODUCT_CATEGORY = "category";
    private static final String COL_PRODUCT_PRICE = "price";
    private static final String COL_PRODUCT_RATING = "rating";
    private static final String COL_PRODUCT_IMAGE_URI = "image_uri";
    private static final String COL_PRODUCT_MIN_ORDER_QTY = "min_order_quantity";
    private static final String COL_PRODUCT_UNIT = "unit";
    private static final String COL_PRODUCT_LEAD_TIME = "lead_time_days";
    private static final String COL_PRODUCT_AVAILABILITY = "availability";
    private static final String COL_PRODUCT_WEEKLY_CAPACITY = "weekly_capacity";
    private static final String COL_PRODUCT_DELIVERY_OPTIONS = "delivery_options";
    private static final String COL_PRODUCT_DELIVERY_ZONES = "delivery_zones";
    private static final String COL_PRODUCT_DELIVERY_FEE = "delivery_fee";
    private static final String COL_PRODUCT_MATERIALS = "materials_or_ingredients";


    // ---  ORDERS COLUMNS ---

    private static final String COL_ORDER_ID = "id";
    private static final String COL_ORDER_PRODUCT_ID = "product_id";
    private static final String COL_ORDER_ARTISAN_ID = "artisan_id";
    private static final String COL_ORDER_CUSTOMER_NAME = "customer_name";
    private static final String COL_ORDER_DETAILS = "order_details";
    private static final String COL_ORDER_TIME_AGO = "time_ago";
    private static final String COL_ORDER_STATUS = "status";

    // ---  REVIEWS COLUMNS- ---

    private static final String COL_REVIEW_ID = "id";
    private static final String COL_REVIEW_ARTISAN_ID = "artisan_id";
    private static final String COL_REVIEW_USER_NAME = "user_name";
    private static final String COL_REVIEW_RATING = "rating";
    private static final String COL_REVIEW_COMMENT = "comment";
    private static final String COL_REVIEW_DATE = "date";
    private static final String COL_REVIEW_ORDER_ID = "order_id";

    // ---  CONSTRUCTOR ---

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

        // This opens the database and triggers the appropriate
        // creation or upgrade methods when necessary.
        database = getWritableDatabase();
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }

        return instance;
    }


    // ---  DATABASE CREATION ---


    @Override
    public void onCreate(SQLiteDatabase db) {

        // USERS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_EMAIL + " TEXT UNIQUE, " +
                        COLUMN_PASSWORD + " TEXT, " +
                        COLUMN_ROLE + " TEXT, " +
                        COLUMN_FIRST_NAME + " TEXT, " +
                        COLUMN_LAST_NAME + " TEXT, " +
                        COLUMN_PHONE + " TEXT, " +
                        COLUMN_LOCATION + " TEXT, " +
                        COLUMN_SHOP_NAME + " TEXT, " +
                        COLUMN_BUSINESS_TYPE + " TEXT, " +
                        COLUMN_SOURCING + " TEXT, " +
                        COLUMN_BIO + " TEXT)"
        );

        // PRODUCTS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCTS + " (" +
                        COL_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_PRODUCT_ARTISAN_ID + " INTEGER, " +
                        COL_PRODUCT_NAME + " TEXT, " +
                        COL_PRODUCT_DESCRIPTION + " TEXT, " +
                        COL_PRODUCT_CATEGORY + " TEXT, " +
                        COL_PRODUCT_PRICE + " TEXT, " +
                        COL_PRODUCT_RATING + " TEXT, " +
                        COL_PRODUCT_IMAGE_URI + " TEXT, " +
                        COL_PRODUCT_MIN_ORDER_QTY + " INTEGER DEFAULT 1, " +
                        COL_PRODUCT_UNIT + " TEXT DEFAULT 'piece', " +
                        COL_PRODUCT_LEAD_TIME + " INTEGER DEFAULT 0, " +
                        COL_PRODUCT_AVAILABILITY + " TEXT DEFAULT 'IN_STOCK', " +
                        COL_PRODUCT_WEEKLY_CAPACITY + " INTEGER DEFAULT 0, " +
                        COL_PRODUCT_DELIVERY_OPTIONS + " TEXT DEFAULT 'BOTH', " +
                        COL_PRODUCT_DELIVERY_ZONES + " TEXT, " +
                        COL_PRODUCT_DELIVERY_FEE + " REAL DEFAULT 0.0, " +
                        COL_PRODUCT_MATERIALS + " TEXT, " +
                        "is_deleted INTEGER DEFAULT 0, " +
                        "deleted_at TEXT)"
        );

        // ORDERS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_ORDERS + " (" +
                        COL_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_ORDER_PRODUCT_ID + " INTEGER, " +
                        COL_ORDER_ARTISAN_ID + " INTEGER, " +
                        "customer_id INTEGER DEFAULT 0, " +
                        COL_ORDER_CUSTOMER_NAME + " TEXT, " +
                        COL_ORDER_DETAILS + " TEXT, " +
                        COL_ORDER_TIME_AGO + " TEXT, " +
                        COL_ORDER_STATUS + " TEXT)"
        );

        // REVIEWS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_REVIEWS + " (" +
                        COL_REVIEW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_REVIEW_ORDER_ID + " INTEGER UNIQUE, " +
                        COL_REVIEW_ARTISAN_ID + " INTEGER, " +
                        COL_REVIEW_USER_NAME + " TEXT, " +
                        COL_REVIEW_RATING + " TEXT, " +
                        COL_REVIEW_COMMENT + " TEXT, " +
                        COL_REVIEW_DATE + " TEXT)"
        );

        // Also verify the users schema.
        ensureLocationColumn(db);
        ensureProfileImageColumn(db);

        // Seed initial artisan profiles and products
        DatabaseSeeder.seedDatabase(db);
    }


    // ---  DATABASE UPGRADE ---

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            ensureLocationColumn(db);
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_REVIEWS +
                    " ADD COLUMN " + COL_REVIEW_ORDER_ID + " INTEGER");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_review_order " +
                    "ON " + TABLE_REVIEWS + "(" + COL_REVIEW_ORDER_ID + ")");
        }
        if (oldVersion < 4) {
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN is_deleted INTEGER DEFAULT 0"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN deleted_at TEXT"); } catch (Exception ignored) {}
        }
        if (oldVersion < 5) {
            try { db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN " + COL_ORDER_PRODUCT_ID + " INTEGER"); } catch (Exception ignored) {}
        }
        if (oldVersion < 7) {
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_MIN_ORDER_QTY + " INTEGER DEFAULT 1"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_UNIT + " TEXT DEFAULT 'piece'"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_LEAD_TIME + " INTEGER DEFAULT 0"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_AVAILABILITY + " TEXT DEFAULT 'IN_STOCK'"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_WEEKLY_CAPACITY + " INTEGER DEFAULT 0"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_DELIVERY_OPTIONS + " TEXT DEFAULT 'BOTH'"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_DELIVERY_ZONES + " TEXT"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_DELIVERY_FEE + " REAL DEFAULT 0.0"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE " + TABLE_PRODUCTS + " ADD COLUMN " + COL_PRODUCT_MATERIALS + " TEXT"); } catch (Exception ignored) {}
        }

        if (oldVersion < 8) {
            ensureProfileImageColumn(db);
        }

        if (oldVersion < 9) {
            try { db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN customer_id INTEGER DEFAULT 0"); } catch (Exception ignored) {}
        }

        DatabaseSeeder.seedDatabase(db);
    }

    //  --- DATABASE OPEN ---

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);

        // Safety check for databases created by the previous
        // implementation, which did not use SQLiteOpenHelper.
        ensureLocationColumn(db);
        ensureProfileImageColumn(db);
    }


    // --- CHECK AND ADD MISSING LOCATION COLUMN ---


    private void ensureLocationColumn(SQLiteDatabase db) {

        Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + TABLE_USERS + ")",
                null
        );

        boolean locationExists = false;

        try {
            int nameIndex = cursor.getColumnIndexOrThrow("name");

            while (cursor.moveToNext()) {
                String columnName = cursor.getString(nameIndex);

                if (COLUMN_LOCATION.equals(columnName)) {
                    locationExists = true;
                    break;
                }
            }

        } finally {
            cursor.close();
        }

        if (!locationExists) {
            db.execSQL(
                    "ALTER TABLE " + TABLE_USERS +
                            " ADD COLUMN " + COLUMN_LOCATION + " TEXT"
            );
        }
    }

    private void ensureProfileImageColumn(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + TABLE_USERS + ")", null);
        boolean exists = false;
        try {
            int nameIndex = cursor.getColumnIndex("name");
            if (nameIndex != -1) {
                while (cursor.moveToNext()) {
                    if (COLUMN_PROFILE_IMAGE.equalsIgnoreCase(cursor.getString(nameIndex))) {
                        exists = true;
                        break;
                    }
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        if (!exists) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_PROFILE_IMAGE + " TEXT");
            } catch (Exception ignored) {}
        }
    }


    // ---  EMAIL NORMALIZATION ---

    private String normalizeEmail(String email) {

        if (email == null) {
            return "";
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }


    // ---  CHECK IF EMAIL EXISTS ---

    public boolean isEmailExists(String email) {

        String normalizedEmail = normalizeEmail(email);

        Cursor cursor = database.rawQuery(
                "SELECT 1 FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{normalizedEmail}
        );

        try {
            return cursor.moveToFirst();

        } finally {
            cursor.close();
        }
    }


    //  --- INSERT USER ---


    public boolean insertUser(
            String email,
            String password,
            String role,
            String firstName,
            String lastName,
            String phone,
            String location,
            String shopName,
            String businessType,
            String sourcing,
            String bio
    ) {

        if (email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        if (isEmailExists(email)) {
            return false;
        }

        ContentValues values = new ContentValues();

        values.put(COLUMN_EMAIL, normalizeEmail(email));
        values.put(COLUMN_PASSWORD,
                BCrypt.hashpw(password, BCrypt.gensalt(12)));

        values.put(COLUMN_ROLE, role);
        values.put(COLUMN_FIRST_NAME, firstName);
        values.put(COLUMN_LAST_NAME, lastName);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_SHOP_NAME, shopName);
        values.put(COLUMN_BUSINESS_TYPE, businessType);
        values.put(COLUMN_SOURCING, sourcing);
        values.put(COLUMN_BIO, bio);

        long result = database.insert(TABLE_USERS, null, values);

        return result != -1;
    }


    // ---  GET USER ROLE ---

    public String getUserRole(String email) {

        Cursor cursor = database.rawQuery(
                "SELECT " + COLUMN_ROLE +
                        " FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{normalizeEmail(email)}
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

    // ---  GET USER ID ---

    public int getUserId(String email) {

        Cursor cursor = database.rawQuery(
                "SELECT " + COLUMN_ID +
                        " FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{normalizeEmail(email)}
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }

            return -1;

        } finally {
            cursor.close();
        }
    }

    // ---  CHECK USER LOGIN ---

    public boolean checkUser(String email, String password) {

        if (email == null || password == null) {
            return false;
        }

        Cursor cursor = database.rawQuery(
                "SELECT " + COLUMN_PASSWORD +
                        " FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{normalizeEmail(email)}
        );

        try {
            if (cursor.moveToFirst()) {

                String storedHash = cursor.getString(0);

                if (storedHash == null || storedHash.isEmpty()) {
                    return false;
                }

                return BCrypt.checkpw(password, storedHash);
            }

            return false;

        } catch (IllegalArgumentException e) {
            // The stored hash is invalid or malformed.
            return false;

        } finally {
            cursor.close();
        }
    }

    private Product mapCursorToProduct(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID));
        int artisanId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ARTISAN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_DESCRIPTION));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_CATEGORY));
        String price = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_PRICE));
        String rating = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_RATING));
        String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_IMAGE_URI));

        int isDeletedIdx = cursor.getColumnIndex("is_deleted");
        boolean isDeleted = isDeletedIdx != -1 && cursor.getInt(isDeletedIdx) == 1;

        int artisanNameIdx = cursor.getColumnIndex(COLUMN_SHOP_NAME);
        String artisanName = artisanNameIdx != -1 ? cursor.getString(artisanNameIdx) : null;

        int minQtyIdx = cursor.getColumnIndex(COL_PRODUCT_MIN_ORDER_QTY);
        double minOrderQuantity = minQtyIdx != -1 ? cursor.getDouble(minQtyIdx) : 1.0;

        int unitIdx = cursor.getColumnIndex(COL_PRODUCT_UNIT);
        String unit = unitIdx != -1 ? cursor.getString(unitIdx) : "piece";

        int leadTimeIdx = cursor.getColumnIndex(COL_PRODUCT_LEAD_TIME);
        int leadTimeDays = leadTimeIdx != -1 ? cursor.getInt(leadTimeIdx) : 0;

        int availabilityIdx = cursor.getColumnIndex(COL_PRODUCT_AVAILABILITY);
        String availability = availabilityIdx != -1 ? cursor.getString(availabilityIdx) : "IN_STOCK";

        int capIdx = cursor.getColumnIndex(COL_PRODUCT_WEEKLY_CAPACITY);
        int weeklyCapacity = capIdx != -1 ? cursor.getInt(capIdx) : 0;

        int delOptIdx = cursor.getColumnIndex(COL_PRODUCT_DELIVERY_OPTIONS);
        String deliveryOptions = delOptIdx != -1 ? cursor.getString(delOptIdx) : "BOTH";

        int zonesIdx = cursor.getColumnIndex(COL_PRODUCT_DELIVERY_ZONES);
        String deliveryZones = zonesIdx != -1 ? cursor.getString(zonesIdx) : "";

        int feeIdx = cursor.getColumnIndex(COL_PRODUCT_DELIVERY_FEE);
        double deliveryFee = feeIdx != -1 ? cursor.getDouble(feeIdx) : 0.0;

        int matIdx = cursor.getColumnIndex(COL_PRODUCT_MATERIALS);
        String materials = matIdx != -1 ? cursor.getString(matIdx) : "";

        return new Product(id, artisanId, name, description, category, price, rating, imageUri, artisanName, isDeleted,
                minOrderQuantity, unit, leadTimeDays, availability, weeklyCapacity, deliveryOptions, deliveryZones, deliveryFee, materials);
    }

    public int getWeeklyOrderedQuantity(int productId) {
        int totalQty = 0;
        Cursor cursor = database.rawQuery(
                "SELECT " + COL_ORDER_DETAILS + " FROM " + TABLE_ORDERS +
                        " WHERE " + COL_ORDER_PRODUCT_ID + " = ?" +
                        " AND UPPER(" + COL_ORDER_STATUS + ") NOT IN ('CANCELLED', 'REJECTED')",
                new String[]{String.valueOf(productId)}
        );
        try {
            if (cursor.moveToFirst()) {
                do {
                    String details = cursor.getString(0);
                    if (details != null && !details.isEmpty()) {
                        int xIndex = details.indexOf("×");
                        if (xIndex == -1) xIndex = details.indexOf("x");
                        if (xIndex > 0) {
                            try {
                                totalQty += Integer.parseInt(details.substring(0, xIndex).trim());
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return totalQty;
    }

    // --- UNIFIED FILTERED PRODUCTS QUERY WITH PAGINATION & SORTING ---

    // --- UNIFIED FILTERED PRODUCTS QUERY WITH PAGINATION & SORTING ---

    public List<Product> getFilteredProducts(
            String searchQuery,
            String category,
            String zone,
            String sortBy,
            double minPrice,
            double maxPrice,
            float minRating,
            List<String> options,
            int limit,
            int offset
    ) {
        List<Product> productList = new ArrayList<>();
        List<String> argsList = new ArrayList<>();

        StringBuilder query = new StringBuilder(
                "SELECT p.*, u." + COLUMN_SHOP_NAME +
                        " FROM " + TABLE_PRODUCTS + " p" +
                        " INNER JOIN " + TABLE_USERS + " u ON p." + COL_PRODUCT_ARTISAN_ID + " = u." + COLUMN_ID
        );

        if ("TOP_RATED".equalsIgnoreCase(sortBy) || minRating > 0.0f) {
            query.append(" LEFT JOIN ").append(TABLE_REVIEWS).append(" r ON p.").append(COL_PRODUCT_ID).append(" = r.").append(COL_REVIEW_ORDER_ID);
        }

        query.append(" WHERE LOWER(u.").append(COLUMN_ROLE).append(") = ?");
        argsList.add(ROLE_ARTISAN);
        query.append(" AND (p.is_deleted = 0 OR p.is_deleted IS NULL)");

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            query.append(" AND (LOWER(p.").append(COL_PRODUCT_NAME).append(") LIKE ?")
                 .append(" OR LOWER(p.").append(COL_PRODUCT_CATEGORY).append(") LIKE ?")
                 .append(" OR LOWER(u.").append(COLUMN_SHOP_NAME).append(") LIKE ?)");
            String filter = "%" + searchQuery.trim().toLowerCase(Locale.ROOT) + "%";
            argsList.add(filter);
            argsList.add(filter);
            argsList.add(filter);
        }

        if (category != null && !category.trim().isEmpty() && !"All".equalsIgnoreCase(category) && !"ALL".equalsIgnoreCase(category)) {
            String catFilter = category.trim().toLowerCase(Locale.ROOT);
            if (catFilter.contains("baking")) catFilter = "baking";
            else if (catFilter.contains("wood")) catFilter = "wood";
            else if (catFilter.contains("art")) catFilter = "art";
            else if (catFilter.contains("candle")) catFilter = "candle";
            else if (catFilter.contains("ceramic")) catFilter = "ceramic";
            else if (catFilter.contains("textile")) catFilter = "textile";
            else if (catFilter.contains("jewel")) catFilter = "jewel";

            query.append(" AND (LOWER(p.").append(COL_PRODUCT_CATEGORY).append(") LIKE ?")
                 .append(" OR LOWER(p.").append(COL_PRODUCT_NAME).append(") LIKE ?)");
            String catParam = "%" + catFilter + "%";
            argsList.add(catParam);
            argsList.add(catParam);
        }

        if (zone != null && !zone.trim().isEmpty() && !"All".equalsIgnoreCase(zone) && !"All Tunisia".equalsIgnoreCase(zone) && !"Toute la Tunisie".equalsIgnoreCase(zone)) {
            query.append(" AND LOWER(u.").append(COLUMN_LOCATION).append(") LIKE ?");
            argsList.add("%" + zone.trim().toLowerCase(Locale.ROOT) + "%");
        }

        if (maxPrice > 0.0 && maxPrice < 150.0) {
            query.append(" AND CAST(REPLACE(REPLACE(p.").append(COL_PRODUCT_PRICE).append(", 'DT+', ''), 'DT', '') AS REAL) BETWEEN ? AND ?");
            argsList.add(String.valueOf(minPrice));
            argsList.add(String.valueOf(maxPrice));
        } else if (minPrice > 0.0) {
            query.append(" AND CAST(REPLACE(REPLACE(p.").append(COL_PRODUCT_PRICE).append(", 'DT+', ''), 'DT', '') AS REAL) >= ?");
            argsList.add(String.valueOf(minPrice));
        }

        if (minRating > 0.0f) {
            query.append(" AND (CAST(p.").append(COL_PRODUCT_RATING).append(" AS REAL) >= ? OR AVG(CAST(r.").append(COL_REVIEW_RATING).append(" AS REAL)) >= ?)");
            argsList.add(String.valueOf(minRating));
            argsList.add(String.valueOf(minRating));
        }

        if (options != null) {
            for (String opt : options) {
                if ("IN_STOCK".equalsIgnoreCase(opt)) {
                    query.append(" AND p.").append(COL_PRODUCT_AVAILABILITY).append(" = 'IN_STOCK'");
                } else if ("MADE_TO_ORDER".equalsIgnoreCase(opt)) {
                    query.append(" AND p.").append(COL_PRODUCT_AVAILABILITY).append(" = 'MADE_TO_ORDER'");
                } else if ("LIMITED".equalsIgnoreCase(opt)) {
                    query.append(" AND p.").append(COL_PRODUCT_AVAILABILITY).append(" = 'LIMITED'");
                } else if ("DELIVERY".equalsIgnoreCase(opt)) {
                    query.append(" AND p.").append(COL_PRODUCT_DELIVERY_OPTIONS).append(" IN ('DELIVERY', 'BOTH')");
                } else if ("PICKUP".equalsIgnoreCase(opt)) {
                    query.append(" AND p.").append(COL_PRODUCT_DELIVERY_OPTIONS).append(" IN ('PICKUP', 'BOTH')");
                }
            }
        }

        if ("TOP_RATED".equalsIgnoreCase(sortBy) || minRating > 0.0f) {
            query.append(" GROUP BY p.").append(COL_PRODUCT_ID);
        }

        String orderClause;
        if (sortBy == null) sortBy = "LATEST";
        switch (sortBy.toUpperCase(Locale.ROOT)) {
            case "PRICE_ASC":
                orderClause = " ORDER BY CAST(REPLACE(REPLACE(p." + COL_PRODUCT_PRICE + ", 'DT+', ''), 'DT', '') AS REAL) ASC, p." + COL_PRODUCT_ID + " DESC";
                break;
            case "PRICE_DESC":
                orderClause = " ORDER BY CAST(REPLACE(REPLACE(p." + COL_PRODUCT_PRICE + ", 'DT+', ''), 'DT', '') AS REAL) DESC, p." + COL_PRODUCT_ID + " DESC";
                break;
            case "TOP_RATED":
                orderClause = " ORDER BY COALESCE(AVG(CAST(r." + COL_REVIEW_RATING + " AS REAL)), CAST(p." + COL_PRODUCT_RATING + " AS REAL), 0) DESC, p." + COL_PRODUCT_ID + " DESC";
                break;
            case "LATEST":
            default:
                orderClause = " ORDER BY p." + COL_PRODUCT_ID + " DESC";
                break;
        }
        query.append(orderClause);

        if (limit > 0) {
            query.append(" LIMIT ? OFFSET ?");
            argsList.add(String.valueOf(limit));
            argsList.add(String.valueOf(Math.max(offset, 0)));
        }

        Cursor cursor = database.rawQuery(query.toString(), argsList.toArray(new String[0]));
        try {
            if (cursor.moveToFirst()) {
                do {
                    productList.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return productList;
    }

    public List<Product> getFilteredProducts(
            String searchQuery,
            String category,
            String zone,
            String sortBy,
            int limit,
            int offset
    ) {
        return getFilteredProducts(searchQuery, category, zone, sortBy, 0.0, 150.0, 0.0f, null, limit, offset);
    }

    public List<String> getDistinctArtisanLocations() {
        List<String> locations = new ArrayList<>();
        Cursor cursor = database.rawQuery(
                "SELECT DISTINCT " + COLUMN_LOCATION + " FROM " + TABLE_USERS +
                        " WHERE LOWER(" + COLUMN_ROLE + ") = ?" +
                        " AND " + COLUMN_LOCATION + " IS NOT NULL" +
                        " AND " + COLUMN_LOCATION + " != ''",
                new String[]{ROLE_ARTISAN}
        );
        try {
            if (cursor.moveToFirst()) {
                do {
                    String loc = cursor.getString(0);
                    if (loc != null && !loc.trim().isEmpty()) {
                        locations.add(loc.trim());
                    }
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return locations;
    }

    // ---  INSERT PRODUCT ---

    public boolean insertProduct(
            int artisanId, String name, String description, String category,
            String price, String rating, String imageUri,
            double minOrderQuantity, String unit, int leadTimeDays, String availability,
            int weeklyCapacity, String deliveryOptions, String deliveryZones, double deliveryFee,
            String materialsOrIngredients
    ) {
        Cursor cursor = database.rawQuery(
                "SELECT 1 FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_ID + " = ?" +
                        " AND LOWER(" + COLUMN_ROLE + ") = ?",
                new String[]{String.valueOf(artisanId), ROLE_ARTISAN}
        );
        boolean isArtisan;
        try {
            isArtisan = cursor.moveToFirst();
        } finally {
            cursor.close();
        }
        if (!isArtisan) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_ARTISAN_ID, artisanId);
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_PRODUCT_DESCRIPTION, description);
        values.put(COL_PRODUCT_CATEGORY, category);
        values.put(COL_PRODUCT_PRICE, price);
        values.put(COL_PRODUCT_RATING, rating);
        values.put(COL_PRODUCT_IMAGE_URI, imageUri);
        values.put(COL_PRODUCT_MIN_ORDER_QTY, minOrderQuantity);
        values.put(COL_PRODUCT_UNIT, unit);
        values.put(COL_PRODUCT_LEAD_TIME, leadTimeDays);
        values.put(COL_PRODUCT_AVAILABILITY, availability);
        values.put(COL_PRODUCT_WEEKLY_CAPACITY, weeklyCapacity);
        values.put(COL_PRODUCT_DELIVERY_OPTIONS, deliveryOptions);
        values.put(COL_PRODUCT_DELIVERY_ZONES, deliveryZones);
        values.put(COL_PRODUCT_DELIVERY_FEE, deliveryFee);
        values.put(COL_PRODUCT_MATERIALS, materialsOrIngredients);

        long result = database.insert(TABLE_PRODUCTS, null, values);
        return result != -1;
    }

    public boolean insertProduct(
            int artisanId,
            String name,
            String description,
            String category,
            String price,
            String rating,
            String imageUri
    ) {
        return insertProduct(artisanId, name, description, category, price, rating, imageUri,
                1, "piece", 0, "IN_STOCK", 0, "BOTH", "", 0.0, "");
    }

    // ---  GET ALL PRODUCTS ---

    public List<Product> getAllProducts() {
        List<Product> productList = new ArrayList<>();
        String query =
                "SELECT p.*, u." + COLUMN_SHOP_NAME +
                        " FROM " + TABLE_PRODUCTS + " p" +
                        " INNER JOIN " + TABLE_USERS + " u" +
                        " ON p." + COL_PRODUCT_ARTISAN_ID + " = u." + COLUMN_ID +
                        " WHERE LOWER(u." + COLUMN_ROLE + ") = ?" +
                        " AND (p.is_deleted = 0 OR p.is_deleted IS NULL)";

        Cursor cursor = database.rawQuery(query, new String[]{ROLE_ARTISAN});
        try {
            if (cursor.moveToFirst()) {
                do {
                    productList.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return productList;
    }

    // ---  GET PRODUCTS BY CATEGORY ---

    public List<Product> getProductsByCategory(String category) {
        if ("All".equalsIgnoreCase(category) || category == null || category.trim().isEmpty()) {
            return getAllProducts();
        }

        String searchTag = category.trim().toLowerCase(Locale.ROOT);
        if (searchTag.contains("baking")) searchTag = "baking";
        else if (searchTag.contains("wood")) searchTag = "wood";
        else if (searchTag.contains("art")) searchTag = "art";
        else if (searchTag.contains("candle")) searchTag = "candle";
        else if (searchTag.contains("ceramic")) searchTag = "ceramic";
        else if (searchTag.contains("textile")) searchTag = "textile";
        else if (searchTag.contains("jewel")) searchTag = "jewel";

        List<Product> productList = new ArrayList<>();
        String query =
                "SELECT p.*, u." + COLUMN_SHOP_NAME +
                        " FROM " + TABLE_PRODUCTS + " p" +
                        " INNER JOIN " + TABLE_USERS + " u" +
                        " ON p." + COL_PRODUCT_ARTISAN_ID + " = u." + COLUMN_ID +
                        " WHERE LOWER(u." + COLUMN_ROLE + ") = ?" +
                        " AND (p.is_deleted = 0 OR p.is_deleted IS NULL)" +
                        " AND (LOWER(p." + COL_PRODUCT_CATEGORY + ") LIKE ?" +
                        " OR LOWER(p." + COL_PRODUCT_NAME + ") LIKE ?)";

        String filterParam = "%" + searchTag + "%";
        Cursor cursor = database.rawQuery(query, new String[]{ROLE_ARTISAN, filterParam, filterParam});

        try {
            if (cursor.moveToFirst()) {
                do {
                    productList.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return productList;
    }

    // --- SEARCH PRODUCTS ---

    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }

        List<Product> productList = new ArrayList<>();
        String sql = "SELECT p.*, u." + COLUMN_SHOP_NAME +
                " FROM " + TABLE_PRODUCTS + " p" +
                " INNER JOIN " + TABLE_USERS + " u ON p." + COL_PRODUCT_ARTISAN_ID + " = u." + COLUMN_ID +
                " WHERE (p.is_deleted = 0 OR p.is_deleted IS NULL)" +
                " AND (LOWER(p." + COL_PRODUCT_NAME + ") LIKE ?" +
                " OR LOWER(p." + COL_PRODUCT_CATEGORY + ") LIKE ?" +
                " OR LOWER(u." + COLUMN_SHOP_NAME + ") LIKE ?)";
        String filter = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
        Cursor cursor = database.rawQuery(sql, new String[]{filter, filter, filter});
        try {
            if (cursor.moveToFirst()) {
                do {
                    productList.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return productList;
    }

    // --- GET PRODUCT BY ID ---

    public Product getProductById(int productId) {
        String query =
                "SELECT p.*, u." + COLUMN_SHOP_NAME +
                        " FROM " + TABLE_PRODUCTS + " p" +
                        " LEFT JOIN " + TABLE_USERS + " u" +
                        " ON p." + COL_PRODUCT_ARTISAN_ID + " = u." + COLUMN_ID +
                        " WHERE p." + COL_PRODUCT_ID + " = ?";

        Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(productId)});
        try {
            if (cursor.moveToFirst()) {
                return mapCursorToProduct(cursor);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    // --- PRODUCT MANAGEMENT ---

    public boolean isProductDeleted(int productId) {
        Cursor cursor = database.rawQuery(
                "SELECT is_deleted FROM " + TABLE_PRODUCTS + " WHERE " + COL_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(productId)}
        );
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0) == 1;
            }
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            cursor.close();
        }
    }

    public boolean updateProduct(
            int productId, int artisanId, String name, String description, String category,
            String price, String rating, String imageUri,
            double minOrderQuantity, String unit, int leadTimeDays, String availability,
            int weeklyCapacity, String deliveryOptions, String deliveryZones, double deliveryFee,
            String materialsOrIngredients
    ) {
        if (isProductDeleted(productId)) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_PRODUCT_DESCRIPTION, description);
        values.put(COL_PRODUCT_CATEGORY, category);
        values.put(COL_PRODUCT_PRICE, price);
        if (rating != null) values.put(COL_PRODUCT_RATING, rating);
        if (imageUri != null) values.put(COL_PRODUCT_IMAGE_URI, imageUri);
        values.put(COL_PRODUCT_MIN_ORDER_QTY, minOrderQuantity);
        values.put(COL_PRODUCT_UNIT, unit);
        values.put(COL_PRODUCT_LEAD_TIME, leadTimeDays);
        values.put(COL_PRODUCT_AVAILABILITY, availability);
        values.put(COL_PRODUCT_WEEKLY_CAPACITY, weeklyCapacity);
        values.put(COL_PRODUCT_DELIVERY_OPTIONS, deliveryOptions);
        values.put(COL_PRODUCT_DELIVERY_ZONES, deliveryZones);
        values.put(COL_PRODUCT_DELIVERY_FEE, deliveryFee);
        values.put(COL_PRODUCT_MATERIALS, materialsOrIngredients);

        int rows = database.update(TABLE_PRODUCTS, values, COL_PRODUCT_ID + " = ? AND " + COL_PRODUCT_ARTISAN_ID + " = ?", new String[]{String.valueOf(productId), String.valueOf(artisanId)});
        return rows > 0;
    }

    public boolean updateProduct(int productId, int artisanId, String name, String description, String category, String price, String rating, String imageUri) {
        return updateProduct(productId, artisanId, name, description, category, price, rating, imageUri,
                1, "piece", 0, "IN_STOCK", 0, "BOTH", "", 0.0, "");
    }

    public boolean softDeleteProduct(int productId, int artisanId) {
        if (isProductDeleted(productId)) {
            return false;
        }

        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("is_deleted", 1);
            values.put("deleted_at", new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date()));

            int rows = database.update(TABLE_PRODUCTS, values,
                    COL_PRODUCT_ID + " = ? AND " + COL_PRODUCT_ARTISAN_ID + " = ?",
                    new String[]{String.valueOf(productId), String.valueOf(artisanId)});

            if (rows <= 0) {
                return false;
            }

            // Also retrieve product name to cancel pending orders matching product_id OR order_details
            String productName = null;
            Cursor pCursor = database.rawQuery(
                    "SELECT " + COL_PRODUCT_NAME + " FROM " + TABLE_PRODUCTS + " WHERE " + COL_PRODUCT_ID + " = ?",
                    new String[]{String.valueOf(productId)}
            );
            try {
                if (pCursor.moveToFirst()) {
                    productName = pCursor.getString(0);
                }
            } finally {
                pCursor.close();
            }

            if (productName != null && !productName.trim().isEmpty()) {
                database.execSQL(
                        "UPDATE " + TABLE_ORDERS +
                                " SET " + COL_ORDER_STATUS + " = 'CANCELLED'" +
                                " WHERE (" + COL_ORDER_PRODUCT_ID + " = ? OR " + COL_ORDER_DETAILS + " LIKE ?)" +
                                " AND UPPER(" + COL_ORDER_STATUS + ") IN ('NEW', 'PENDING')",
                        new Object[]{productId, "%" + productName.trim() + "%"}
                );
            } else {
                database.execSQL(
                        "UPDATE " + TABLE_ORDERS +
                                " SET " + COL_ORDER_STATUS + " = 'CANCELLED'" +
                                " WHERE " + COL_ORDER_PRODUCT_ID + " = ?" +
                                " AND UPPER(" + COL_ORDER_STATUS + ") IN ('NEW', 'PENDING')",
                        new Object[]{productId}
                );
            }

            database.setTransactionSuccessful();
            return true;
        } finally {
            database.endTransaction();
        }
    }

    public boolean restoreProduct(int productId, int artisanId) {
        if (!isProductDeleted(productId)) {
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("is_deleted", 0);
        values.putNull("deleted_at");

        int rows = database.update(TABLE_PRODUCTS, values, COL_PRODUCT_ID + " = ? AND " + COL_PRODUCT_ARTISAN_ID + " = ?", new String[]{String.valueOf(productId), String.valueOf(artisanId)});
        return rows > 0;
    }

    // --- INSERT ORDER ---

    public boolean insertOrder(int productId, int artisanId, int customerId, String customerName, String details, String timeAgo, String status) {
        if (productId > 0 && isProductDeleted(productId)) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COL_ORDER_PRODUCT_ID, productId);
        values.put(COL_ORDER_ARTISAN_ID, artisanId);
        values.put("customer_id", customerId);
        values.put(COL_ORDER_CUSTOMER_NAME, customerName);
        values.put(COL_ORDER_DETAILS, details);
        values.put(COL_ORDER_TIME_AGO, timeAgo);
        values.put(COL_ORDER_STATUS, status);

        long result = database.insert(TABLE_ORDERS, null, values);
        return result != -1;
    }

    public boolean insertOrder(int productId, int artisanId, String customerName, String details, String timeAgo, String status) {
        return insertOrder(productId, artisanId, 0, customerName, details, timeAgo, status);
    }

    public boolean insertOrder(int artisanId, String customerName, String details, String timeAgo, String status) {
        return insertOrder(0, artisanId, 0, customerName, details, timeAgo, status);
    }

    // --- UPDATE ORDER STATUS (STATE MACHINE) ---

    public boolean updateOrderStatus(int orderId, String newStatus, String actorRole) {
        Cursor cursor = database.rawQuery(
                "SELECT " + COL_ORDER_STATUS + ", " + COL_ORDER_PRODUCT_ID + ", " + COL_ORDER_DETAILS +
                        " FROM " + TABLE_ORDERS + " WHERE " + COL_ORDER_ID + " = ?",
                new String[]{String.valueOf(orderId)}
        );

        String currentStatus = "NEW";
        int productId = 0;
        String details = "";
        try {
            if (cursor.moveToFirst()) {
                currentStatus = cursor.getString(0);
                productId = cursor.getInt(1);
                details = cursor.getString(2);
            } else {
                return false;
            }
        } finally {
            cursor.close();
        }

        // Before transition to ACCEPTED, verify order is still NEW/PENDING and product is active
        if ("ACCEPTED".equalsIgnoreCase(newStatus)) {
            if (!"NEW".equalsIgnoreCase(currentStatus) && !"PENDING".equalsIgnoreCase(currentStatus)) {
                return false;
            }

            boolean productDeleted = false;
            if (productId > 0) {
                productDeleted = isProductDeleted(productId);
            } else if (details != null && !details.isEmpty()) {
                Cursor prodCursor = database.rawQuery(
                        "SELECT is_deleted FROM " + TABLE_PRODUCTS + " WHERE ? LIKE '%' || " + COL_PRODUCT_NAME + " || '%'",
                        new String[]{details}
                );
                try {
                    if (prodCursor.moveToFirst()) {
                        productDeleted = (prodCursor.getInt(0) == 1);
                    }
                } finally {
                    prodCursor.close();
                }
            }

            if (productDeleted) {
                return false;
            }
        }

        if (!isValidTransition(currentStatus, newStatus, actorRole)) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COL_ORDER_STATUS, newStatus.toUpperCase(Locale.ROOT));
        long result = database.update(TABLE_ORDERS, values, COL_ORDER_ID + " = ?", new String[]{String.valueOf(orderId)});
        return result > 0;
    }

    // --- GET ORDERS FOR SHOP OWNER (CUSTOMER) ---

    public List<Order> getOrdersForCustomer(String shopName, String searchQuery, String statusFilter) {
        List<Order> orderList = new ArrayList<>();
        if (shopName == null || shopName.trim().isEmpty()) {
            return orderList;
        }

        List<String> argsList = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM " + TABLE_ORDERS + " WHERE LOWER(" + COL_ORDER_CUSTOMER_NAME + ") LIKE ?");
        argsList.add("%" + shopName.trim().toLowerCase(Locale.ROOT) + "%");

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            sql.append(" AND (LOWER(").append(COL_ORDER_DETAILS).append(") LIKE ? OR LOWER(").append(COL_ORDER_STATUS).append(") LIKE ?)");
            String filter = "%" + searchQuery.trim().toLowerCase(Locale.ROOT) + "%";
            argsList.add(filter);
            argsList.add(filter);
        }

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
            if ("NEW_PENDING".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('NEW', 'PENDING')");
            } else if ("IN_PROGRESS".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('ACCEPTED', 'IN_PROGRESS')");
            } else if ("COMPLETED".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('READY', 'COMPLETED')");
            } else if ("CANCELLED".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('CANCELLED', 'REJECTED')");
            } else {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") = ?");
                argsList.add(statusFilter.trim().toUpperCase(Locale.ROOT));
            }
        }

        sql.append(" ORDER BY ").append(COL_ORDER_ID).append(" DESC");

        Cursor cursor = database.rawQuery(sql.toString(), argsList.toArray(new String[0]));

        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORDER_ID));
                    int artId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORDER_ARTISAN_ID));
                    String custName = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_CUSTOMER_NAME));
                    String details = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_DETAILS));
                    String timeAgo = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_TIME_AGO));
                    String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_STATUS));

                    Order order = new Order(id, artId, custName, details, timeAgo, status);
                    orderList.add(order);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return orderList;
    }

    public List<Order> getOrdersForCustomer(String shopName) {
        return getOrdersForCustomer(shopName, null, null);
    }

    public static boolean isValidTransition(String currentStatus, String newStatus, String actorRole) {
        if (currentStatus == null) currentStatus = "NEW";
        currentStatus = currentStatus.toUpperCase(Locale.ROOT);
        newStatus = newStatus.toUpperCase(Locale.ROOT);

        // Terminal states cannot transition further
        if ("COMPLETED".equals(currentStatus) || "REJECTED".equals(currentStatus) || "CANCELLED".equals(currentStatus)) {
            return false;
        }

        if ("ARTISAN".equalsIgnoreCase(actorRole)) {
            if (("NEW".equals(currentStatus) || "PENDING".equals(currentStatus)) && ("ACCEPTED".equals(newStatus) || "REJECTED".equals(newStatus) || "CANCELLED".equals(newStatus))) return true;
            if ("ACCEPTED".equals(currentStatus) && "IN_PROGRESS".equals(newStatus)) return true;
            if ("IN_PROGRESS".equals(currentStatus) && "READY".equals(newStatus)) return true;
        } else if ("SHOP_OWNER".equalsIgnoreCase(actorRole)) {
            if (("NEW".equals(currentStatus) || "PENDING".equals(currentStatus) || "ACCEPTED".equals(currentStatus)) && "CANCELLED".equals(newStatus)) return true;
            if ("READY".equals(currentStatus) && "COMPLETED".equals(newStatus)) return true;
        }
        return false;
    }

    // --- REVIEWS METHODS ---

    public boolean canReviewOrder(int orderId, String shopOwnerIdentifier) {
        if (shopOwnerIdentifier == null || shopOwnerIdentifier.trim().isEmpty()) {
            return false;
        }
        Cursor cursor = database.rawQuery(
                "SELECT " + COL_ORDER_STATUS + ", " + COL_ORDER_CUSTOMER_NAME +
                        " FROM " + TABLE_ORDERS +
                        " WHERE " + COL_ORDER_ID + " = ?",
                new String[]{String.valueOf(orderId)}
        );
        try {
            if (cursor.moveToFirst()) {
                String status = cursor.getString(0);
                String customer = cursor.getString(1);

                if (!"COMPLETED".equalsIgnoreCase(status)) {
                    return false;
                }

                if (customer == null || customer.trim().isEmpty()) {
                    return false;
                }

                String cleanId = shopOwnerIdentifier.trim().toLowerCase(Locale.ROOT);
                String cleanCust = customer.trim().toLowerCase(Locale.ROOT);

                if (cleanCust.contains(cleanId) || cleanId.contains(cleanCust)) {
                    return true;
                }

                int userId = getUserId(shopOwnerIdentifier);
                if (userId != -1) {
                    ArtisanProfileData profile = getArtisanById(userId);
                    if (profile != null) {
                        if (profile.shopName != null && !profile.shopName.isEmpty()
                                && cleanCust.contains(profile.shopName.toLowerCase(Locale.ROOT))) {
                            return true;
                        }
                        if (profile.firstName != null && !profile.firstName.isEmpty()
                                && cleanCust.contains(profile.firstName.toLowerCase(Locale.ROOT))) {
                            return true;
                        }
                    }
                }
                return false;
            }
            return false;
        } finally {
            cursor.close();
        }
    }

    public boolean hasReviewedOrder(int orderId) {
        Cursor cursor = database.rawQuery(
                "SELECT 1 FROM " + TABLE_REVIEWS + " WHERE " + COL_REVIEW_ORDER_ID + " = ?",
                new String[]{String.valueOf(orderId)}
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public boolean insertReview(int orderId, int artisanId, String shopOwnerName,
                                float rating, String comment, String date) {
        if (!canReviewOrder(orderId, shopOwnerName)) {
            return false;
        }
        if (hasReviewedOrder(orderId)) {
            return false;
        }

        if (date == null || date.trim().isEmpty()) {
            date = String.valueOf(System.currentTimeMillis());
        }

        ContentValues values = new ContentValues();
        values.put(COL_REVIEW_ORDER_ID, orderId);
        values.put(COL_REVIEW_ARTISAN_ID, artisanId);
        values.put(COL_REVIEW_USER_NAME, shopOwnerName);
        values.put(COL_REVIEW_RATING, String.valueOf(rating));
        values.put(COL_REVIEW_COMMENT, comment);
        values.put(COL_REVIEW_DATE, date);

        return database.insert(TABLE_REVIEWS, null, values) != -1;
    }

    public boolean updateReviewForOrder(int orderId, float rating, String comment) {
        ContentValues values = new ContentValues();
        values.put(COL_REVIEW_RATING, String.valueOf(rating));
        values.put(COL_REVIEW_COMMENT, comment);
        values.put(COL_REVIEW_DATE, String.valueOf(System.currentTimeMillis()));

        int rows = database.update(TABLE_REVIEWS, values, COL_REVIEW_ORDER_ID + " = ?", new String[]{String.valueOf(orderId)});
        return rows > 0;
    }

    public Review getReviewForOrder(int orderId) {
        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + TABLE_REVIEWS + " WHERE " + COL_REVIEW_ORDER_ID + " = ?",
                new String[]{String.valueOf(orderId)}
        );
        try {
            if (cursor.moveToFirst()) {
                String userName = cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_USER_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_DATE));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_COMMENT));
                float rating = 5.0f;
                try {
                    rating = Float.parseFloat(cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_RATING)));
                } catch (Exception ignored) {}

                return new Review(userName, date, comment, R.drawable.ic_avatar_placeholder, rating);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<Review> getReviewsByArtisanId(int artisanId) {
        List<Review> reviewList = new ArrayList<>();
        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + TABLE_REVIEWS + " WHERE " + COL_REVIEW_ARTISAN_ID + " = ? ORDER BY " + COL_REVIEW_ID + " DESC",
                new String[]{String.valueOf(artisanId)}
        );

        try {
            if (cursor.moveToFirst()) {
                do {
                    String userName = cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_USER_NAME));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_DATE));
                    String comment = cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_COMMENT));
                    float rating = 5.0f;
                    try {
                        rating = Float.parseFloat(cursor.getString(cursor.getColumnIndexOrThrow(COL_REVIEW_RATING)));
                    } catch (Exception ignored) {}

                    Review review = new Review(userName, date, comment, R.drawable.ic_avatar_placeholder, rating);
                    reviewList.add(review);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return reviewList;
    }

    // ---  GET PRODUCT RATING BADGE (REVIEW AVG OR "New") ---

    public String getProductRatingBadge(int productId) {
        float sum = 0f;
        int count = 0;

        String sql = "SELECT r." + COL_REVIEW_RATING + " FROM " + TABLE_REVIEWS + " r " +
                " INNER JOIN " + TABLE_ORDERS + " o ON r." + COL_REVIEW_ORDER_ID + " = o." + COL_ORDER_ID +
                " WHERE o." + COL_ORDER_PRODUCT_ID + " = ?";
        Cursor cursor = database.rawQuery(sql, new String[]{String.valueOf(productId)});
        try {
            if (cursor.moveToFirst()) {
                do {
                    String rStr = cursor.getString(0);
                    if (rStr != null) {
                        try {
                            float r = Float.parseFloat(rStr);
                            sum += r;
                            count++;
                        } catch (Exception ignored) {}
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }

        if (count > 0) {
            float avg = sum / count;
            if (avg == (int) avg) {
                return String.format(Locale.getDefault(), "%d.0 ⭐", (int) avg);
            } else {
                return String.format(Locale.getDefault(), "%.1f ⭐", avg);
            }
        }

        Product product = getProductById(productId);
        if (product != null && product.getRating() != null && !product.getRating().trim().isEmpty()) {
            String storedRating = product.getRating().trim();
            if (!"New".equalsIgnoreCase(storedRating)) {
                try {
                    float r = Float.parseFloat(storedRating.replace("⭐", "").trim());
                    if (r == (int) r) {
                        return String.format(Locale.getDefault(), "%d.0 ⭐", (int) r);
                    } else {
                        return String.format(Locale.getDefault(), "%.1f ⭐", r);
                    }
                } catch (Exception ignored) {
                    return storedRating;
                }
            }
        }

        return "New";
    }

    // ---  GET PRODUCTS BY ARTISAN ID ---

    public List<Product> getProductsByArtisanId(int artisanId) {
        return getProductsByArtisanId(artisanId, false);
    }

    public List<Product> getProductsByArtisanId(int artisanId, boolean archivedOnly) {
        List<Product> productList = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PRODUCT_ARTISAN_ID + " = ?";
        if (archivedOnly) {
            sql += " AND is_deleted = 1";
        } else {
            sql += " AND (is_deleted = 0 OR is_deleted IS NULL)";
        }
        sql += " ORDER BY " + COL_PRODUCT_ID + " DESC";

        Cursor cursor = database.rawQuery(sql, new String[]{String.valueOf(artisanId)});

        try {
            if (cursor.moveToFirst()) {
                do {
                    productList.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }

        return productList;
    }

    // ---  ARTISAN PROFILE DATA ---

    public static class ArtisanProfileData {

        public String shopName;
        public String businessType;
        public String bio;
        public String firstName;
        public String lastName;
        public String phone;
        public String location;
        public String sourcing;
        public String profileImage;

        public ArtisanProfileData(
                String shopName,
                String businessType,
                String bio,
                String firstName,
                String lastName,
                String phone,
                String location,
                String sourcing,
                String profileImage
        ) {
            this.shopName = shopName;
            this.businessType = businessType;
            this.bio = bio;
            this.firstName = firstName;
            this.lastName = lastName;
            this.phone = phone;
            this.location = location;
            this.sourcing = sourcing;
            this.profileImage = profileImage;
        }

        public ArtisanProfileData(
                String shopName,
                String businessType,
                String bio,
                String firstName,
                String lastName,
                String phone,
                String location,
                String sourcing
        ) {
            this(shopName, businessType, bio, firstName, lastName, phone, location, sourcing, null);
        }
    }

    // ---  GET ARTISAN / USER PROFILE BY ID ---

    public ArtisanProfileData getArtisanById(int artisanId) {

        Cursor cursor = database.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_ID + " = ?",
                new String[]{String.valueOf(artisanId)}
        );

        try {
            if (cursor.moveToFirst()) {
                int imgIdx = cursor.getColumnIndex(COLUMN_PROFILE_IMAGE);
                String profileImg = (imgIdx != -1) ? cursor.getString(imgIdx) : null;

                return new ArtisanProfileData(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SHOP_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUSINESS_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BIO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SOURCING)),
                        profileImg
                );
            }

            return null;

        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public String getShopOwnerProfileImage(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            return null;
        }
        String cleanName = customerName.split("·")[0].trim().toLowerCase(Locale.ROOT);
        Cursor cursor = database.rawQuery(
                "SELECT " + COLUMN_PROFILE_IMAGE + " FROM " + TABLE_USERS +
                        " WHERE LOWER(" + COLUMN_EMAIL + ") = ?" +
                        " OR LOWER(" + COLUMN_SHOP_NAME + ") = ?" +
                        " OR LOWER(" + COLUMN_SHOP_NAME + ") LIKE ?" +
                        " OR LOWER(" + COLUMN_FIRST_NAME + ") LIKE ?",
                new String[]{
                        cleanName,
                        cleanName,
                        "%" + cleanName + "%",
                        "%" + cleanName + "%"
                }
        );
        try {
            if (cursor.moveToFirst()) {
                int imgIdx = cursor.getColumnIndex(COLUMN_PROFILE_IMAGE);
                if (imgIdx != -1) {
                    String img = cursor.getString(imgIdx);
                    if (img != null && !img.trim().isEmpty()) {
                        return img.trim();
                    }
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public boolean updateUserProfile(
            int userId,
            String shopName,
            String businessType,
            String bio,
            String phone,
            String location,
            String sourcing,
            String profileImage
    ) {
        ContentValues values = new ContentValues();
        if (shopName != null) values.put(COLUMN_SHOP_NAME, shopName);
        if (businessType != null) values.put(COLUMN_BUSINESS_TYPE, businessType);
        if (bio != null) values.put(COLUMN_BIO, bio);
        if (phone != null) values.put(COLUMN_PHONE, phone);
        if (location != null) values.put(COLUMN_LOCATION, location);
        if (sourcing != null) values.put(COLUMN_SOURCING, sourcing);
        if (profileImage != null) values.put(COLUMN_PROFILE_IMAGE, profileImage);

        int rows = database.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updateUserPassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) return false;
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);
        int rows = database.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    // --- GET ORDERS BY ARTISAN ID WITH SEARCH & FILTER ---

    public List<Order> getOrdersByArtisanId(int artisanId, String searchQuery, String statusFilter) {
        List<Order> orderList = new ArrayList<>();
        List<String> argsList = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT * FROM " + TABLE_ORDERS + " WHERE " + COL_ORDER_ARTISAN_ID + " = ?");
        argsList.add(String.valueOf(artisanId));

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            sql.append(" AND (LOWER(").append(COL_ORDER_CUSTOMER_NAME).append(") LIKE ? OR LOWER(").append(COL_ORDER_DETAILS).append(") LIKE ?)");
            String filter = "%" + searchQuery.trim().toLowerCase(Locale.ROOT) + "%";
            argsList.add(filter);
            argsList.add(filter);
        }

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
            if ("NEW_PENDING".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('NEW', 'PENDING')");
            } else if ("IN_PROGRESS".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('ACCEPTED', 'IN_PROGRESS')");
            } else if ("COMPLETED".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('READY', 'COMPLETED')");
            } else if ("CANCELLED".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") IN ('CANCELLED', 'REJECTED')");
            } else {
                sql.append(" AND UPPER(").append(COL_ORDER_STATUS).append(") = ?");
                argsList.add(statusFilter.trim().toUpperCase(Locale.ROOT));
            }
        }

        sql.append(" ORDER BY ").append(COL_ORDER_ID).append(" DESC");

        Cursor cursor = database.rawQuery(sql.toString(), argsList.toArray(new String[0]));
        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORDER_ID));
                    int artId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORDER_ARTISAN_ID));
                    String customerName = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_CUSTOMER_NAME));
                    String details = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_DETAILS));
                    String timeAgo = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_TIME_AGO));
                    String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_STATUS));

                    Order order = new Order(id, artId, customerName, details, timeAgo, status);
                    orderList.add(order);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return orderList;
    }

    public List<Order> getOrdersByArtisanId(int artisanId) {
        return getOrdersByArtisanId(artisanId, null, null);
    }

    public synchronized void closeDatabase() {
        close();
    }
}
