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
import static androidx.test.espresso.matcher.ViewMatchers.isSelected;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static e2e.E2ETestHelper.awaitView;
import static e2e.E2ETestHelper.setUpDatabase;
import static e2e.E2ETestHelper.tearDownDatabase;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.Locale;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.ui.activities.LoginActivity;

/**
 * e2e test for feature: calendar view
 * <p>
 * user story: calendar view
 * as a student, I want to see my calendar so that I can see my schedule based on different time range
 * <p>
 * note: this is more like a combination of user stories because when I wrote it, I separate it into story for
 * day, week, view, and semester
 * <p>
 * acceptance criteria:
 * users can access their calendar to view the app calendar
 * the page will have 4 tab to show day, week, month, or semester
 * users will be able to switch between 4 tab
 * the default page will be the week view (when user logged in)
 * each tab shows the date range it represents
 */
public class CalendarViewE2ETest {
    private ActivityScenario<LoginActivity> scenario;
    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        setUpDatabase(context);


        // launch the login screen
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
     * test to see if the calendar opens in week view and allow for switching tabs
     * and checks if the time range is correct
     */
    @Test
    public void testCalendarOpensInWeekViewAndSwitchesTabs() {

        // login with the registered account
        onView(withId(R.id.login_username)).perform(scrollTo(), replaceText("student"), closeSoftKeyboard());
        onView(withId(R.id.login_password)).perform(scrollTo(), replaceText("password123"), closeSoftKeyboard());
        onView(withId(R.id.login_button)).perform(scrollTo(), click());

        // get the current date week
        LocalDate today = LocalDate.now();
        String week = weekSummary(today);

        // check the default page is the week view
        awaitDate(week);
        onView(allOf(withText("Week"), isDescendantOfA(withId(R.id.calendarTabLayout)))).check(matches(isSelected()));
        onView(withId(R.id.weekCalendarView)).check(matches(isDisplayed()));

        // switch tab to see other views and check if it shows the correct date label
        selectTab("Day", today.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        selectTab("Month", YearMonth.from(today).format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        selectTab("Semester", semester(today));
        selectTab("Week", week);
        pressBackUnconditionally();
    }

    // find the week date range
    private String weekSummary(LocalDate date) {
        LocalDate start = date.with(TemporalAdjusters.previousOrSame(
                WeekFields.of(Locale.getDefault()).getFirstDayOfWeek()));
        LocalDate end = start.plusDays(6);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d");
        return start.format(formatter) + " - " + end.format(formatter) + ", " + start.getYear();
    }

    // find the semester based on the current month
    private String semester(LocalDate date) {
        String season = switch (date.getMonth()) {
            case JANUARY, FEBRUARY, MARCH, APRIL -> "Winter";
            case MAY, JUNE, JULY, AUGUST -> "Summer";
            case SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER -> "Fall";
        };
        return season + " " + date.getYear();
    }

    // helper method to switch tabs and wait for the date label
    private void selectTab(String label, String expectedSummary) {
        onView(allOf(withText(label), isDescendantOfA(withId(R.id.calendarTabLayout)))).perform(click()).check(matches(isSelected()));
        awaitDate(expectedSummary);
    }

    // wait for the visible date label and check if it matches with the UI
    private void awaitDate(String expectedSummary) {
        // Adjacent tabs can have the same view ID while the pager is settling.
        Matcher<View> summary = allOf(withId(R.id.text_date_summary), withText(expectedSummary), isDisplayed());
        awaitView(summary, isDisplayed());
    }
}
