package com.ziyannoorani.inventoryapp.auth;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordHasherTest {

    @Test
    public void correctPasswordMatches() {
        byte[] salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("warehouse42".toCharArray(), salt);
        assertTrue(PasswordHasher.matches("warehouse42".toCharArray(), salt, hash));
    }

    @Test
    public void wrongPasswordDoesNotMatch() {
        byte[] salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("warehouse42".toCharArray(), salt);
        assertFalse(PasswordHasher.matches("warehouse43".toCharArray(), salt, hash));
    }

    @Test
    public void samePasswordWithDifferentSaltsGivesDifferentHashes() {
        char[] password = "warehouse42".toCharArray();
        String first = PasswordHasher.hash(password, PasswordHasher.newSalt());
        String second = PasswordHasher.hash(password, PasswordHasher.newSalt());
        assertNotEquals(first, second);
    }

    @Test
    public void saltSurvivesEncodeDecodeRoundTrip() {
        byte[] salt = PasswordHasher.newSalt();
        assertArrayEquals(salt, PasswordHasher.decodeSalt(PasswordHasher.encodeSalt(salt)));
    }

    @Test
    public void wipeClearsEveryCharacter() {
        char[] password = "secret123".toCharArray();
        PasswordHasher.wipe(password);
        for (char c : password) {
            assertEquals('\0', c);
        }
    }
}
