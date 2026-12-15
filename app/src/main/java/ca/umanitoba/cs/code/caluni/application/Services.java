package ca.umanitoba.cs.code.caluni.application;

import android.app.Application;
import android.content.Context;

import java.io.File;

import ca.umanitoba.cs.code.caluni.logic.AuthManager;
import ca.umanitoba.cs.code.caluni.logic.ScheduleManager;
import ca.umanitoba.cs.code.caluni.logic.SearchManager;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceLocal;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistence;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceFake;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceFake;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistence;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceFake;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceSQL;


public class Services extends Application {
    private static final String DB_FILENAME = "caluni.db";

    // change this to swap between the fake and real persistence implementations
    // false for real sql, true for fakies
    private static final boolean USE_FAKE = false;

    private static String databasePath;
    private static AuthManager authManager;
    private static SearchManager searchManager;
    private static ScheduleManager scheduleManager;
    private static SectionPersistence sectionPersistence;

    /**
     * tell android to start on this main class first to start wiring dependencies
     */
    @Override
    public void onCreate() {
        super.onCreate();
        initialize(this);
    }

    /**
     * initialize the database path
     */
    public static void initialize(Context context) {
        setUpDatabase(context, DB_FILENAME);
    }

    public static synchronized void setUpDatabase(Context context, String databaseName) {
        File database = context.getDatabasePath(databaseName);
        databasePath = database.getAbsolutePath();
        authManager = null;
        searchManager = null;
        scheduleManager = null;
        sectionPersistence = null;
    }

    /**
     * return the AuthManager class depending on if the fake or real persistence is used.
     *
     */
    public static synchronized AuthManager getAuthManager() {
        if (authManager == null) {
            UserPersistence persistence;
            if (USE_FAKE) {
                persistence = new UserPersistenceFake();
            } else {
                persistence = new UserPersistenceSQL(databasePath);
            }
            authManager = new AuthManager(persistence);
        }
        return authManager;
    }

    /**
     * return the SearchManager class depending on if the fake or real persistence is used.
     */
    public static synchronized SearchManager getSearchManager() {
        if (searchManager == null) {
            searchManager = new SearchManager(getSectionPersistence());
        }
        return searchManager;
    }

    /**
     * return the ScheduleManager class depending on if the fake or real persistence is used.
     */
    public static synchronized ScheduleManager getScheduleManager() {
        if (scheduleManager == null) {
            RegistrationPersistence persistence;
            if (USE_FAKE) {
                persistence = new RegistrationPersistenceFake();
            } else {
                persistence = new RegistrationPersistenceSQL(databasePath);
            }
            scheduleManager = new ScheduleManager(persistence, getSectionPersistence());
        }
        return scheduleManager;
    }

    /**
     * return the SectionPersistence class depending on if the fake or real persistence is used.
     */
    private static synchronized SectionPersistence getSectionPersistence() {
        if (sectionPersistence == null) {
            SectionPersistence persistence;
            if (USE_FAKE) {
                persistence = new SectionPersistenceFake();
            } else {
                persistence = new SectionPersistenceSQL(databasePath);
            }

            // fills the persistence store from the course data file (does nothing if already filled)
            persistence.initialize(new DataSourceLocal());
            sectionPersistence = persistence;
        }
        return sectionPersistence;
    }
}
