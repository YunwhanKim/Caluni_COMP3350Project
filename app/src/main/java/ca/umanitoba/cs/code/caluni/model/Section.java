package ca.umanitoba.cs.code.caluni.model;

public class Section implements CalendarItem {

    private Long id;
    private int CRN;
    private String code;
    private Course course;
    private String startDate;
    private String endDate;

    private String daysOfWeek;

    private String startTime;
    private String endTime;
    private Campus campus;
    private Instructor instructor;

    private Semester semester;

    // times, days, and instructor can be null/empty for online or unscheduled sections
    public Section(Long id, int CRN, String code, Course course, String startDate, String endDate, String daysOfWeek,
                   String startTime, String endTime, Instructor instructor, Campus campus, Semester semester) {
        this.id = id;
        this.CRN = CRN;
        this.code = code;
        this.course = course;
        this.startDate = startDate;
        this.endDate = endDate;
        this.daysOfWeek = daysOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.instructor = instructor;
        this.campus = campus;
        this.semester = semester;
    }

    // getters
    @Override
    public Long getId() {
        return id;
    }

    public int getCRN() {
        return CRN;
    }

    public String getCode() {
        return code;
    }

    public Course getCourse() {
        return course;
    }

    public String getDaysOfWeek() {
        return daysOfWeek;
    }

    @Override
    public String getStartDate() {
        return startDate;
    }

    @Override
    public String getEndDate() {
        return endDate;
    }

    @Override
    public String getStartTime() {
        return startTime;
    }

    @Override
    public String getEndTime() {
        return endTime;
    }

    public Campus getCampus() {
        return campus;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public Semester getSemester() {
        return semester;
    }

    // setters
    // for db to assign id's (no validation)
    public void setId(Long id) {
        this.id = id;
    }

}
