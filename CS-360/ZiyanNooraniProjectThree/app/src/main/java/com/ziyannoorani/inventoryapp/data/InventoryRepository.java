package com.ziyannoorani.inventoryapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/**
 * Create, read, update and delete (CRUD) operations for inventory items.
 * Activities call this class instead of writing SQL themselves.
 */
public final class InventoryRepository {

    private static final String WHERE_ID = DatabaseHelper.COL_ITEM_ID + " = ?";

    private final DatabaseHelper dbHelper;

    public InventoryRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    // ---------------------------------------------------------------- Create

    /**
     * Adds a new item.
     *
     * @return the new row id, or -1 if the insert failed (for example, a duplicate name)
     */
    public long addItem(String name, int quantity, int lowStockThreshold) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.insert(DatabaseHelper.TABLE_ITEMS, null,
                toContentValues(name, quantity, lowStockThreshold));
    }

    // ------------------------------------------------------------------ Read

    /** Returns every item, sorted A to Z, for the inventory grid. */
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String orderBy = DatabaseHelper.COL_ITEM_NAME + " COLLATE NOCASE ASC";

        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ITEMS, null,
                null, null, null, null, orderBy)) {
            while (cursor.moveToNext()) {
                items.add(fromCursor(cursor));
            }
        }
        return items;
    }

    /** Returns one item, or null if no row has this id. */
    public InventoryItem getItem(long itemId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ITEMS, null,
                WHERE_ID, idArgs(itemId), null, null, null)) {
            return cursor.moveToFirst() ? fromCursor(cursor) : null;
        }
    }

    /**
     * Checks whether another item already uses this name (case-insensitive).
     *
     * @param excludeItemId id to ignore, so an item can keep its own name when edited
     */
    public boolean isNameTaken(String name, long excludeItemId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COL_ITEM_NAME + " = ? COLLATE NOCASE AND "
                + DatabaseHelper.COL_ITEM_ID + " != ?";
        String[] args = {name, String.valueOf(excludeItemId)};

        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ITEMS,
                new String[]{DatabaseHelper.COL_ITEM_ID},
                selection, args, null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }

    // ---------------------------------------------------------------- Update

    /**
     * Saves every field of an existing item.
     *
     * @return true if exactly one row changed
     */
    public boolean updateItem(InventoryItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(
                item.getName(), item.getQuantity(), item.getLowStockThreshold());
        try {
            return db.update(DatabaseHelper.TABLE_ITEMS, values,
                    WHERE_ID, idArgs(item.getId())) == 1;
        } catch (SQLiteConstraintException e) {
            // Duplicate name or a negative number reached the database.
            return false;
        }
    }

    /** Changes only the count of one item (used by the + and - buttons). */
    public boolean updateQuantity(long itemId, int newQuantity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_ITEM_QUANTITY, Math.max(0, newQuantity));
        return db.update(DatabaseHelper.TABLE_ITEMS, values,
                WHERE_ID, idArgs(itemId)) == 1;
    }

    // ---------------------------------------------------------------- Delete

    /** @return true if the item existed and was removed */
    public boolean deleteItem(long itemId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_ITEMS, WHERE_ID, idArgs(itemId)) == 1;
    }

    // --------------------------------------------------------------- Helpers

    private static ContentValues toContentValues(String name, int quantity, int threshold) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_ITEM_NAME, name);
        values.put(DatabaseHelper.COL_ITEM_QUANTITY, quantity);
        values.put(DatabaseHelper.COL_ITEM_THRESHOLD, threshold);
        return values;
    }

    private static InventoryItem fromCursor(Cursor cursor) {
        return new InventoryItem(
                cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_NAME)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_QUANTITY)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_THRESHOLD)));
    }

    private static String[] idArgs(long id) {
        return new String[]{String.valueOf(id)};
    }
}
