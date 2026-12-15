package ca.umanitoba.cs.code.caluni.model;

import java.util.Arrays;

import ca.umanitoba.cs.code.caluni.utils.StringUtils;

public class Course {
    private static final int COURSE_CODE_PARTS = 2;
    private static final int COURSE_CODE_CHARACTERS = 4;

    private Long id; // null when id has yet to be generated
    private int number;
    private String code;
    private String name;
    private String description;
    private double creditHours;

    // constructor for pulling from db (data from api/previously validated, no need for redundancy)
    public Course(Long id, int number, String code, String name, String description, double creditHours) {
        this.id = id;
        this.number = number;
        this.code = code;
        this.name = name;
        this.description = description;
        this.creditHours = creditHours;
    }

    // constructor for courses fetched from Aurora (trusted data, not saved yet so id stays unassigned (null))
    public Course(int number, String code, String name, String description, double creditHours) {
        this.id = null;
        this.number = number;
        this.code = code;
        this.name = name;
        this.description = description;
        this.creditHours = creditHours;
    }

    // constructor for user created course (requires validation)
    public Course(String courseCode, String name, String description, double creditHours) throws IllegalArgumentException {

        String[] parts = courseCode.trim().split("\\s+");

        validateCourse(parts, name, description, creditHours);

        this.id = null;

        this.code = parts[0];
        try {
            this.number = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid course code");
        }

        this.name = name;
        this.description = description;
        this.creditHours = creditHours;

    }


    // getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCourseCode() {
        return code;
    }

    public int getCourseNumber() {
        return number;
    }

    public String getDescription() {
        return description;
    }

    public double getCreditHours() {
        return creditHours;
    }

    // setters
    // for db to assign id's (no validation)
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * private validation for user facing creation of a course
     *
     * @param courseCodeParts String array containing both parts of course code (ideally): e.g. {"COMP", "1010"}
     * @param name            Name of the course
     * @param description     course description
     * @param creditHours     number of credit hours the course is worth
     * @throws RuntimeException
     */
    private void validateCourse(String[] courseCodeParts, String name, String description, double creditHours) throws RuntimeException {
        // validate course code
        if (courseCodeParts.length != COURSE_CODE_PARTS || courseCodeParts[0].length() != COURSE_CODE_CHARACTERS || courseCodeParts[1].length() != COURSE_CODE_CHARACTERS) {
            throw new RuntimeException();
        }

        // validate strings are not empty
        if (!StringUtils.verifyNotEmpty(Arrays.asList(courseCodeParts)) || !StringUtils.verifyNotEmpty(name) || !StringUtils.verifyNotEmpty(description)) {
            throw new RuntimeException();
        }

    }

    /**
     *
     * @param obj: another instance of an object we are testing equality on
     * @return a boolean representing equality based on course code alone
     */
    @Override
    public boolean equals(Object obj) {
        // other object is an instance of Course AND numbers match AND names match
        return (obj instanceof Course) && (number == ((Course) obj).number) && (name.equals(((Course) obj).name));

    }
}
