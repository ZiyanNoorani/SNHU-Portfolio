package com.ziyannoorani.inventoryapp.auth;

import android.content.Context;
import android.content.SharedPreferences;

import com.ziyannoorani.inventoryapp.data.UserRepository;

/**
 * Remembers who is logged in between app launches, so users do not have to
 * sign in every time they open the app. Logging out clears it.
 */
public final class SessionManager {

    private static final String PREFS_NAME = "session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void start(long userId, String username) {
        prefs.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .apply();
    }

    public boolean isLoggedIn() {
        return getUserId() != UserRepository.INVALID_USER_ID;
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, UserRepository.INVALID_USER_ID);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public void end() {
        prefs.edit().clear().apply();
    }
}
