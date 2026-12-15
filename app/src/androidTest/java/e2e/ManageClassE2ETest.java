package e2e;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isSelected;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withParent;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static e2e.E2ETestHelper.awaitView;
import static e2e.E2ETestHelper.setUpDatabase;
import static e2e.E2ETestHelper.tearDownDatabase;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.List;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.application.Services;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceSQL;
import ca.umanitoba.cs.code.caluni.ui.activities.LoginActivity;

/**
 * e2e test for feature: Manage Courses in Calendar
 * <p>
 * user story: Add Classes to Calendar
 * As a student, I want to add a class to my calendar, so that I can keep an accurate schedule
 * <p>
 * Users can add a course from search results to their personal calendar.
 * Added courses appear in the user's calendar.
 * Users can remove previously added courses.
 * The application prevents users from adding duplicate courses.
 * The application detects scheduling conflicts with existing courses and prevents conflicting additions.
 * Courses are saved in SQLite and restored when users log back in.
 */
public class ManageClassE2ETest {
    private static final String COURSE_CODE = "COMP 3350";

    private Context context;
    private File database;
    private ActivityScenario<LoginActivity> scenario;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = setUpDatabase(context);
        scenario = launchLogin();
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
     * Adds three sections, removes two, and checks that the remaining section survives a relaunch.
     */
    @Test
    public void testAddDropClass() {

        // add the test course to the database
        initializeCourseData("11:30", "12:20");

        signIn();
        onView(withId(R.id.nav_search)).perform(click());
        awaitView(withId(R.id.edit_search_keyword), isDisplayed());

        // repeat adding process for each section
        for (String section : List.of("A01", "A02", "A03")) {
            searchSection();
            clickSectionButton(R.id.recycler_view_section, section, R.id.button_add_course);
            awaitView(withId(R.id.edit_search_keyword), isDisplayed());
        }

        // go to calendar to see if the courses are added properly
        onView(withId(R.id.nav_calendar)).perform(click());
        assertCalendar("A01", "A02", "A03");

        // remove the course one by one and check back to calendar
        removeSection("A02");
        assertCalendar("A01", "A03");
        removeSection("A03");
        assertCalendar("A01");

        // Sign out, close the app and check if the courses are saved properly
        pressBackUnconditionally();
        awaitView(withId(R.id.login_button), isDisplayed());
        scenario.close();
        Services.setUpDatabase(context, database.getName());
        scenario = launchLogin();
        signIn();
        assertCalendar("A01");
        pressBackUnconditionally();
    }

    /**
     * Test rejecting duplicate class additions.
     */
    @Test
    public void testScheduleConflictHandling() {

        // add the test course to the database with conflicting time
        initializeCourseData("09:30", "10:20");
        signIn();
        onView(withId(R.id.nav_search)).perform(click());
        awaitView(withId(R.id.edit_search_keyword), isDisplayed());

        // search the course and add it to the calendar
        searchSection();
        clickSectionButton(R.id.recycler_view_section, "A01", R.id.button_add_course);
        awaitView(withId(R.id.edit_search_keyword), isDisplayed());

        // try adding the same course and a course with conflicting time
        searchSection();
        clickSectionButton(R.id.recycler_view_section, "A01", R.id.button_add_course);
        onView(withId(R.id.recycler_view_section)).check(matches(isDisplayed()));
        clickSectionButton(R.id.recycler_view_section, "A02", R.id.button_add_course);
        onView(withId(R.id.recycler_view_section)).check(matches(isDisplayed()));

        // the rejected course should be added to the calendar
        onView(withId(R.id.back_to_search)).perform(click());
        onView(withId(R.id.nav_calendar)).perform(click());
        assertCalendar("A01");
        pressBackUnconditionally();
    }

    // open the login page when closing the app
    private ActivityScenario<LoginActivity> launchLogin() {
        Intent login = new Intent(context, LoginActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return ActivityScenario.launch(login);
    }

    private void signIn() {
        onView(withId(R.id.login_username)).perform(scrollTo(), replaceText("student"), closeSoftKeyboard());
        onView(withId(R.id.login_password)).perform(scrollTo(), replaceText("password123"), closeSoftKeyboard());
        onView(withId(R.id.login_button)).perform(scrollTo(), click());
        awaitView(withId(R.id.bottomNavigationView), isDisplayed());
    }

    // Enter the full course code for each search
    private void searchSection() {
        onView(withId(R.id.edit_search_keyword)).perform(replaceText(COURSE_CODE), closeSoftKeyboard());
        onView(allOf(withId(R.id.button_add_course),
                isDescendantOfA(withId(R.id.recycler_view_courses)))).perform(click());
        awaitView(withId(R.id.recycler_view_section), isDisplayed());
    }

    private void removeSection(String section) {
        onView(withId(R.id.nav_course_manager)).perform(click());
        awaitView(withId(R.id.recycler_view_course_manager), isDisplayed());
        clickSectionButton(R.id.recycler_view_course_manager, section, R.id.button_remove_course);
        onView(allOf(withId(android.R.id.button1), withText("Yes"))).perform(click());
        onView(withId(R.id.nav_calendar)).perform(click());
    }

    // assert that the added class are present in the calendar
    private void assertCalendar(String... sections) {
        awaitView(withId(R.id.weekCalendarView), isDisplayed());
        onView(allOf(withText("Week"), isDescendantOfA(withId(R.id.calendarTabLayout))))
                .check(matches(isSelected()));

        onView(withId(R.id.recycler_week_classes)).check((view, missingView) -> {
            RecyclerView week = (RecyclerView) view;

            // assert the class that are added, by counting the rows present in the week view
            // each date line is considered 1 row and each class entry is also considered 1 row
            // so if there's 1 registered section which is in MWF + 7 days rows, it will be 10 rows in total
            assertEquals("Week view row count", 7 + 3 * sections.length, week.getAdapter().getItemCount());
        });

        // perform scroll to check each row in the week view
        for (String section : sections) {
            Matcher<View> label = allOf(withId(R.id.text_course_section), withText(section));
            onView(withId(R.id.recycler_week_classes))
                    .perform(RecyclerViewActions.scrollTo(hasDescendant(label)).atPosition(0))
                    .check(matches(hasDescendant(allOf(label, isDisplayed()))));
        }
    }

    // click on the specific section to add
    private void clickSectionButton(int listId, String section, int buttonId) {
        Matcher<View> row = allOf(withParent(withId(listId)),
                hasDescendant(allOf(withId(R.id.text_course_section), withText(section))));
        onView(allOf(withId(buttonId), isDescendantOfA(row))).perform(click());
    }

    // method to add the test course to the database
    private void initializeCourseData(String startTime, String endTime) {
        Semester semester = new Semester("F2026");
        Course course = new Course(3350, "COMP", "Software Engineering 1", "", 3.0);

        List<Section> sections = List.of(
                new Section(null, 12345, "A01", course, "2026-09-03", "2026-12-12", "MWF", "09:00", "09:50",
                        null, null, semester),
                new Section(null, 23456, "A02", course, "2026-09-03", "2026-12-12", "MWF", startTime, endTime,
                        null, null, semester),
                new Section(null, 34567, "A03", course, "2026-09-03", "2026-12-12", "MWF", "13:30", "14:20",
                        null, null, semester)
        );
        DataSourceInitializationPackage catalog = new DataSourceInitializationPackage(
                List.of(), List.of(course), List.of(), sections, List.of(semester));
        new SectionPersistenceSQL(database.getAbsolutePath()).initialize(() -> catalog);
    }
}
