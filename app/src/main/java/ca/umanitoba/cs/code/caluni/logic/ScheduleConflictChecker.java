package ca.umanitoba.cs.code.caluni.logic;

import java.time.LocalDate;
import java.time.LocalTime;

import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.utils.StringUtils;

public final class ScheduleConflictChecker {

    private ScheduleConflictChecker() {
    }

    //Checks whether two sections are scheduled at the same time
    public static boolean overlaps(Section a, Section b) {
        return isScheduled(a) && isScheduled(b)
                && datesOverlap(a, b)
                && shareWeekday(a, b)
                && timesOverlap(a, b);
    }

    //returns true if the section has meeting days and a start and end time
    private static boolean isScheduled(Section section) {

        return StringUtils.verifyNotEmpty(section.getDaysOfWeek())
                && StringUtils.verifyNotEmpty(section.getStartTime())
                && StringUtils.verifyNotEmpty(section.getEndTime());
    }

    //returns true if the two sections' date ranges share at least one day
    private static boolean datesOverlap(Section a, Section b) {
        LocalDate aStart = LocalDate.parse(a.getStartDate());
        LocalDate aEnd = LocalDate.parse(a.getEndDate());
        LocalDate bStart = LocalDate.parse(b.getStartDate());
        LocalDate bEnd = LocalDate.parse(b.getEndDate());
        return !aStart.isAfter(bEnd) && !bStart.isAfter(aEnd);
    }

    private static boolean shareWeekday(Section a, Section b) {
        String bDays = b.getDaysOfWeek();
        return a.getDaysOfWeek().chars().anyMatch(day -> bDays.indexOf(day) >= 0);
    }

    private static boolean timesOverlap(Section a, Section b) {
        LocalTime aStart = LocalTime.parse(a.getStartTime());
        LocalTime aEnd = LocalTime.parse(a.getEndTime());
        LocalTime bStart = LocalTime.parse(b.getStartTime());
        LocalTime bEnd = LocalTime.parse(b.getEndTime());
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}