package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BorrowTransaction(long id, int memberId, String memberName, String memberEmail, String memberPhone,
                                int bookId, String bookTitle, LocalDate issueDate, LocalDate dueDate,
                                LocalDate returnDate, BigDecimal fineAmount, boolean finePaid, String status) {
}
