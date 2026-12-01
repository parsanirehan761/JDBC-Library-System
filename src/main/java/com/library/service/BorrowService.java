package com.library.service;

import com.library.dao.BorrowDAO;
import com.library.model.BorrowTransaction;
import com.library.model.DashboardStats;
import com.library.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BorrowService {
    private static final int BORROWING_PERIOD_DAYS = 14;
    private static final BigDecimal DAILY_FINE = BigDecimal.valueOf(5);
    private final BorrowDAO borrowDAO;
    private final int borrowingLimit;

    public BorrowService(BorrowDAO borrowDAO) {
        this.borrowDAO = borrowDAO;
        this.borrowingLimit = readBorrowingLimit();
    }

    public void issue(int memberId, int bookId, LocalDate issueDate) throws SQLException {
        if (memberId <= 0 || bookId <= 0) {
            throw new IllegalArgumentException("Select a valid member and book.");
        }
        if (issueDate == null || issueDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Issue date must be today or earlier.");
        }
        borrowDAO.issue(memberId, bookId, issueDate, issueDate.plusDays(BORROWING_PERIOD_DAYS), borrowingLimit);
    }

    public BigDecimal returnBook(long transactionId, LocalDate returnDate) throws SQLException {
        if (transactionId <= 0 || returnDate == null || returnDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Select a valid transaction and return date.");
        }
        return borrowDAO.returnBook(transactionId, returnDate);
    }

    public List<BorrowTransaction> transactions(String search, String status, LocalDate from, LocalDate to)
            throws SQLException {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Start date must not be after end date.");
        }
        return borrowDAO.findTransactions(search, status, from, to);
    }

    public void payFine(long transactionId, String method) throws SQLException {
        ValidationUtil.requireText(method, "Payment method");
        borrowDAO.payFine(transactionId, method.trim());
    }

    public DashboardStats dashboardStats() throws SQLException {
        return borrowDAO.dashboardStats();
    }

    public List<String[]> recentBooks(int limit) throws SQLException {
        return borrowDAO.recentBooks(limit);
    }

    public List<String[]> recentTransactions(int limit) throws SQLException {
        return borrowDAO.recentTransactions(limit);
    }

    public List<String[]> mostBorrowedBooks(int limit) throws SQLException {
        return borrowDAO.mostBorrowedBooks(limit);
    }

    public List<String[]> finePayments(LocalDate from, LocalDate to) throws SQLException {
        return borrowDAO.finePayments(from, to);
    }

    public List<String[]> monthlyBorrowing(int months) throws SQLException {
        return borrowDAO.monthlyBorrowing(months);
    }

    public static BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long days = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(dueDate, returnDate));
        return BigDecimal.valueOf(days).multiply(DAILY_FINE);
    }

    private static int readBorrowingLimit() {
        String configured = System.getenv("LIBRARY_BORROW_LIMIT");
        if (configured == null || configured.isBlank()) {
            return 5;
        }
        try {
            int limit = Integer.parseInt(configured);
            if (limit < 1) {
                throw new IllegalArgumentException("LIBRARY_BORROW_LIMIT must be positive.");
            }
            return limit;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("LIBRARY_BORROW_LIMIT must be a whole number.", exception);
        }
    }
}
