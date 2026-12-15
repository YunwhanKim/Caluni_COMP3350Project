package ca.umanitoba.cs.code.caluni.utils;

import java.util.List;
import java.util.regex.Pattern;

public class StringUtils {
    public static final int MIN_PASSWORD_LENGTH = 8;

    // no whitespace, exactly one @, and at least one . in the domain
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    /**
     *
     * @param s:
     * @return true if the string is not null and contains non-whitespace characters
     */
    public static boolean verifyNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    /**
     *
     * @param list: list of strings
     * @return true if every string in the list is not null and contains non-whitespace characters
     */
    public static boolean verifyNotEmpty(List<String> list) {

        boolean valid = true;
        for (String s : list) {
            valid = verifyNotEmpty(s);
            if (!valid) {
                break;
            }
        }
        return valid;
    }

    /**
     *
     * @param password: password being checked
     * @return true if the password is not empty and at least MIN_PASSWORD_LENGTH characters long
     */
    public static boolean validatePassword(String password) {
        boolean valid = verifyNotEmpty(password);
        if (valid) {
            valid = password.length() >= MIN_PASSWORD_LENGTH;
        }

        return valid;
    }

    /**
     * only checks the general form (something@domain.tld), not whether the address exists
     *
     * @param email: email address being checked
     * @return true if the email is not null and matches the form of an email address
     */
    public static boolean validateEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Converts a string into the format of a search query
     *
     * @param s a string
     * @return the input string, but set to lowercase and any instance of whitespace is replaced with exactly one " " character
     */
    public static String convertToSearchQuery(String s) {
        return s.toLowerCase().replaceAll("\\s+", " ").trim();
    }
}
