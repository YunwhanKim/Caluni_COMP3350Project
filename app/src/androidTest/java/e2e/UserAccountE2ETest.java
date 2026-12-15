package e2e;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.VISIBLE;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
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

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.ui.activities.LoginActivity;

/**
 * e2e test for feature: user account
 * <p>
 * user story: create account
 * as a student, I want to be able to create an account so that I can start to edit my calendar for academic purposes
 * <p>
 * acceptance criteria:
 * users reach the main menu after registering with valid, unique credentials.
 * registration shows an error for a blank or duplicate username, malformed email, or short password.
 * users can log out, leave and reopen the app, and log back in with the same credentials.
 * an incorrect password shows a login error.
 */
public class UserAccountE2ETest {
    private static final String PASSWORD = "asdasdasd";

    private Context context;
    private ActivityScenario<LoginActivity> scenario;
    private String username;
    private String email;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        setUpDatabase(context);

        username = "qwedasdqw";
        email = username + "@example.com";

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
     * test what the user interaction when registering and logging in
     */
    @Test
    public void userRegisterLoginTest() {

        // successful registration should open the main menu and log the user in
        onView(withId(R.id.register_button)).perform(scrollTo(), click());
        fillRegistration(username, email);
        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());
        awaitView(withId(R.id.bottomNavigationView), isDisplayed());

        // go back to the login screen
        pressBackUnconditionally();
        awaitView(withId(R.id.login_button), isDisplayed());

        // leave the app and launch a fresh login screen before using the same account
        scenario.close();
        scenario = launchLogin();
        awaitView(withId(R.id.login_button), isDisplayed());

        // show an error when the user tries to log in with the wrong password
        submitLogin(username, "wrong");
        awaitView(withId(R.id.login_error_text),
                allOf(withText(R.string.login_invalid_credentials), withEffectiveVisibility(VISIBLE)));
        onView(withId(R.id.login_error_text)).perform(scrollTo())
                .check(matches(allOf(isDisplayed(), withText(R.string.login_invalid_credentials))));

        // show an error when the user tries to log in with unregistered username
        submitLogin("asdqwe", PASSWORD);
        awaitView(withId(R.id.login_error_text),
                allOf(withText(R.string.login_invalid_credentials), withEffectiveVisibility(VISIBLE)));
        onView(withId(R.id.login_error_text)).perform(scrollTo())
                .check(matches(allOf(isDisplayed(), withText(R.string.login_invalid_credentials))));

        // the account created before reopening the app should still work
        submitLogin(username, PASSWORD);
        awaitView(withId(R.id.bottomNavigationView), isDisplayed());

        // leave the user signed out before removing the test account
        pressBackUnconditionally();
    }

    /**
     * test what error message will pop up when user input invalid credentials
     */
    @Test
    public void invalidRegistrationInfoShowsError() {

        // a username made of spaces should show error
        onView(withId(R.id.register_button)).perform(scrollTo(), click());
        fillRegistration(" ", email);
        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());
        Matcher<View> requiredUsername = allOf(withText(R.string.field_required_error),
                isDescendantOfA(withId(R.id.register_username_layout)));
        awaitView(requiredUsername, withEffectiveVisibility(VISIBLE));
        onView(requiredUsername).perform(scrollTo()).check(matches(isDisplayed()));

        // check the error for an invalid email
        enterText(R.id.register_username, username);
        enterText(R.id.register_email, "invalid_email");
        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());
        Matcher<View> invalidEmail = allOf(withText(R.string.email_format_error),
                isDescendantOfA(withId(R.id.register_email_layout)));
        awaitView(invalidEmail, withEffectiveVisibility(VISIBLE));
        onView(invalidEmail).perform(scrollTo()).check(matches(isDisplayed()));

        // check for invalid password
        enterText(R.id.register_email, email);
        enterText(R.id.register_password, "short");
        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());
        Matcher<View> shortPassword = allOf(withText(context.getString(R.string.password_length_error, 8)),
                isDescendantOfA(withId(R.id.register_password_layout)));
        awaitView(shortPassword, withEffectiveVisibility(VISIBLE));
        onView(shortPassword).perform(scrollTo()).check(matches(isDisplayed()));
    }

    /**
     * test registering with duplicate username
     */
    @Test
    public void testDuplicateUsername() {

        // register the first account and return to the login screen
        onView(withId(R.id.register_button)).perform(scrollTo(), click());
        fillRegistration(username, email);

        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());
        awaitView(withId(R.id.bottomNavigationView), isDisplayed());

        // go back to login screen
        pressBackUnconditionally();
        awaitView(withId(R.id.login_button), isDisplayed());

        // try the same username
        onView(withId(R.id.register_button)).perform(scrollTo(), click());
        fillRegistration(username, "blah" + email);
        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());
        Matcher<View> duplicateUsername = allOf(withText(R.string.username_taken_error),
                isDescendantOfA(withId(R.id.register_username_layout)));
        awaitView(duplicateUsername, withEffectiveVisibility(VISIBLE));
        onView(duplicateUsername).perform(scrollTo()).check(matches(isDisplayed()));
    }

    /**
     * test registering with duplicate email
     */
    @Test
    public void testDuplicateEmail() {
        onView(withId(R.id.register_button)).perform(scrollTo(), click());
        fillRegistration(username, email);

        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());
        awaitView(withId(R.id.bottomNavigationView), isDisplayed());

        // go back to login screen
        pressBackUnconditionally();
        awaitView(withId(R.id.login_button), isDisplayed());

        // go to the registration screen to try registering the same email
        onView(withId(R.id.register_button)).perform(scrollTo(), click());
        fillRegistration(username + "qwe", email);
        onView(withId(R.id.register_submit_button)).perform(scrollTo(), click());

        Matcher<View> duplicateEmail = allOf(withText(R.string.email_taken_error),
                isDescendantOfA(withId(R.id.register_email_layout)));
        awaitView(duplicateEmail, withEffectiveVisibility(VISIBLE));
        onView(duplicateEmail).perform(scrollTo()).check(matches(isDisplayed()));
    }

    /**
     * launch the login screen
     */
    private ActivityScenario<LoginActivity> launchLogin() {
        // clear the activity stack so Login opens as a fresh screen
        Intent login = new Intent(context, LoginActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return ActivityScenario.launch(login);
    }

    private void fillRegistration(String userName, String email) {
        enterText(R.id.register_first_name, "patrick");
        enterText(R.id.register_last_name, "ch");
        enterText(R.id.register_username, userName);
        enterText(R.id.register_email, email);
        enterText(R.id.register_password, UserAccountE2ETest.PASSWORD);
    }

    private void submitLogin(String username, String password) {
        enterText(R.id.login_username, username);
        enterText(R.id.login_password, password);
        onView(withId(R.id.login_button)).perform(scrollTo(), click());
    }

    private void enterText(int id, String text) {
        onView(withId(id)).perform(scrollTo(), replaceText(text), closeSoftKeyboard());
    }

}
