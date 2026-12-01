package com.library.dao;

import com.library.model.BorrowTransaction;
import com.library.model.DashboardStats;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface BorrowDAO {
    void issue(int memberId, int bookId, LocalDate issueDate, LocalDate dueDate, int borrowingLimit) throws SQLException;

    BigDecimal returnBook(long transactionId, LocalDate returnDate) throws SQLException;

    List<BorrowTransaction> findTransactions(String search, String status, LocalDate from, LocalDate to) throws SQLException;

    void payFine(long transactionId, String paymentMethod) throws SQLException;

    DashboardStats dashboardStats() throws SQLException;

    List<String[]> recentBooks(int limit) throws SQLException;

    List<String[]> recentTransactions(int limit) throws SQLException;

    List<String[]> mostBorrowedBooks(int limit) throws SQLException;

    List<String[]> finePayments(LocalDate from, LocalDate to) throws SQLException;

    List<String[]> monthlyBorrowing(int months) throws SQLException;
}
