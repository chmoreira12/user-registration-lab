package com.chmoreira.userservice.security;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class Credentials {
    private Credentials() {}

    public static String email(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }

    public static void checkPassword(String password) {
        // O limite do BCrypt é medido em bytes, inclusive para caracteres acentuados.
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new PasswordTooLongException();
        }
    }

    public static class PasswordTooLongException extends RuntimeException {}
}
