package com.library.dao.impl;

import com.library.dao.BookDAO;
import com.library.database.DatabaseConnection;
import com.library.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BookDAOImpl implements BookDAO {
    private static final String COLUMNS = "id, isbn, title, author, publisher, category, publication_year, "
            + "quantity, available_quantity, shelf_number, created_at";

    @Override
    public List<Book> findAll(String search, String category, String availability) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT ").append(COLUMNS).append(" FROM books WHERE 1=1");
        List<Object> parameters = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND (title LIKE ? OR author LIKE ? OR isbn LIKE ?)");
            String pattern = "%" + search.trim() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (category != null && !category.isBlank() && !"All categories".equals(category)) {
            sql.append(" AND category = ?");
            parameters.add(category);
        }
        if ("Available".equals(availability)) {
            sql.append(" AND available_quantity > 0");
        } else if ("Unavailable".equals(availability)) {
            sql.append(" AND available_quantity = 0");
        }
        sql.append(" ORDER BY title");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bind(statement, parameters);
            try (ResultSet result = statement.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (result.next()) {
                    books.add(map(result));
                }
                return books;
            }
        }
    }

    @Override
    public List<String> categories() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT DISTINCT category FROM books WHERE category IS NOT NULL AND category <> '' ORDER BY category");
             ResultSet result = statement.executeQuery()) {
            List<String> categories = new ArrayList<>();
            while (result.next()) {
                categories.add(result.getString(1));
            }
            return categories;
        }
    }

    @Override
    public void save(Book book) throws SQLException {
        if (book.id() == 0) {
            String sql = "INSERT INTO books (isbn, title, author, publisher, category, publication_year, quantity, "
                    + "available_quantity, shelf_number) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                bindBook(statement, book, 0);
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE books SET isbn=?, title=?, author=?, publisher=?, category=?, publication_year=?, "
                    + "quantity=?, available_quantity=?, shelf_number=? WHERE id=?";
            try (Connection connection = DatabaseConnection.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    int checkedOut;
                    try (PreparedStatement current = connection.prepareStatement(
                            "SELECT quantity, available_quantity FROM books WHERE id = ? FOR UPDATE")) {
                        current.setInt(1, book.id());
                        try (ResultSet result = current.executeQuery()) {
                            if (!result.next()) {
                                throw new SQLException("Book not found.");
                            }
                            checkedOut = result.getInt("quantity") - result.getInt("available_quantity");
                        }
                    }
                    if (book.quantity() < checkedOut) {
                        throw new SQLException("Total copies cannot be less than the number currently borrowed (" + checkedOut + ").");
                    }
                    Book updated = new Book(book.id(), book.isbn(), book.title(), book.author(), book.publisher(),
                            book.category(), book.publicationYear(), book.quantity(), book.quantity() - checkedOut,
                            book.shelfNumber(), book.createdAt());
                    try (PreparedStatement statement = connection.prepareStatement(sql)) {
                        bindBook(statement, updated, 0);
                        statement.setInt(10, book.id());
                        statement.executeUpdate();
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
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM books WHERE id = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Book not found.");
            }
        }
    }

    private static void bindBook(PreparedStatement statement, Book book, int offset) throws SQLException {
        statement.setString(1 + offset, book.isbn());
        statement.setString(2 + offset, book.title());
        statement.setString(3 + offset, book.author());
        statement.setString(4 + offset, book.publisher());
        statement.setString(5 + offset, book.category());
        if (book.publicationYear() == null) {
            statement.setNull(6 + offset, Types.SMALLINT);
        } else {
            statement.setInt(6 + offset, book.publicationYear());
        }
        statement.setInt(7 + offset, book.quantity());
        statement.setInt(8 + offset, book.availableQuantity());
        statement.setString(9 + offset, book.shelfNumber());
    }

    private static void bind(PreparedStatement statement, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            statement.setObject(i + 1, values.get(i));
        }
    }

    private static Book map(ResultSet result) throws SQLException {
        int year = result.getInt("publication_year");
        Integer nullableYear = result.wasNull() ? null : year;
        return new Book(result.getInt("id"), result.getString("isbn"), result.getString("title"),
                result.getString("author"), result.getString("publisher"), result.getString("category"),
                nullableYear, result.getInt("quantity"), result.getInt("available_quantity"),
                result.getString("shelf_number"), result.getTimestamp("created_at").toLocalDateTime());
    }
}
