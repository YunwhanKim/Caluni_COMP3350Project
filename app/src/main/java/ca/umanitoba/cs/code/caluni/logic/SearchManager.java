package ca.umanitoba.cs.code.caluni.logic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.cs.code.caluni.model.Course;
import me.xdrop.fuzzywuzzy.FuzzySearch;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;
import ca.umanitoba.cs.code.caluni.utils.StringUtils;

/**
 * logic for searching a course
 * <p>
 * Makes use of <a href="https://github.com/xdrop/fuzzywuzzy">...</a> (java implementation of the python fuzzy
 * string matching library of the same name)
 */
public class SearchManager {
    private static final int FUZZY_CUTOFF = 70; // arbitrary, can be modified based off testing
    private static final int LAST_WINTER_MONTH = 4; // April
    private static final int LAST_SUMMER_MONTH = 8; // August

    private final List<Course> courses;

    private SectionPersistence sectionPersistence;

    public SearchManager(SectionPersistence sectionPersistence) {
        this.sectionPersistence = sectionPersistence;
        Semester semester = currentSemester();
        this.courses = coursesInSemester(sectionPersistence, semester);

    }

    // for testing
    public SearchManager(SectionPersistence sectionPersistence, Semester semester) {
        this.courses = coursesInSemester(sectionPersistence, semester);
    }

    /**
     * the semester passed in may not be stored yet (e.g. currentSemester() has no id), so this finds
     * the stored semester with the same year and season and gets its courses (avoids null pointer issues)
     *
     * @return courses offered in the semester, or an empty list if the semester isn't stored
     */
    private List<Course> coursesInSemester(SectionPersistence sectionPersistence, Semester semester) {
        for (Semester storedSemester : sectionPersistence.getAllSemesters()) {
            if (storedSemester.equals(semester)) {
                return sectionPersistence.getCoursesBySemester(storedSemester);
            }
        }
        return new ArrayList<>();
    }

    /**
     * Searches courses by code ("COMP 3350", "comp 3350", "comp", "3350"), then by name if no code
     * matches
     *
     * @param name text entered in the search box
     * @return matching courses, best match first
     */
    public List<Course> searchByName(String name) {
        List<Course> results = new ArrayList<>();

        if (name == null) {
            return results;
        }

        String query = StringUtils.convertToSearchQuery(name);
        if (!StringUtils.verifyNotEmpty(query)) {
            return results;
        }

        // try matching course codes
        for (Course course : courses) {
            if (matchesCode(course, query)) {
                results.add(course);
            }
        }


        // try matching by name, only if no course codes matched
        if (results.isEmpty()) {
            for (Course course : courses) {
                if (matchesName(course, query)) {
                    results.add(course);
                }
            }
        }

        return results;
    }

    private boolean matchesCode(Course course, String query) {
        boolean result;
        String code = course.getCourseCode().toLowerCase();
        String number = String.valueOf(course.getCourseNumber());
        String fullCode = code + number;
        String compactQuery = query.replace(" ", "");

        result = compactQuery.equals(code) || compactQuery.equals(fullCode) || (compactQuery.startsWith(code) && fullCode.startsWith(compactQuery));

        if (compactQuery.codePoints().allMatch(Character::isDigit)) {
            result = compactQuery.endsWith(number);
        }

        return result;
    }

    private boolean matchesName(Course course, String query) {
        String name = StringUtils.convertToSearchQuery(course.getName());

        // partialRatio scores how well the query matches the best lining-up part of the name,
        // so "data mining" scores highly against "introduction to data mining"
        int score = FuzzySearch.partialRatio(query, name);

        return score >= FUZZY_CUTOFF;
    }


    private Semester currentSemester() {

        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();

        Semester.Season season;

        if (month <= LAST_WINTER_MONTH) {
            season = Semester.Season.WINTER;
        } else if (month <= LAST_SUMMER_MONTH) {
            season = Semester.Season.SUMMER;
        } else {
            season = Semester.Season.FALL;
        }

        return this.sectionPersistence.getAllSemesters().stream().filter(semester -> semester.getYear() == today.getYear()
                && semester.getSeason() == season).findFirst().orElse(null);
    }

    public Semester getCurrentSemester() {
        return currentSemester();
    }
}
