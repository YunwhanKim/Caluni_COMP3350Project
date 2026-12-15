package ca.umanitoba.cs.code.caluni.persistence.section;

import static ca.umanitoba.cs.code.caluni.utils.PersistenceUtils.seasonFromCode;
import static ca.umanitoba.cs.code.caluni.utils.PersistenceUtils.seasonToCode;

import androidx.annotation.Nullable;
import androidx.sqlite.SQLite;
import androidx.sqlite.SQLiteConnection;
import androidx.sqlite.SQLiteDriver;
import androidx.sqlite.SQLiteStatement;
import androidx.sqlite.driver.bundled.BundledSQLiteDriver;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.DatabaseContract;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSource;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;

public class SectionPersistenceSQL implements SectionPersistence {

    private final String dBFilepath;
    private final SQLiteDriver driver;

    /*
        These are constant substrings used to build a query. Every method that selects from the
        database uses these strings so that queries are uniform and the relative position of each
        column is the same.
     */
    private static final String CAMPUS_QUERY_COLUMNS = "ca.id, ca.code, ca.name ";
    private static final String COURSE_QUERY_COLUMNS = "co.id, co.code, co.number, co.name, co.description, co.credit_hours ";
    private static final String INSTRUCTOR_QUERY_COLUMNS = "i.id, i.first_name, i.last_name ";
    private static final String SEMESTER_QUERY_COLUMNS = "sem.id, sem.year, sem.season ";
    private static final String SECTION_QUERY_COLUMNS = "s.id, s.crn, s.code, s.start_date, s.end_date, s.days_of_week, s.start_time, s.end_time ";
    private static final String SECTION_FULL_QUERY =
            "SELECT " +
                    CAMPUS_QUERY_COLUMNS + "," + COURSE_QUERY_COLUMNS + "," +
                    INSTRUCTOR_QUERY_COLUMNS + "," + SEMESTER_QUERY_COLUMNS + "," +
                    SECTION_QUERY_COLUMNS +
                    "FROM Section s " +
                    "INNER JOIN Course co ON s.course_id = co.id " +
                    "INNER JOIN Semester sem ON s.semester_id = sem.id " +
                    "LEFT JOIN Campus ca ON s.campus_id = ca.id " +
                    "LEFT JOIN Instructor i ON s.instructor_id = i.id ";

    /**
     * Constructor for normal use. Use this one.
     *
     * @param dbFilepath the database file path
     */
    public SectionPersistenceSQL(String dbFilepath) {
        Objects.requireNonNull(dbFilepath, "DB filepath cannot be null");
        this.dBFilepath = dbFilepath;
        driver = new BundledSQLiteDriver();
    }

    /**
     * Constructor FOR TESTING USE ONLY that allows for dependency injection of the SQLite driver.
     * Not needed in normal code but useful for testing with a mock SQL driver.
     *
     * @param dbFilepath the database file path
     * @param driver     the SQLite driver
     */
    public SectionPersistenceSQL(String dbFilepath, SQLiteDriver driver) {
        this.dBFilepath = dbFilepath;
        this.driver = driver;
    }

