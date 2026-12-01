package com.library.util;

import com.library.dao.impl.UserDAOImpl;
import com.library.service.AuthService;

import java.io.Console;
import java.util.Arrays;

public final class AdminSetup {
    private AdminSetup() {
    }

    public static void main(String[] args) throws Exception {
        Console console = System.console();
        if (console == null) {
            throw new IllegalStateException("Run AdminSetup from a terminal so the password can be entered without echo.");
        }
        String username = console.readLine("Admin username: ");
        char[] password = console.readPassword("Admin password (10+ characters): ");
        char[] confirmation = console.readPassword("Confirm password: ");
        if (!Arrays.equals(password, confirmation)) {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            throw new IllegalArgumentException("The passwords did not match.");
        }
        try {
            AuthService authService = new AuthService(new UserDAOImpl());
            authService.createInitialAdmin(username, new String(password));
            console.printf("Admin account '%s' created.%n", username);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }
}
