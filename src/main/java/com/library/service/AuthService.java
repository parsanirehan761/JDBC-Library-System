package com.library.service;

import com.library.dao.UserDAO;
import com.library.model.User;
import com.library.util.PasswordUtil;
import com.library.util.ValidationUtil;

import java.sql.SQLException;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, String password) throws SQLException {
        ValidationUtil.requireText(username, "Username");
        ValidationUtil.requireText(password, "Password");
        return userDAO.authenticate(username.trim(), password);
    }

    public void createInitialAdmin(String username, String password) throws SQLException {
        ValidationUtil.requireText(username, "Username");
        validateUsername(username);
        userDAO.create(username.trim(), PasswordUtil.hash(password), "ADMIN");
    }

    public void createLibrarian(User administrator, String username, String password) throws SQLException {
        if (administrator == null || !"ADMIN".equals(administrator.role())) {
            throw new IllegalArgumentException("Only an administrator can create librarian accounts.");
        }
        ValidationUtil.requireText(username, "Username");
        validateUsername(username);
        userDAO.create(username.trim(), PasswordUtil.hash(password), "LIBRARIAN");
    }

    public void changePassword(User user, String currentPassword, String newPassword) throws SQLException {
        String oldHash = userDAO.passwordHash(user.id());
        if (!PasswordUtil.matches(currentPassword, oldHash)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        userDAO.updatePassword(user.id(), PasswordUtil.hash(newPassword));
    }

    private static void validateUsername(String username) {
        if (username.trim().length() > 80) {
            throw new IllegalArgumentException("Username must be 80 characters or fewer.");
        }
    }
}