    @Override
    public void initialize(DataSource dataSource) {
        Objects.requireNonNull(dataSource, "Data source cannot be null");

        try (SQLiteConnection conn = driver.open(dBFilepath)) {

            /*
                user_version is a built-in pragma that is 0 in a fresh SQLite database. We set it
                to 1 once we've finished populating it to mark it as initialized.
             */
            long userVersion;
            try (SQLiteStatement statement = conn.prepare("PRAGMA user_version")) {
                statement.step();
                userVersion = statement.getLong(0);
            }
            if (userVersion > 0) return;

            DataSourceInitializationPackage data = dataSource.getPersistenceItems();

            SQLite.execSQL(conn, "BEGIN IMMEDIATE TRANSACTION");

            SQLite.execSQL(conn, DatabaseContract.CampusSchema.SQL_INIT_TABLE);
            SQLite.execSQL(conn, DatabaseContract.CourseSchema.SQL_INIT_TABLE);
            SQLite.execSQL(conn, DatabaseContract.InstructorSchema.SQL_INIT_TABLE);
            SQLite.execSQL(conn, DatabaseContract.SectionSchema.SQL_INIT_TABLE);
            SQLite.execSQL(conn, DatabaseContract.SemesterSchema.SQL_INIT_TABLE);

            for (Campus c : data.campusList()) insertCampus(conn, c);
            for (Course c : data.courseList()) insertCourse(conn, c);
            for (Instructor i : data.instructorList()) insertInstructor(conn, i);
            for (Semester s : data.semesterList()) insertSemester(conn, s);
            for (Section s : data.sectionList()) insertSection(conn, s);

            SQLite.execSQL(conn, "PRAGMA user_version = 1");
            SQLite.execSQL(conn, "COMMIT TRANSACTION");
        }
    }

    @Override
    public List<Campus> getAllCampuses() {
        String query = "SELECT " + CAMPUS_QUERY_COLUMNS + "FROM Campus ca";

        List<Campus> result = new ArrayList<>();
        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            while (statement.step()) {
                result.add(selectCampus(statement, 0));
            }
        }

