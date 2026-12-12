package com.ziyannoorani.inventoryapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ziyannoorani.inventoryapp.auth.PasswordHasher;

/**
 * Account storage: creating users, checking logins, and saving the phone
 * number each user wants low-stock texts sent to.
 *
 * Passwords are never stored as plain text. Each account gets a random salt,
 * and only the PBKDF2 hash of salt + password is saved.
 */
public final class UserRepository {

    /** Returned when a login fails or an account cannot be created. */
    public static final long INVALID_USER_ID = -1L;

    private static final String WHERE_USERNAME =
            DatabaseHelper.COL_USERNAME + " = ? COLLATE NOCASE";
    private static final String WHERE_ID = DatabaseHelper.COL_USER_ID + " = ?";

    private final DatabaseHelper dbHelper;

    public UserRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /** True if an account with this name exists (case-insensitive). */
    public boolean usernameExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COL_USER_ID},
                WHERE_USERNAME, new String[]{username}, null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }

    /**
     * Saves a new account with a salted password hash.
     *
     * @return the new user's id, or {@link #INVALID_USER_ID} if the name is taken
     */
    public long createUser(String username, char[] password) {
        byte[] salt = PasswordHasher.newSalt();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USERNAME, username);
        values.put(DatabaseHelper.COL_PASSWORD_HASH, PasswordHasher.hash(password, salt));
        values.put(DatabaseHelper.COL_PASSWORD_SALT, PasswordHasher.encodeSalt(salt));

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(DatabaseHelper.TABLE_USERS, null, values);
        return id == -1 ? INVALID_USER_ID : id;
    }

    /**
     * Checks a username and password against the users table.
     *
     * @return the user's id when both match, otherwise {@link #INVALID_USER_ID}
     */
    public long authenticate(String username, char[] password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {
                DatabaseHelper.COL_USER_ID,
                DatabaseHelper.COL_PASSWORD_HASH,
                DatabaseHelper.COL_PASSWORD_SALT
        };

        try (Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, columns,
                WHERE_USERNAME, new String[]{username}, null, null, null, "1")) {
            if (!cursor.moveToFirst()) {
                return INVALID_USER_ID;
            }
            String storedHash = cursor.getString(1);
            byte[] salt = PasswordHasher.decodeSalt(cursor.getString(2));
            return PasswordHasher.matches(password, salt, storedHash)
                    ? cursor.getLong(0)
                    : INVALID_USER_ID;
        }
    }

    /** Returns the saved alert phone number, or an empty string if none is set. */
    public String getAlertPhone(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COL_ALERT_PHONE},
                WHERE_ID, new String[]{String.valueOf(userId)}, null, null, null)) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getString(0);
            }
            return "";
        }
    }

    /** Saves the phone number that low-stock texts go to. */
    public boolean setAlertPhone(long userId, String phone) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_ALERT_PHONE, phone);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.update(DatabaseHelper.TABLE_USERS, values,
                WHERE_ID, new String[]{String.valueOf(userId)}) == 1;
    }
}
