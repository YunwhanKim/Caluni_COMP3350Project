package ca.umanitoba.cs.code.caluni.persistence.datasource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;

/**
 * Data source that opens a file with the complete course list.
 */
public class DataSourceLocal implements DataSource {

    private static final String COURSES_FILENAME = "caluni_section_data.csv";

    // escape chars "\\" required since "|" has a special regex meaning
    private static final String DELIMITER = "\\|";

    private static final int COLNUM_CODE = 0;
    private static final int COLNUM_NUMBER = 1;
    private static final int COLNUM_SECTION = 2;
    private static final int COLNUM_CRN = 3;
    private static final int COLNUM_TITLE = 4;
    private static final int COLNUM_CREDIT_HOURS = 5;
    private static final int COLNUM_CAMPUS = 6;
    private static final int COLNUM_START_DATE = 7;
    private static final int COLNUM_END_DATE = 8;
    private static final int COLNUM_START_TIME = 9;
    private static final int COLNUM_END_TIME = 10;
    private static final int COLNUM_DAYS_OF_WEEK = 11;
    private static final int COLNUM_INSTRUCTOR = 12;
    private static final int COLNUM_SEMESTER = 13;
    private static final int COLNUM_DESCRIPTION = 14;

    @Override
    public DataSourceInitializationPackage getPersistenceItems() {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(COURSES_FILENAME);
        Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8.name());
        scanner.nextLine(); // skip header row

        List<List<String>> rowArrayBuffer = new ArrayList<>();

        while (scanner.hasNextLine()) {
            List<String> row = splitRowString(scanner.nextLine());
            rowArrayBuffer.add(row);
        }
        scanner.close();

        Map<String, Campus> campusMap = new HashMap<>();
        Map<String, Course> courseMap = new HashMap<>();
        Map<String, Instructor> instructorMap = new HashMap<>();
        Map<String, Semester> semesterMap = new HashMap<>();

        // Get unique campuses, courses, instructors, and semesters
        for (List<String> rowArray : rowArrayBuffer) {
            // Campus
            String campusKey = extractCampusMapKey(rowArray);
            campusMap.putIfAbsent(
                    campusKey,
                    new Campus(campusKey)
            );

            // Course
            String courseKey = extractCourseMapKey(rowArray);
            courseMap.putIfAbsent(
                    courseKey,
                    new Course(
                            Integer.parseInt(rowArray.get(COLNUM_NUMBER)),
                            rowArray.get(COLNUM_CODE).toUpperCase(),
                            rowArray.get(COLNUM_TITLE),
                            rowArray.get(COLNUM_DESCRIPTION),
                            Double.parseDouble(rowArray.get(COLNUM_CREDIT_HOURS))
                    )
            );

            // Instructor
            String instructorKey = extractInstructorMapKey(rowArray);
            if (instructorKey != null) {
                instructorMap.putIfAbsent(
                        instructorKey,
                        new Instructor(
                                extractInstructorFirstAndLastNames(instructorKey).get(0),
                                extractInstructorFirstAndLastNames(instructorKey).get(1)
                        )
                );
            }

            // Semester
            String semesterKey = extractSemesterMapKey(rowArray);
            semesterMap.putIfAbsent(
                    semesterKey,
                    new Semester(semesterKey)
            );

        }

        // Build the section list using the maps already created
        List<Section> sectionList = new ArrayList<>();
        for (List<String> rowArray : rowArrayBuffer) {
            Section section = new Section(
                    null,
                    Integer.parseInt(rowArray.get(COLNUM_CRN)),
                    rowArray.get(COLNUM_SECTION),
                    courseMap.get(extractCourseMapKey(rowArray)),
                    rowArray.get(COLNUM_START_DATE),
                    rowArray.get(COLNUM_END_DATE),
                    rowArray.get(COLNUM_DAYS_OF_WEEK),
                    rowArray.get(COLNUM_START_TIME),
                    rowArray.get(COLNUM_END_TIME),
                    instructorMap.get(extractInstructorMapKey(rowArray)),
                    campusMap.get(extractCampusMapKey(rowArray)),
                    semesterMap.get(extractSemesterMapKey(rowArray))
            );
            sectionList.add(section);
        }

        return new DataSourceInitializationPackage(
                new ArrayList<>(campusMap.values()),
                new ArrayList<>(courseMap.values()),
                new ArrayList<>(instructorMap.values()),
                sectionList,
                new ArrayList<>(semesterMap.values())
        );
    }

    private List<String> splitRowString(String row) {
        List<String> result = new ArrayList<>(Arrays.asList(row.split(DELIMITER, -1)));
        for (int i = 0; i < result.size(); i++) {
            String s = result.get(i);
            s = s.strip();
            if (s.isEmpty())
                s = null;
            result.set(i, s);
        }
        return result;
    }

    private String extractCampusMapKey(List<String> row) {
        return row.get(COLNUM_CAMPUS);
    }

    private String extractCourseMapKey(List<String> row) {
        return row.get(COLNUM_CODE) + " " + row.get(COLNUM_NUMBER);
    }

    private String extractInstructorMapKey(List<String> row) {
        String instructor = row.get(COLNUM_INSTRUCTOR);

        if (instructor != null) {
            String firstName = extractInstructorFirstAndLastNames(instructor).get(0);
            String lastName = extractInstructorFirstAndLastNames(instructor).get(1);
            return firstName + (lastName == null ? "" : " " + lastName);
        } else {
            return null;
        }
    }

    private List<String> extractInstructorFirstAndLastNames(String name) {
        String firstName = name.split(" ")[0];
        String lastName = (Arrays.asList(name.split(" ")).size() >= 2 ?
                name.substring(name.indexOf(" ") + 1) : null);
        return List.of(firstName, lastName);
    }

    private String extractSemesterMapKey(List<String> row) {
        return row.get(COLNUM_SEMESTER);
    }

}
