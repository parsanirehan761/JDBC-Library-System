package com.library.dao.impl;

import com.library.dao.BorrowDAO;
import com.library.database.DatabaseConnection;
import com.library.model.BorrowTransaction;
import com.library.model.DashboardStats;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAOImpl implements BorrowDAO {
    private static final String TRANSACTION_SELECT = """
            SELECT bt.id, bt.member_id, m.full_name, m.email, m.phone, bt.book_id, b.title,
                   bt.issue_date, bt.due_date, bt.return_date, bt.fine_amount, bt.fine_paid,
                   CASE WHEN bt.status = 'RETURNED' THEN 'RETURNED'
                        WHEN bt.due_date < CURRENT_DATE THEN 'OVERDUE' ELSE 'ISSUED' END AS display_status
            FROM borrow_transactions bt
            JOIN members m ON m.id = bt.member_id
            JOIN books b ON b.id = bt.book_id
            """;

    @Override
    public void issue(int memberId, int bookId, LocalDate issueDate, LocalDate dueDate, int borrowingLimit)
            throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement member = connection.prepareStatement(
                        "SELECT status FROM members WHERE id = ? FOR UPDATE")) {
                    member.setInt(1, memberId);
                    try (ResultSet result = member.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Member not found.");
                        }
                        if (!"ACTIVE".equals(result.getString(1))) {
                            throw new SQLException("This member is inactive and cannot borrow books.");
                        }
                    }
                }

                try (PreparedStatement active = connection.prepareStatement(
                        "SELECT COUNT(*) FROM borrow_transactions WHERE member_id = ? AND status = 'ISSUED'")) {
                    active.setInt(1, memberId);
                    try (ResultSet result = active.executeQuery()) {
                        result.next();
                        if (result.getInt(1) >= borrowingLimit) {
                            throw new SQLException("The member has reached the borrowing limit of " + borrowingLimit + ".");
                        }
                    }
                }

                try (PreparedStatement duplicate = connection.prepareStatement(
                        "SELECT COUNT(*) FROM borrow_transactions WHERE member_id = ? AND book_id = ? AND status = 'ISSUED'")) {
                    duplicate.setInt(1, memberId);
                    duplicate.setInt(2, bookId);
                    try (ResultSet result = duplicate.executeQuery()) {
                        result.next();
                        if (result.getInt(1) > 0) {
                            throw new SQLException("This member already has an active loan for this book.");
                        }
                    }
                }

                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE books SET available_quantity = available_quantity - 1 WHERE id = ? AND available_quantity > 0")) {
                    update.setInt(1, bookId);
                    if (update.executeUpdate() != 1) {
                        throw new SQLException("Book not found or no copies are currently available.");
                    }
                }

                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO borrow_transactions (member_id, book_id, issue_date, due_date) VALUES (?, ?, ?, ?)")) {
                    insert.setInt(1, memberId);
                    insert.setInt(2, bookId);
                    insert.setDate(3, Date.valueOf(issueDate));
                    insert.setDate(4, Date.valueOf(dueDate));
                    insert.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public BigDecimal returnBook(long transactionId, LocalDate returnDate) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int bookId;
                LocalDate dueDate;
                try (PreparedStatement select = connection.prepareStatement(
                        "SELECT book_id, due_date, status FROM borrow_transactions WHERE id = ? FOR UPDATE")) {
                    select.setLong(1, transactionId);
                    try (ResultSet result = select.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Transaction not found.");
                        }
                        if (!"ISSUED".equals(result.getString("status"))) {
                            throw new SQLException("This book has already been returned.");
                        }
                        bookId = result.getInt("book_id");
                        dueDate = result.getDate("due_date").toLocalDate();
                    }
                }
                long overdueDays = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(dueDate, returnDate));
                BigDecimal fine = BigDecimal.valueOf(overdueDays).multiply(BigDecimal.valueOf(5));

                try (PreparedStatement updateLoan = connection.prepareStatement(
                        "UPDATE borrow_transactions SET return_date=?, fine_amount=?, status='RETURNED' WHERE id=? AND status='ISSUED'")) {
                    updateLoan.setDate(1, Date.valueOf(returnDate));
                    updateLoan.setBigDecimal(2, fine);
                    updateLoan.setLong(3, transactionId);
                    if (updateLoan.executeUpdate() != 1) {
                        throw new SQLException("The transaction was changed before it could be returned.");
                    }
                }
                try (PreparedStatement updateBook = connection.prepareStatement(
                        "UPDATE books SET available_quantity = available_quantity + 1 WHERE id = ? AND available_quantity < quantity")) {
                    updateBook.setInt(1, bookId);
                    if (updateBook.executeUpdate() != 1) {
                        throw new SQLException("Could not restore the book copy count; return was cancelled.");
                    }
                }
                connection.commit();
                return fine;
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<BorrowTransaction> findTransactions(String search, String status, LocalDate from, LocalDate to)
            throws SQLException {
        StringBuilder sql = new StringBuilder(TRANSACTION_SELECT).append(" WHERE 1=1");
        List<Object> parameters = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND (CAST(bt.id AS CHAR) LIKE ? OR m.full_name LIKE ? OR m.email LIKE ? OR b.title LIKE ?)");
            String pattern = "%" + search.trim() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (status != null && !status.isBlank() && !"All statuses".equals(status)) {
            switch (status) {
                case "OVERDUE" -> sql.append(" AND bt.status = 'ISSUED' AND bt.due_date < CURRENT_DATE");
                case "ISSUED" -> sql.append(" AND bt.status = 'ISSUED' AND bt.due_date >= CURRENT_DATE");
                case "RETURNED" -> sql.append(" AND bt.status = 'RETURNED'");
                default -> throw new IllegalArgumentException("Unknown transaction status.");
            }
        }
        if (from != null) {
            sql.append(" AND bt.issue_date >= ?");
            parameters.add(Date.valueOf(from));
        }
        if (to != null) {
            sql.append(" AND bt.issue_date <= ?");
            parameters.add(Date.valueOf(to));
        }
        sql.append(" ORDER BY bt.issue_date DESC, bt.id DESC");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet result = statement.executeQuery()) {
                List<BorrowTransaction> transactions = new ArrayList<>();
                while (result.next()) {
                    transactions.add(mapTransaction(result));
                }
                return transactions;
            }
        }
    }

    @Override
    public void payFine(long transactionId, String paymentMethod) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal fine;
                boolean paid;
                try (PreparedStatement select = connection.prepareStatement(
                        "SELECT fine_amount, fine_paid FROM borrow_transactions WHERE id = ? FOR UPDATE")) {
                    select.setLong(1, transactionId);
                    try (ResultSet result = select.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Transaction not found.");
                        }
                        fine = result.getBigDecimal("fine_amount");
                        paid = result.getBoolean("fine_paid");
                    }
                }
                if (paid || fine.signum() <= 0) {
                    throw new SQLException("There is no outstanding fine for this transaction.");
                }
                try (PreparedStatement payment = connection.prepareStatement(
                        "INSERT INTO fine_payments (transaction_id, amount, payment_method) VALUES (?, ?, ?)")) {
                    payment.setLong(1, transactionId);
                    payment.setBigDecimal(2, fine);
                    payment.setString(3, paymentMethod);
                    payment.executeUpdate();
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE borrow_transactions SET fine_paid = TRUE WHERE id = ?")) {
                    update.setLong(1, transactionId);
                    update.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public DashboardStats dashboardStats() throws SQLException {
        String sql = """
                SELECT
                  (SELECT COALESCE(SUM(quantity), 0) FROM books) AS total_books,
                  (SELECT COALESCE(SUM(available_quantity), 0) FROM books) AS available_books,
                  (SELECT COALESCE(SUM(quantity - available_quantity), 0) FROM books) AS issued_books,
                  (SELECT COUNT(*) FROM members WHERE status='ACTIVE') AS total_members,
                  (SELECT COUNT(*) FROM borrow_transactions WHERE status='ISSUED' AND due_date < CURRENT_DATE) AS overdue_books,
                  (SELECT COALESCE(SUM(amount), 0) FROM fine_payments) AS fines_collected
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return new DashboardStats(result.getLong("total_books"), result.getLong("available_books"),
                    result.getLong("issued_books"), result.getLong("total_members"),
                    result.getLong("overdue_books"), result.getBigDecimal("fines_collected"));
        }
    }

    @Override
    public List<String[]> recentBooks(int limit) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT title, author, category, DATE_FORMAT(created_at, '%Y-%m-%d') FROM books ORDER BY created_at DESC LIMIT ?")) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                while (result.next()) {
                    rows.add(new String[]{result.getString(1), result.getString(2), result.getString(3), result.getString(4)});
                }
                return rows;
            }
        }
    }

    @Override
    public List<String[]> recentTransactions(int limit) throws SQLException {
        String sql = """
                SELECT m.full_name, b.title,
                       CASE WHEN bt.status='RETURNED' THEN 'RETURNED'
                            WHEN bt.due_date < CURRENT_DATE THEN 'OVERDUE' ELSE 'ISSUED' END AS loan_status,
                       bt.due_date
                FROM borrow_transactions bt
                JOIN members m ON m.id=bt.member_id
                JOIN books b ON b.id=bt.book_id
                ORDER BY bt.issue_date DESC, bt.id DESC
                LIMIT ?
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                while (result.next()) {
                    rows.add(new String[]{result.getString("full_name"), result.getString("title"),
                            result.getString("loan_status"), result.getDate("due_date").toString()});
                }
                return rows;
            }
        }
    }

    @Override
    public List<String[]> mostBorrowedBooks(int limit) throws SQLException {
        String sql = """
                SELECT b.title, b.author, COUNT(bt.id) AS loans
                FROM books b
                LEFT JOIN borrow_transactions bt ON bt.book_id=b.id
                GROUP BY b.id, b.title, b.author
                ORDER BY loans DESC, b.title
                LIMIT ?
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                while (result.next()) {
                    rows.add(new String[]{result.getString("title"), result.getString("author"),
                            result.getString("loans")});
                }
                return rows;
            }
        }
    }

    @Override
    public List<String[]> finePayments(LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT fp.transaction_id, m.full_name, b.title, fp.amount,
                       DATE_FORMAT(fp.payment_date, '%Y-%m-%d %H:%i'), fp.payment_method
                FROM fine_payments fp
                JOIN borrow_transactions bt ON bt.id=fp.transaction_id
                JOIN members m ON m.id=bt.member_id
                JOIN books b ON b.id=bt.book_id
                WHERE 1=1
                """);
        if (from != null) {
            sql.append(" AND fp.payment_date >= ?");
        }
        if (to != null) {
            sql.append(" AND fp.payment_date < DATE_ADD(?, INTERVAL 1 DAY)");
        }
        sql.append(" ORDER BY fp.payment_date DESC");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            if (from != null) {
                statement.setDate(index++, Date.valueOf(from));
            }
            if (to != null) {
                statement.setDate(index, Date.valueOf(to));
            }
            try (ResultSet result = statement.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                while (result.next()) {
                    rows.add(new String[]{result.getString(1), result.getString(2), result.getString(3),
                            result.getBigDecimal(4).toPlainString(), result.getString(5), result.getString(6)});
                }
                return rows;
            }
        }
    }

    @Override
    public List<String[]> monthlyBorrowing(int months) throws SQLException {
        String sql = """
                SELECT DATE_FORMAT(issue_date, '%Y-%m') AS month, COUNT(*) AS borrowed
                FROM borrow_transactions
                WHERE issue_date >= DATE_SUB(CURRENT_DATE, INTERVAL ? MONTH)
                GROUP BY DATE_FORMAT(issue_date, '%Y-%m')
                ORDER BY month
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, months);
            try (ResultSet result = statement.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                while (result.next()) {
                    rows.add(new String[]{result.getString("month"), result.getString("borrowed")});
                }
                return rows;
            }
        }
    }

    private static BorrowTransaction mapTransaction(ResultSet result) throws SQLException {
        Date returned = result.getDate("return_date");
        return new BorrowTransaction(result.getLong("id"), result.getInt("member_id"),
                result.getString("full_name"), result.getString("email"), result.getString("phone"),
                result.getInt("book_id"), result.getString("title"), result.getDate("issue_date").toLocalDate(),
                result.getDate("due_date").toLocalDate(), returned == null ? null : returned.toLocalDate(),
                result.getBigDecimal("fine_amount"), result.getBoolean("fine_paid"), result.getString("display_status"));
    }
}
