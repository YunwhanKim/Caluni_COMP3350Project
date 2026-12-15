package ca.umanitoba.cs.code.caluni.model.exceptions;

/**
 * Purpose: thrown when a user is created with a field that is empty/incorrectly formatted
 */
public class InvalidUserException extends AuthenticationException {
    private static final String MESSAGE = "Attempted to create a user, but at least one field was empty/incorrectly formatted";

    public InvalidUserException() {
        super(MESSAGE);
    }

    public InvalidUserException(String message) {
        super(message);
    }

    public InvalidUserException(String message, Throwable cause) {
        super(message, cause);
    }
}
