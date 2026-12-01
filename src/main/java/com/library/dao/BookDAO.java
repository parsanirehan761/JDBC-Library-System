package com.library.dao;

import com.library.model.Book;

import java.sql.SQLException;
import java.util.List;

public interface BookDAO {
    List<Book> findAll(String search, String category, String availability) throws SQLException;

    List<String> categories() throws SQLException;

    void save(Book book) throws SQLException;

    void delete(int id) throws SQLException;
}
