package ca.umanitoba.cs.code.caluni.persistence;

/**
 * Helper class that holds the table schemas for the SQL database. The androidx.sqlite documentation
 * recommends the existence of such a class. Modify at your peril!
 * <p>
 * For a human-readable database schema document, see docs/persistence-er-diagram.md.
 */
public final class DatabaseContract {

    private DatabaseContract() {
    }

    public static final class CampusSchema {
        public static final String SQL_INIT_TABLE =
                """
                        CREATE TABLE IF NOT EXISTS Campus (
                            id      INTEGER PRIMARY KEY,
                            code    TEXT NOT NULL UNIQUE,
                            name    TEXT NOT NULL
                        )
                        """;
    }

    public static final class CourseSchema {
        public static final String SQL_INIT_TABLE =
                """
                            CREATE TABLE IF NOT EXISTS Course (
                                id              INTEGER PRIMARY KEY,
                                code            TEXT NOT NULL,
                                number          INTEGER NOT NULL,
                                name            TEXT NOT NULL,
                                description     TEXT,
                                credit_hours    REAL NOT NULL,
                        
                                UNIQUE(code, number)
                            )
                        """;
    }

    public static final class InstructorSchema {
        public static final String SQL_INIT_TABLE =
                """
                        CREATE TABLE IF NOT EXISTS Instructor (
                            id          INTEGER PRIMARY KEY,
                            first_name  TEXT NOT NULL,
                            last_name   TEXT
                        )
                        """;
    }

    public static final class RegistrationSchema {
        public static final String SQL_INIT_TABLE =
                """
                        CREATE TABLE IF NOT EXISTS Registration (
                            id          INTEGER PRIMARY KEY,
                            crn         INTEGER NOT NULL,
                            user_id     INTEGER NOT NULL,
                        
                            UNIQUE(crn, user_id),
                        
                            FOREIGN KEY(user_id)    REFERENCES User(id)
                        )
                        """;
    }

    public static final class SectionSchema {
        public static final String SQL_INIT_TABLE =
                """
                        CREATE TABLE IF NOT EXISTS Section (
                            id              INTEGER PRIMARY KEY,
                            crn             INTEGER NOT NULL,
                            code            TEXT NOT NULL,
                            start_date      TEXT,
                            end_date        TEXT,
                            days_of_week    TEXT,
                            start_time      TEXT,
                            end_time        TEXT,
                            course_id       INTEGER NOT NULL,
                            semester_id     INTEGER NOT NULL,
                            instructor_id   INTEGER,
                            campus_id       INTEGER,
                        
                            FOREIGN KEY(course_id)      REFERENCES Course(id),
                            FOREIGN KEY(instructor_id)  REFERENCES Instructor(id),
                            FOREIGN KEY(campus_id)      REFERENCES Campus(id),
                            FOREIGN KEY(semester_id)    REFERENCES Semester(id)
                        )
                        """;
    }

    public static final class SemesterSchema {
        public static final String SQL_INIT_TABLE =
                """
                        CREATE TABLE IF NOT EXISTS Semester (
                            id      INTEGER PRIMARY KEY,
                            year    INTEGER NOT NULL,
                            season  TEXT NOT NULL,
                        
                            UNIQUE (year, season)
                        )
                        """;
    }

    public static final class UserSchema {
        public static final String SQL_INIT_TABLE =
                """
                        CREATE TABLE IF NOT EXISTS User (
                            id              INTEGER PRIMARY KEY,
                            username        TEXT NOT NULL UNIQUE,
                            password_hash   TEXT NOT NULL,
                            first_name      TEXT NOT NULL,
                            last_name       TEXT NOT NULL,
                            email           TEXT NOT NULL UNIQUE
                        )
                        """;
    }

}
