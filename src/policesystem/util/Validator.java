package policesystem.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import policesystem.exception.ValidationException;

/**
 * Static helper methods that validate user input. Each method throws a
 * {@link ValidationException} when the input is not acceptable.
 */
public class Validator {

    /** Utility class: no objects needed. */
    private Validator() {
    }

    /**
     * Checks that a text value is not null or blank.
     *
     * @param value     the text to check
     * @param fieldName the field name used in the error message
     * @throws ValidationException if the text is empty
     */
    public static void requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " must not be empty.");
        }
    }

    /**
     * Checks that a text is a valid date written as yyyy-MM-dd.
     *
     * @param value     the text to check
     * @param fieldName the field name used in the error message
     * @throws ValidationException if the date is missing or malformed
     */
    public static void requireDate(String value, String fieldName) throws ValidationException {
        requireText(value, fieldName);
        try {
            LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldName + " must be a valid date in the form yyyy-MM-dd.");
        }
    }

    /**
     * Checks that a password has at least four characters.
     *
     * @param password the password to check
     * @throws ValidationException if the password is too short
     */
    public static void requirePassword(String password) throws ValidationException {
        if (password == null || password.length() < 4) {
            throw new ValidationException("Password must be at least 4 characters long.");
        }
    }
}
