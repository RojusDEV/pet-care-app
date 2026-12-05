package com.example.workprif243rojusb.utils;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Slaptazodziu hash'avimas su BCrypt. Toks pat kodas yra ir desktop programoje,
 * todel abi programos gali tikrinti tuos pacius DB irasus.
 */
public final class PasswordUtils {

    private PasswordUtils() {
    }

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    public static boolean isHashed(String storedPassword) {
        // BCrypt hash visada prasideda "$2a$" ir yra 60 simbolių ilgio
        return storedPassword != null && storedPassword.startsWith("$2a$") && storedPassword.length() == 60;
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) return false;
        if (isHashed(storedPassword)) return BCrypt.checkpw(rawPassword, storedPassword);
        // Senas, dar neuzsifruotas slaptazodis - po sekmingo prisijungimo ji perrasom hash'u
        return storedPassword.equals(rawPassword);
    }
}
