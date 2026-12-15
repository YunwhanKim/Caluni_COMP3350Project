package ca.umanitoba.cs.code.caluni.persistence.registration;

import androidx.sqlite.SQLite;
import androidx.sqlite.SQLiteConnection;
import androidx.sqlite.SQLiteDriver;
import androidx.sqlite.SQLiteStatement;
import androidx.sqlite.driver.bundled.BundledSQLiteDriver;

import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.cs.code.caluni.persistence.DatabaseContract;

public class RegistrationPersistenceSQL implements RegistrationPersistence {

    private final String dBFilepath;
    private final SQLiteDriver driver;

    /**
     * Constructor for normal use. Use this one in normal code.
     *
     * @param dBFilepath the database file path
     */
    public RegistrationPersistenceSQL(String dBFilepath) {
        this.dBFilepath = dBFilepath;
        driver = new BundledSQLiteDriver();
        initialize();
    }

    /**
     * Constructor FOR TESTING USE ONLY that allows for dependency injection of the SQLite driver.
     * Not needed in normal code but useful for testing with a mock SQL driver.
     *
     * @param dBFilepath the database file path
     * @param driver     the SQLite driver
     */
    public RegistrationPersistenceSQL(String dBFilepath, SQLiteDriver driver) {
        this.dBFilepath = dBFilepath;
        this.driver = driver;
        initialize();
    }

    @Override
    public void insertRegistration(long userId, int crn) {
        String query = """
                INSERT INTO Registration (user_id, crn)
                VALUES (?, ?)
                ON CONFLICT (crn, user_id) DO NOTHING
                """;

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindLong(1, userId);
            statement.bindInt(2, crn);
            statement.step();
        }
    }

    @Override
    public boolean isRegistered(long userId, int crn) {
        String query = """
                SELECT crn FROM Registration
                WHERE user_id = ? AND crn = ?
                """;

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindLong(1, userId);
            statement.bindInt(2, crn);

            // If anything was returned from this query, then the user must be registered for that CRN
            if (statement.step()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Integer> getRegisteredCrns(long userId) {
        String query = """
                SELECT crn FROM Registration
                WHERE user_id = ?
                """;
        List<Integer> result = new ArrayList<>();

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindLong(1, userId);
            while (statement.step()) {
                result.add(statement.getInt(0));
            }
        }
        return result;
    }

    @Override
    public void deleteRegistration(long userId, int crn) {
        String query = """
                DELETE FROM Registration
                WHERE user_id = ? AND crn = ?
                """;

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindLong(1, userId);
            statement.bindInt(2, crn);
            statement.step();
        }
    }

    private void initialize() {
        try (SQLiteConnection conn = driver.open(dBFilepath)) {
            SQLite.execSQL(conn, DatabaseContract.RegistrationSchema.SQL_INIT_TABLE);
        }
    }

}
