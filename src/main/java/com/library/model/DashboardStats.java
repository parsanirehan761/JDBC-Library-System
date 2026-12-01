package com.library.model;

import java.math.BigDecimal;

public record DashboardStats(long totalBooks, long availableBooks, long issuedBooks, long totalMembers,
                             long overdueBooks, BigDecimal finesCollected) {
}
