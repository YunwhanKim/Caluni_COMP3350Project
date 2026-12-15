package ca.umanitoba.cs.code.caluni.model.exceptions;

/**
 * Purpose: thrown when registering with a username that already belongs to another user
 */
public class UsernameTakenException extends AuthenticationException {
    private static final String MESSAGE = "Attempted to register with a username that is already taken";

    public UsernameTakenException() {
        super(MESSAGE);
    }

    public UsernameTakenException(String message) {
        super(message);
    }

    public UsernameTakenException(String message, Throwable cause) {
        super(message, cause);
    }
}
