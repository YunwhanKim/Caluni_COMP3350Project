package e2e;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import android.content.Context;
import android.os.SystemClock;
import android.view.View;

import org.hamcrest.Matcher;

import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;

import ca.umanitoba.cs.code.caluni.application.Services;

public class E2ETestHelper {
    private static final long WAIT_TIME = 10000;
    private static final String TEST_DB_FILENAME = "test_e2e.db";

    static File setUpDatabase(Context context) {
        // delete test db if there's any interruption with the test
        context.deleteDatabase(TEST_DB_FILENAME);
        Services.setUpDatabase(context, TEST_DB_FILENAME);
        return context.getDatabasePath(TEST_DB_FILENAME);
    }

    static void tearDownDatabase(Context context) {
        // switch to prod database
        Services.initialize(context);
        context.deleteDatabase(TEST_DB_FILENAME);
    }

    /**
     * Wait for a view to appear in the UI.
     * I tried testing without a wait time, it just fails because the app needs time to process the user info
     *
     * @param target        the specific thing in the screen we wait for
     * @param expectedState the expected state of the view
     */
    static void awaitView(Matcher<View> target, Matcher<View> expectedState) {
        long deadline = SystemClock.elapsedRealtime() + WAIT_TIME;
        AtomicBoolean ready = new AtomicBoolean();
        do {
            onView(target).check((view, missingView) ->
                    ready.set(missingView == null && expectedState.matches(view)));
            if (ready.get()) {
                return;
            }
            SystemClock.sleep(100);
        } while (SystemClock.elapsedRealtime() < deadline);
        onView(target).check(matches(expectedState));
    }
}
