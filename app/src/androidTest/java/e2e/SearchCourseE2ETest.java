package e2e;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static e2e.E2ETestHelper.awaitView;
import static e2e.E2ETestHelper.setUpDatabase;
import static e2e.E2ETestHelper.tearDownDatabase;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.Intent;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceSQL;
import ca.umanitoba.cs.code.caluni.ui.activities.LoginActivity;

/**
 * e2e test for feature: search for courses
 * <p>
 * user story: See Available Classes
 * As a student, I want to see a list of available courses and their sections so that I can explore my options for my schedule.
 * <p>
 * acceptance criteria:
 * Users can search for courses by course code and number.
 * Matching courses are displayed in a list.
 * The application displays nothing when no matching courses are found.
 *
 */
public class SearchCourseE2ETest {
    private Context context;
    private File database;
    private ActivityScenario<LoginActivity> scenario;
    private List<String> testCourse;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = setUpDatabase(context);

        // Create the courses for testing
        initializeCourseData();

        Intent login = new Intent(context, LoginActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        scenario = ActivityScenario.launch(login);
    }

    @After
    public void tearDown() {
        try {
            scenario.close();
        } finally {
            tearDownDatabase(context);
        }
    }

    /**
     * test how the user will search for courses in the current semester
     */
    @Test
    public void testSearchShowsCoursesInCurrentSemester() {
        // Sign in with the default account and open Search from the main menu.
        onView(withId(R.id.login_username)).perform(scrollTo(), replaceText("student"), closeSoftKeyboard());
        onView(withId(R.id.login_password)).perform(scrollTo(), replaceText("password123"), closeSoftKeyboard());
        onView(withId(R.id.login_button)).perform(scrollTo(), click());
        awaitView(withId(R.id.bottomNavigationView), isDisplayed());
        onView(withId(R.id.nav_search)).perform(click());
        awaitView(withId(R.id.edit_search_keyword), isDisplayed());

        // All six courses share the COMP code. Search should show only the current semester's pair.
        onView(withId(R.id.edit_search_keyword)).perform(replaceText("comp"), closeSoftKeyboard());
        assertSearch(testCourse);

        // search for an individual course
        String c1 = testCourse.get(0);
        onView(withId(R.id.edit_search_keyword)).perform(replaceText(c1), closeSoftKeyboard());
        assertSearch(List.of(c1));

        String c2 = testCourse.get(1);
        onView(withId(R.id.edit_search_keyword)).perform(replaceText(c2), closeSoftKeyboard());
        assertSearch(List.of(c2));

        // searching with random string should return nothing
        onView(withId(R.id.edit_search_keyword)).perform(replaceText("asd"), closeSoftKeyboard());
        assertSearch(List.of());
        pressBackUnconditionally();
    }

    private void assertSearch(List<String> courses) {
        onView(withId(R.id.recycler_view_courses)).check((view, missingView) -> {
            RecyclerView results = (RecyclerView) view;
            assertEquals(courses.size(), results.getAdapter().getItemCount());
        });
        for (String courseName : courses) {
            onView(allOf(withId(R.id.text_course_code), withText(courseName),
                    isDescendantOfA(withId(R.id.recycler_view_courses))))
                    .check(matches(isDisplayed()));
        }
    }

    private void initializeCourseData() {
        LocalDate today = LocalDate.now();
        // Use the device's current year and the same three course pairs as the integration test.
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

        // fill the test course list based on the current semester
        testCourse = switch (today.getMonth()) {
            case JANUARY, FEBRUARY, MARCH, APRIL -> List.of("COMP 2452", "COMP 3010");
            case MAY, JUNE, JULY, AUGUST -> List.of("COMP 2080", "COMP 2140");
            default -> List.of("COMP 1000", "COMP 3360");
        };

        // fill the table with test courses
        DataSourceInitializationPackage catalog = new DataSourceInitializationPackage(
                List.of(),
                List.of(c1, c2, c3, c4, c5, c6),
                List.of(),
                List.of(createSection(c1, fall), createSection(c2, fall),
                        createSection(c3, winter), createSection(c4, winter),
                        createSection(c5, summer), createSection(c6, summer)),
                List.of(fall, winter, summer)
        );
        new SectionPersistenceSQL(database.getAbsolutePath()).initialize(() -> catalog);
    }

    private Section createSection(Course course, Semester semester) {
        return new Section(null, course.getCourseNumber(), "A01", course,
                null, null, null, null, null, null, null, semester);
    }
}
