package integrationTest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import ca.umanitoba.cs.code.caluni.logic.SearchManager;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceSQL;

public class SearchIntegrationTest {
    private InMemoryDatabaseHelper database;
    private SectionPersistence sp;

    @Before
    public void setUp() {
        database = new InMemoryDatabaseHelper();
        sp = new SectionPersistenceSQL(InMemoryDatabaseHelper.PATH, database);
    }

    @After
    public void tearDown() {
        database.close();
    }

    /**
     * test searching courses offered in each semester
     */
    @Test
    public void testSearch() {
        Semester fall = new Semester("F2026");
        Semester winter = new Semester("W2027");
        Semester summer = new Semester("S2027");
        // fall course
        Course c1 = new Course(1000, "COMP", "Introductory Programming: Think Like a Computer", "", 0.0);
        Course c2 = new Course(3360, "COMP", "Machine Learning Concepts and Usage", "", 3.0);
        // winter course
        Course c3 = new Course(2452, "COMP", "Software Development 2", "", 3.0);
        Course c4 = new Course(3010, "COMP", "Distributed Computing", "", 3.0);
        // summer course
        Course c5 = new Course(2080, "COMP", "Algorithms: Design and Implementation", "", 3.0);
        Course c6 = new Course(2140, "COMP", "Data Structures: Analysis and Implementation", "", 3.0);

        sp.initialize(() -> new DataSourceInitializationPackage(
                List.of(),
                List.of(c1, c2, c3, c4, c5, c6),
                List.of(),
                List.of(createSectionFromCourse(c1, fall), createSectionFromCourse(c2, fall),
                        createSectionFromCourse(c3, winter), createSectionFromCourse(c4, winter),
                        createSectionFromCourse(c5, summer), createSectionFromCourse(c6, summer)),
                List.of(fall, winter, summer)
        ));

        SearchManager fallSearch = new SearchManager(sp, new Semester("F2026"));
        SearchManager winterSearch = new SearchManager(sp, new Semester("W2027"));
        SearchManager summerSearch = new SearchManager(sp, new Semester("S2027"));

        // each search should return the correct courses in the correct semester
        assertEquals(List.of(c1, c2), fallSearch.searchByName("comp"));
        assertEquals(List.of(c3, c4), winterSearch.searchByName("comp"));
        assertEquals(List.of(c5, c6), summerSearch.searchByName("comp"));

        // testing to see other way to search for courses
        assertEquals(List.of(c2), fallSearch.searchByName("comp 3360"));
        assertEquals(List.of(c2), fallSearch.searchByName("COMP 33"));
        assertEquals(List.of(c4), winterSearch.searchByName("distributed"));
        assertEquals(List.of(c6), summerSearch.searchByName("comp 2140"));
        assertTrue(fallSearch.searchByName("asd").isEmpty());
        assertTrue(fallSearch.searchByName(null).isEmpty());
        assertTrue(fallSearch.searchByName(" ").isEmpty());
    }

    /**
     * test searching for a course offered in a different semester
     */
    @Test
    public void testSearchInDifferentSemester() {
        Semester fall = new Semester("F2026");
        Semester winter = new Semester("W2027");
        Course comp3360 = new Course(3360, "COMP", "Machine Learning Concepts and Usage", "", 3.0);
        sp.initialize(() -> new DataSourceInitializationPackage(
                List.of(),
                List.of(comp3360),
                List.of(),
                List.of(createSectionFromCourse(comp3360, fall)),
                List.of(fall, winter)
        ));

        SearchManager searchManager = new SearchManager(sp, winter);

        // should return nothing because the semester is set to winter
        assertTrue(searchManager.searchByName("comp 3360").isEmpty());
    }

    /**
     * test that the default search reads courses from the current semester
     */
    @Test
    public void testSearchDefaultsToCurrentSemester() {
        // Use the current date as test data so this works semester changes.
        LocalDate currDate = LocalDate.now();
        Semester.Season season;
        switch (currDate.getMonth()) {
            case JANUARY, FEBRUARY, MARCH, APRIL -> season = Semester.Season.WINTER;
            case MAY, JUNE, JULY, AUGUST -> season = Semester.Season.SUMMER;
            default -> season = Semester.Season.FALL;
        }

        // set the semester to the current date
        Semester current = new Semester(currDate.getYear(), season);
        Course c1 = new Course(3360, "COMP", "Machine Learning Concepts and Usage", "", 3.0);
        sp.initialize(() -> new DataSourceInitializationPackage(
                List.of(),
                List.of(c1),
                List.of(),
                List.of(createSectionFromCourse(c1, current)),
                List.of(current)
        ));

        SearchManager searchManager = new SearchManager(sp);

        assertEquals(List.of(c1), searchManager.searchByName("comp 3360"));
    }

    private Section createSectionFromCourse(Course course, Semester semester) {
        return new Section(null, course.getCourseNumber(), "A01", course,
                null, null, null, null, null, null, null, semester);
    }
}
