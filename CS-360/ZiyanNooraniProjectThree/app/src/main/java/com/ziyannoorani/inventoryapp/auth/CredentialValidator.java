package com.ziyannoorani.inventoryapp.auth;

import java.util.regex.Pattern;

/**
 * Rules for new usernames and passwords. Kept free of Android classes so the
 * rules can be unit tested on the JVM.
 */
public final class CredentialValidator {

    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 30;
    public static final int MIN_PASSWORD_LENGTH = 8;

    // Letters, digits, dot, dash and underscore only.
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]+$");

    /** Possible outcomes of a validation check. */
    public enum Result {
        OK,
        USERNAME_EMPTY,
        USERNAME_LENGTH,
        USERNAME_CHARACTERS,
        PASSWORD_EMPTY,
        PASSWORD_TOO_SHORT
    }

    private CredentialValidator() {
        // Static helpers only.
    }

    /** Validates a username for a brand-new account. */
    public static Result checkNewUsername(String username) {
        if (username == null || username.isEmpty()) {
            return Result.USERNAME_EMPTY;
        }
        if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH) {
            return Result.USERNAME_LENGTH;
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return Result.USERNAME_CHARACTERS;
        }
        return Result.OK;
    }

    /** Validates a password for a brand-new account. */
    public static Result checkNewPassword(char[] password) {
        if (password == null || password.length == 0) {
            return Result.PASSWORD_EMPTY;
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Result.PASSWORD_TOO_SHORT;
        }
        return Result.OK;
    }
}
