package integrationTest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.List;

import ca.umanitoba.cs.code.caluni.model.*;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceSQL;

/**
 * this test class is specifically for testing if the persistence package properly stored the info
 * and when the is closed and re-opened, the data is still there
 */
public class DatabasePersistenceTest {
    private static final String TEST_DB_FILENAME = "test_caluni.db";

    private Context context;
    private File dbFile;
    private String dbPath;
    private SectionPersistenceSQL sections;
    private UserPersistenceSQL users;
    private RegistrationPersistenceSQL registrations;

    @Before
    public void setUp() {
        // set up the test database path and file for testing
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        dbFile = context.getDatabasePath(TEST_DB_FILENAME);

        // this is for a case where a test run is interrupted and the database file is not deleted properly
        context.deleteDatabase(TEST_DB_FILENAME);
        assertFalse(dbFile.exists());

        dbPath = dbFile.getAbsolutePath();

        sections = new SectionPersistenceSQL(dbPath);
        users = new UserPersistenceSQL(dbPath);
        registrations = new RegistrationPersistenceSQL(dbPath);
    }

    @After
    public void tearDown() {
        context.deleteDatabase(TEST_DB_FILENAME);
        assertFalse(dbFile.exists());

    }

    @Test
    public void testSurvivingData() {
        Campus campus = new Campus("M");
        Course course = new Course(1010, "COMP", "stuff", "", 3.0);
        Instructor instructor = new Instructor("Test", "prof");
        Semester semester = new Semester("F2026");
        Section section = new Section(null, 12345, "A01", course, "2026-09-09", "2026-12-11",
                "MWF", "09:00", "09:50", instructor, campus, semester);
        User user = new User("asd", "asdasdasd", "patrick", "ch", "patrickch@example.com");

        // add each info to their own table
        sections.initialize(() -> new DataSourceInitializationPackage(
                List.of(campus), List.of(course), List.of(instructor), List.of(section), List.of(semester)));
        users.insertUser(user);
        registrations.insertRegistration(user.getId(), section.getCRN());

        // use a new persistence object to open the database, to test if the data survive or not
        SectionPersistenceSQL newSections = new SectionPersistenceSQL(dbPath);
        UserPersistenceSQL newdUsers = new UserPersistenceSQL(dbPath);
        RegistrationPersistenceSQL newRegistrations = new RegistrationPersistenceSQL(dbPath);

        // test if the saved campus is stored correctly
        List<Campus> campuses = newSections.getAllCampuses();
        assertEquals(1, campuses.size());
        assertEquals("M", campuses.get(0).getCode());

        // test if the saved course is stored correctly
        List<Course> courses = newSections.getAllCourses();
        assertEquals(1, courses.size());
        assertEquals(1010, courses.get(0).getCourseNumber());

        // test if the saved instructor is stored correctly
        List<Instructor> instructors = newSections.getAllInstructors();
        assertEquals(1, instructors.size());
        assertEquals(instructor.getId(), instructors.get(0).getId());

        // test if the saved semester is stored correctly
        List<Semester> semesters = newSections.getAllSemesters();
        assertEquals(1, semesters.size());
        assertEquals(semester, semesters.get(0));

        // test if the saved section is stored correctly
        List<Section> storedSections = newSections.getAllSections();
        assertEquals(1, storedSections.size());
        assertEquals(12345, storedSections.get(0).getCRN());

        // test if the saved user is stored correctly
        User storedUser = newdUsers.getUser("asd");
        assertNotNull(storedUser);
        assertEquals(user.getId(), storedUser.getId());

        // test if the saved registration is stored correctly
        assertEquals(List.of(12345), newRegistrations.getRegisteredCrns(storedUser.getId()));
    }

}
