package ca.umanitoba.cs.code.caluni.model.exceptions;

/**
 * Purpose: thrown when a user's email is not properly formatted
 */
public class InvalidEmailException extends InvalidUserException {
    private static final String MESSAGE = "User entered an email that was not properly formatted";

    public InvalidEmailException() {
        super(MESSAGE);
    }

    public InvalidEmailException(String message) {
        super(message);
    }

    public InvalidEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
