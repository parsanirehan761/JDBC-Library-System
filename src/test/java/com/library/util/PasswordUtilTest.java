package com.library.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {
    @Test
    void hashesAndVerifiesWithoutRetainingPlainText() {
        String hash = PasswordUtil.hash("correct-horse-battery");

        assertTrue(hash.startsWith("$2"));
        assertTrue(PasswordUtil.matches("correct-horse-battery", hash));
        assertFalse(PasswordUtil.matches("incorrect-password", hash));
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash("short"));
    }
}
