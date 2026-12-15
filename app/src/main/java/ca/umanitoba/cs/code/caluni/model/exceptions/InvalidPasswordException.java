package ca.umanitoba.cs.code.caluni.model.exceptions;

/**
 * Purpose: thrown when a new password does not meet the password requirements
 */
public class InvalidPasswordException extends InvalidUserException {
    private static final String MESSAGE = "User entered a password that does not meet the password requirements";

    public InvalidPasswordException() {
        super(MESSAGE);
    }

    public InvalidPasswordException(String message) {
        super(message);
    }

    public InvalidPasswordException(String message, Throwable cause) {
        super(message, cause);
    }
}
