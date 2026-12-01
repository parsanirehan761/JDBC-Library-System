package com.library.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationUtilTest {
    @Test
    void acceptsValidMemberContactDetails() {
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("library@example.org"));
        assertDoesNotThrow(() -> ValidationUtil.validatePhone("+1 (555) 123-4567"));
    }

    @Test
    void rejectsInvalidMemberContactDetailsAndBookQuantities() {
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.validateEmail("not-an-email"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.validatePhone("12"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.validateBookQuantities(2, 3));
    }
}
