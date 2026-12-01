package com.library.dao;

import com.library.model.User;

import java.sql.SQLException;

public interface UserDAO {
    User authenticate(String username, String password) throws SQLException;

    void create(String username, String passwordHash, String role) throws SQLException;

    void updatePassword(int userId, String passwordHash) throws SQLException;

    String passwordHash(int userId) throws SQLException;
}
