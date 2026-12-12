package com.ziyannoorani.inventoryapp.auth;

import static org.junit.Assert.assertEquals;

import com.ziyannoorani.inventoryapp.auth.CredentialValidator.Result;

import org.junit.Test;

public class CredentialValidatorTest {

    @Test
    public void acceptsNormalUsername() {
        assertEquals(Result.OK, CredentialValidator.checkNewUsername("ziyan.n"));
    }

    @Test
    public void rejectsEmptyUsername() {
        assertEquals(Result.USERNAME_EMPTY, CredentialValidator.checkNewUsername(""));
    }

    @Test
    public void rejectsShortAndLongUsernames() {
        assertEquals(Result.USERNAME_LENGTH, CredentialValidator.checkNewUsername("ab"));
        assertEquals(Result.USERNAME_LENGTH,
                CredentialValidator.checkNewUsername("a".repeat(CredentialValidator.MAX_USERNAME_LENGTH + 1)));
    }

    @Test
    public void rejectsSpacesAndSymbols() {
        assertEquals(Result.USERNAME_CHARACTERS, CredentialValidator.checkNewUsername("john smith"));
        assertEquals(Result.USERNAME_CHARACTERS, CredentialValidator.checkNewUsername("drop;table"));
    }

    @Test
    public void enforcesMinimumPasswordLength() {
        assertEquals(Result.PASSWORD_EMPTY, CredentialValidator.checkNewPassword(new char[0]));
        assertEquals(Result.PASSWORD_TOO_SHORT, CredentialValidator.checkNewPassword("1234567".toCharArray()));
        assertEquals(Result.OK, CredentialValidator.checkNewPassword("12345678".toCharArray()));
    }
}
