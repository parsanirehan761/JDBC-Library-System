package com.library.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BorrowServiceTest {
    @Test
    void calculatesNoFineOnOrBeforeDueDate() {
        LocalDate due = LocalDate.of(2026, 1, 15);

        assertEquals(BigDecimal.ZERO, BorrowService.calculateFine(due, due));
        assertEquals(BigDecimal.ZERO, BorrowService.calculateFine(due, due.minusDays(2)));
    }

    @Test
    void chargesFiveRupeesForEachOverdueDay() {
        LocalDate due = LocalDate.of(2026, 1, 15);

        assertEquals(new BigDecimal("15"), BorrowService.calculateFine(due, due.plusDays(3)));
    }
}
