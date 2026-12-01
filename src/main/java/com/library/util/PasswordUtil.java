package com.library.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hash(String password) {
        if (password == null || password.length() < 10) {
            throw new IllegalArgumentException("Password must contain at least 10 characters.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean matches(String password, String hash) {
        return password != null && hash != null && BCrypt.checkpw(password, hash);
    }
}
