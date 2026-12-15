package ca.umanitoba.cs.code.caluni.model.exceptions;

/**
 * Purpose: thrown when the user's username/password are incorrect on a sign in attempt
 */
public class AuthenticationException extends RuntimeException {
    // for logging (should not be displayed to the user)
    private static final String MESSAGE = "user's username/password was incorrectly entered";

    public AuthenticationException() {
        super(MESSAGE);
    }

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
