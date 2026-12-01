package com.library.util;

import com.library.database.DatabaseConnection;

import java.io.Console;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.Arrays;

public final class ResetAdminPassword {
    private ResetAdminPassword() {
    }

    public static void main(String[] args) throws SQLException {
        Console console = System.console();
        String username;
        String password;
        String confirmation;

        if (console != null) {
            username = console.readLine("Admin username: ");
            char[] passwordChars = console.readPassword("New admin password (10+ characters): ");
            char[] confirmationChars = console.readPassword("Confirm password: ");
            password = new String(passwordChars);
            confirmation = new String(confirmationChars);
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(confirmationChars, '\0');
        } else {
            try (Scanner scanner = new Scanner(System.in)) {
                System.out.print("Admin username: ");
                username = scanner.nextLine();
                System.out.print("New admin password (10+ characters): ");
                password = scanner.nextLine();
                System.out.print("Confirm password: ");
                confirmation = scanner.nextLine();
            }
        }

        ValidationUtil.requireText(username, "Username");
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("The passwords did not match.");
        }

        String passwordHash = PasswordUtil.hash(password);
        String sql = "UPDATE users SET password_hash = ? WHERE username = ? AND role = 'ADMIN'";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setString(2, username.trim());

            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException(
                        "No administrator account exists with username '" + username.trim() + "'.");
            }
        }

        if (console != null) {
            console.printf("Password reset for administrator '%s'.%n", username.trim());
        } else {
            System.out.printf("Password reset for administrator '%s'.%n", username.trim());
        }
    }
}
