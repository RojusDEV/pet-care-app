package com.example.workprif243rojusb.utils;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtils {

    private PasswordUtils() {
    }

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    public static boolean isHashed(String storedPassword) {
        return storedPassword != null && storedPassword.startsWith("$2a$") && storedPassword.length() == 60;
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) return false;
        if (isHashed(storedPassword)) {
            return BCrypt.checkpw(rawPassword, storedPassword);
        }
        return storedPassword.equals(rawPassword);
    }
}
