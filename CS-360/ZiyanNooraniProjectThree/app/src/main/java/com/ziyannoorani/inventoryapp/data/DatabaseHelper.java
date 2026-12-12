package com.ziyannoorani.inventoryapp.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates and upgrades the app's SQLite database.
 *
 * The database file lives in the app's private storage, so data stays on the
 * device after the app closes. It holds two tables:
 *   users - one row per account (login name, salted password hash, alert phone)
 *   items - the shared warehouse inventory shown in the grid
 *
 * Only the schema is created here. Both tables start empty so users can
 * populate them from the app (the "database shell").
 */
public final class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 1;

    // ---- users table ----
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "_id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD_HASH = "password_hash";
    public static final String COL_PASSWORD_SALT = "password_salt";
    public static final String COL_ALERT_PHONE = "alert_phone";

    // ---- items table ----
    public static final String TABLE_ITEMS = "items";
    public static final String COL_ITEM_ID = "_id";
    public static final String COL_ITEM_NAME = "name";
    public static final String COL_ITEM_QUANTITY = "quantity";
    public static final String COL_ITEM_THRESHOLD = "low_stock_threshold";

    // COLLATE NOCASE makes "Bolts" and "bolts" count as the same name.
    private static final String SQL_CREATE_USERS =
            "CREATE TABLE " + TABLE_USERS + " ("
                    + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_USERNAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + COL_PASSWORD_HASH + " TEXT NOT NULL, "
                    + COL_PASSWORD_SALT + " TEXT NOT NULL, "
                    + COL_ALERT_PHONE + " TEXT)";

    // CHECK constraints stop negative counts even if a bug slips past the UI.
    private static final String SQL_CREATE_ITEMS =
            "CREATE TABLE " + TABLE_ITEMS + " ("
                    + COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_ITEM_NAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + COL_ITEM_QUANTITY + " INTEGER NOT NULL DEFAULT 0 CHECK ("
                    + COL_ITEM_QUANTITY + " >= 0), "
                    + COL_ITEM_THRESHOLD + " INTEGER NOT NULL DEFAULT 0 CHECK ("
                    + COL_ITEM_THRESHOLD + " >= 0))";

    private static DatabaseHelper instance;

    /**
     * Returns the single shared helper. One instance per process avoids
     * "database is locked" errors from competing connections.
     */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            // Application context prevents leaking an Activity.
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_USERS);
        db.execSQL(SQL_CREATE_ITEMS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the first release, so there is nothing to migrate yet.
        // Future schema changes should use ALTER TABLE here so user data survives.
    }
}
