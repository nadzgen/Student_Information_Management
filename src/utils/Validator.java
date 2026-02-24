package utils;

import java.util.regex.Pattern;

public class Validator {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^\\d{4}-\\d{4}$");

    public static boolean isValidStudentId(String id) {
        if (id == null) return false;
        return STUDENT_ID_PATTERN.matcher(id.trim()).matches();
    }

    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static boolean isValidYear(int year) {
        return year >= 1 && year <= 5;
    }

    public static boolean isValidCode(String code) {
        return isNotEmpty(code) && code.trim().length() <= 20 && !code.contains(",");
    }
}
