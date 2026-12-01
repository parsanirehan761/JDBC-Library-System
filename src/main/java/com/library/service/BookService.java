package com.library.service;

import com.library.dao.BookDAO;
import com.library.model.Book;
import com.library.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class BookService {
    private final BookDAO bookDAO;

    public BookService(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    public List<Book> search(String search, String category, String availability) throws SQLException {
        return bookDAO.findAll(search, category, availability);
    }

    public List<String> categories() throws SQLException {
        return bookDAO.categories();
    }

    public void save(Book book) throws SQLException {
        ValidationUtil.requireText(book.isbn(), "ISBN");
        ValidationUtil.requireText(book.title(), "Book title");
        ValidationUtil.requireText(book.author(), "Author");
        ValidationUtil.validateBookQuantities(book.quantity(), book.availableQuantity());
        if (book.isbn().length() > 20) {
            throw new IllegalArgumentException("ISBN must be 20 characters or fewer.");
        }
        if (book.publicationYear() != null && (book.publicationYear() < 0 || book.publicationYear() > 2200)) {
            throw new IllegalArgumentException("Publication year is out of range.");
        }
        bookDAO.save(book);
    }

    public void delete(int id) throws SQLException {
        bookDAO.delete(id);
    }
}
