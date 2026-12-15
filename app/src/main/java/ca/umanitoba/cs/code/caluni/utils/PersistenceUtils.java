package ca.umanitoba.cs.code.caluni.utils;

import java.util.List;
import java.util.Objects;

import ca.umanitoba.cs.code.caluni.model.Semester;

public class PersistenceUtils {

    /**
     * Helper function to convert a season code (F, S, or W) into a Season
     *
     * @param code "F", "S", or "W"
     * @return the matching Season
     */
    public static Semester.Season seasonFromCode(String code) {
        return switch (code) {
            case "F" -> Semester.Season.FALL;
            case "S" -> Semester.Season.SUMMER;
            case "W" -> Semester.Season.WINTER;
            default -> Semester.Season.FALL;
        };
    }

    /**
     * Helper function to convert a Season into it's corresponding code (F, S, or W).
     *
     * @param season the Season
     * @return "F", "S", or "W"
     */
    public static String seasonToCode(Semester.Season season) {
        return switch (season) {
            case FALL -> "F";
            case SUMMER -> "S";
            case WINTER -> "W";
        };
    }

    /**
     * Helper method that checks if a list contains any nulls, and throws an error if it does.
     */
    public static void checkListForNulls(List<?> list) {
        for (Object item : list) {
            Objects.requireNonNull(item, "List item cannot be null");
        }
    }

}
