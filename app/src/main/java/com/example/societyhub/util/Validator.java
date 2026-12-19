package com.example.societyhub.util;

import java.util.regex.Pattern;

/** Pure-Java input validation (no Android classes, so it is unit-testable on the JVM). */
public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private Validator() {}

    public static boolean isEmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    /** At least 6 chars with one letter and one digit. */
    public static boolean isStrongPassword(String s) {
        return s != null && s.length() >= 6 && s.matches(".*\\d.*") && s.matches(".*[A-Za-z].*");
    }

    public static boolean isStudentId(String s) {
        return s != null && s.matches("[A-Za-z0-9-]{4,15}");
    }

    public static boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
