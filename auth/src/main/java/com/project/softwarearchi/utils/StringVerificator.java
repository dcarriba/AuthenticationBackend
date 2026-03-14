package com.project.softwarearchi.utils;

public class StringVerificator {

    // Username: starts with a letter or digit, followed by 0-19 letters/digits/underscores/hyphens (1-20 chars total)
    private static final String USERNAME_REGEX = "^[a-zA-Z0-9][a-zA-Z0-9_-]{0,19}$";

    // Password: min 8 chars, at least one special char
    private static final String PASSWORD_REGEX = "^(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$";

    // Email: standard email format
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";

    public static boolean isValidUsername(String username) {
        if (username == null) return false;
        return username.matches(USERNAME_REGEX);
    }

    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        return password.matches(PASSWORD_REGEX);
    }

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.matches(EMAIL_REGEX);
    }
}
