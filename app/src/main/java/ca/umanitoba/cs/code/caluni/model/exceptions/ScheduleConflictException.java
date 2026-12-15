package ca.umanitoba.cs.code.caluni.model.exceptions;

public class ScheduleConflictException extends RuntimeException {
    private static final String MESSAGE = "new CRN overlaps with registered CRN ";

    public ScheduleConflictException(int conflictingCrn) {
        super(MESSAGE + conflictingCrn);
    }
}
