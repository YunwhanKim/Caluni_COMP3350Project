package ca.umanitoba.cs.code.caluni.model.exceptions;

//will occur when the user adds a crn which is already
//on the calendar
public class AlreadyRegisteredException extends RuntimeException {
    private static final String MESSAGE = "user already registered for this CRN";

    public AlreadyRegisteredException() {
        super(MESSAGE);
    }
}