        return result;
    }

    @Override
    public List<Course> getAllCourses() {
        String query = "SELECT " +
                COURSE_QUERY_COLUMNS +
                "FROM Course co";

        List<Course> result = new ArrayList<>();
        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            while (statement.step()) {
                result.add(selectCourse(statement, 0));
            }
        }

        return result;
    }

    @Override
    public List<Instructor> getAllInstructors() {
        String query = "SELECT " +
                INSTRUCTOR_QUERY_COLUMNS +
                "FROM Instructor i";

        List<Instructor> result = new ArrayList<>();
        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            while (statement.step()) {
                result.add(selectInstructor(statement, 0));
            }
        }

        return result;
    }

    @Override
    public List<Section> getAllSections() {
        String query = SECTION_FULL_QUERY;

        List<Section> result = new ArrayList<>();
        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            while (statement.step()) {
                result.add(selectPopulatedSection(statement));
            }
        }

        return result;
    }

    @Override
    public List<Semester> getAllSemesters() {
        String query = "SELECT " +
                SEMESTER_QUERY_COLUMNS +
                "FROM Semester sem";

        List<Semester> result = new ArrayList<>();
        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            while (statement.step()) {
                result.add(selectSemester(statement, 0));
            }
        }
        return result;
    }

    @Override
    public List<Course> getCoursesBySemester(Semester semester) {
        Objects.requireNonNull(semester, "Semester cannot be null");

        String query = "SELECT DISTINCT " +
                COURSE_QUERY_COLUMNS +
                "FROM Course co " +
                "INNER JOIN Section sc ON sc.course_id = co.id " +
                "WHERE sc.semester_id = ?";

        List<Course> result = new ArrayList<>();
        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindLong(1, semester.getId());
            while (statement.step()) {
                result.add(selectCourse(statement, 0));
            }
        }

        return result;
    }

    @Override
    public List<Section> getSectionsBySemester(Semester semester) {
        Objects.requireNonNull(semester, "Semester cannot be null");

        String query = SECTION_FULL_QUERY + "WHERE s.semester_id = ?";
        List<Section> result = new ArrayList<>();

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindLong(1, semester.getId());
            while (statement.step()) {
                result.add(selectPopulatedSection(statement));
            }
        }

        return result;
    }

    @Override
    public List<Section> getSectionsOfCourse(Course course) {
        Objects.requireNonNull(course, "Course cannot be null");

        String query = SECTION_FULL_QUERY + "WHERE co.id = ?";
        List<Section> result = new ArrayList<>();

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindLong(1, course.getId());
            while (statement.step()) {
                result.add(selectPopulatedSection(statement));
            }
        }
        return result;
    }

    /*
        ========================
        Private helper functions
        ========================
     */

    private void bindNullableText(SQLiteStatement statement, int index, @Nullable String value) {
        if (value != null) {
            statement.bindText(index, value);
        } else {
            statement.bindNull(index);
        }
    }

    private String getNullableText(SQLiteStatement statement, int index) {
        if (!(statement.isNull(index))) {
            return statement.getText(index);
        }
        return null;
    }

    /*
        =============================================================================================
        Private helpers that insert rows. For bulk writes, using these with TRANSACTION is faster,
        and an SQL exception during the write rolls back the transaction, so potentially bad data is
        not written.
        =============================================================================================
     */
    private void insertCampus(SQLiteConnection conn, Campus campus) {
        final String query = """
                INSERT INTO Campus(code, name)
                VALUES(?, ?)
                RETURNING id
                """;
        try (SQLiteStatement statement = conn.prepare(query)) {
            statement.bindText(1, campus.getCode());
            statement.bindText(2, campus.getName());
            statement.step();
            campus.setId(statement.getLong(0));
        }
    }

    private void insertCourse(SQLiteConnection conn, Course course) {
        final String query = """
                INSERT INTO Course (code, number, name, description, credit_hours)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (SQLiteStatement statement = conn.prepare(query)) {
            statement.bindText(1, course.getCourseCode());
            statement.bindInt(2, course.getCourseNumber());
            statement.bindText(3, course.getName());
            bindNullableText(statement, 4, course.getDescription());
            statement.bindDouble(5, course.getCreditHours());
            statement.step();
            course.setId(statement.getLong(0));
        }
    }

    private void insertInstructor(SQLiteConnection conn, Instructor instructor) {
        final String query = """
                INSERT INTO Instructor (first_name, last_name)
                VALUES (?, ?)
                RETURNING id
                """;
        try (SQLiteStatement statement = conn.prepare(query)) {
            statement.bindText(1, instructor.getFirstName());
            bindNullableText(statement, 2, instructor.getLastName());
            statement.step();
            instructor.setId(statement.getLong(0));
        }
    }

    private void insertSection(SQLiteConnection conn, Section section) {
        String query = """
                INSERT INTO Section (crn, code, start_date, end_date, days_of_week, start_time,
                    end_time, course_id, semester_id, instructor_id, campus_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (SQLiteStatement statement = conn.prepare(query)) {
            statement.bindInt(1, section.getCRN());
            statement.bindText(2, section.getCode());
            bindNullableText(statement, 3, section.getStartDate());
            bindNullableText(statement, 4, section.getEndDate());
            bindNullableText(statement, 5, section.getDaysOfWeek());
            bindNullableText(statement, 6, section.getStartTime());
            bindNullableText(statement, 7, section.getEndTime());
            statement.bindLong(8, section.getCourse().getId());
            statement.bindLong(9, section.getSemester().getId());

            if (section.getInstructor() != null)
                statement.bindLong(10, section.getInstructor().getId());
            if (section.getCampus() != null) statement.bindLong(11, section.getCampus().getId());

            statement.step();
            section.setId(statement.getLong(0));
        }
    }

    private void insertSemester(SQLiteConnection conn, Semester semester) {
        final String query = """
                INSERT INTO Semester (year, season)
                VALUES (?, ?)
                RETURNING id
                """;
        try (SQLiteStatement statement = conn.prepare(query)) {
            statement.bindInt(1, semester.getYear());
            statement.bindText(2, seasonToCode(semester.getSeason()));
            statement.step();
            semester.setId(statement.getLong(0));
        }
    }

    /*
        ============================================================================================
        Private helpers to select rows of their respective types from an already-created statement.
        The 'offset' parameter allows them to select items from statements that select multiple sets
        of columns at the same time (e.g. .sectionFromRow()). When used by themselves, offset is 0.
        ============================================================================================
     */

    private Campus selectCampus(SQLiteStatement statement, int offset) {
        long id = statement.getLong(0 + offset);
        String code = statement.getText(1 + offset);
        String name = statement.getText(2 + offset);
        Campus result = new Campus(code, name);
        result.setId(id);
        return result;
    }

    private Course selectCourse(SQLiteStatement statement, int offset) {
        long id = statement.getLong(0 + offset);
        String code = statement.getText(1 + offset);
        int number = statement.getInt(2 + offset);
        String name = statement.getText(3 + offset);
        String description = getNullableText(statement, 4 + offset);
        double creditHours = statement.getDouble(5 + offset);
        Course result = new Course(number, code, name, description, creditHours);
        result.setId(id);
        return result;
    }

    private Instructor selectInstructor(SQLiteStatement statement, int offset) {
        long id = statement.getLong(0 + offset);
        String firstName = statement.getText(1 + offset);
        String lastName = getNullableText(statement, 2 + offset);
        Instructor result = new Instructor(firstName, lastName);
        result.setId(id);
        return result;
    }

    private Section selectSection(SQLiteStatement statement, int offset, Campus campus, Course course, Instructor instructor, Semester semester) {
        long id = statement.getLong(0 + offset);
        int crn = statement.getInt(1 + offset);
        String code = statement.getText(2 + offset);
        String startDate = getNullableText(statement, 3 + offset);
        String endDate = getNullableText(statement, 4 + offset);
        String daysOfWeek = getNullableText(statement, 5 + offset);
        String startTime = getNullableText(statement, 6 + offset);
        String endTime = getNullableText(statement, 7 + offset);

        Section result = new Section(id, crn, code, course, startDate, endDate, daysOfWeek,
                startTime, endTime, instructor, campus, semester);
        return result;
    }

    private Semester selectSemester(SQLiteStatement statement, int offset) {
        long id = statement.getLong(0 + offset);
        int year = statement.getInt(1 + offset);
        Semester.Season season = seasonFromCode(statement.getText(2 + offset));
        Semester result = new Semester(year, season);
        result.setId(id);
        return result;
    }

    /**
     * Selects and fully populates (i.e. creates and inserts Campus, Course, Instructor, and
     * Semester fields).
     *
     * @param statement a statement built from the SECTION_FULL_QUERY query.
     * @return the section in the current row in the statement
     */
    private Section selectPopulatedSection(SQLiteStatement statement) {
        /*
            Constants used in the section selector method to keep track of the offsets used in the
            SECTION_FULL_QUERY constant.
        */
        final int CAMPUS_COLUMN_OFFSET = 0;
        final int COURSE_COLUMN_OFFSET = CAMPUS_COLUMN_OFFSET + 3;
        final int INSTRUCTOR_COLUMN_OFFSET = COURSE_COLUMN_OFFSET + 6;
        final int SEMESTER_COLUMN_OFFSET = INSTRUCTOR_COLUMN_OFFSET + 3;
        final int SECTION_COLUMN_OFFSET = SEMESTER_COLUMN_OFFSET + 3;

        // Building campus, which may be null
        Campus campus = null;
        if (!statement.isNull(CAMPUS_COLUMN_OFFSET)) {
            campus = selectCampus(statement, CAMPUS_COLUMN_OFFSET);
        }

        // Building course
        Course course = selectCourse(statement, COURSE_COLUMN_OFFSET);

        // Building instructor, which may be null
        Instructor instructor = null;
        if (!statement.isNull(INSTRUCTOR_COLUMN_OFFSET)) {
            instructor = selectInstructor(statement, INSTRUCTOR_COLUMN_OFFSET);
        }

        // Building semester
        Semester semester = selectSemester(statement, SEMESTER_COLUMN_OFFSET);

        // Building section
        Section section = selectSection(statement, SECTION_COLUMN_OFFSET, campus, course, instructor, semester);

        return section;
    }

}
