package ca.umanitoba.cs.code.caluni.persistence.user;

import androidx.annotation.Nullable;
import androidx.sqlite.SQLite;
import androidx.sqlite.SQLiteConnection;
import androidx.sqlite.SQLiteDriver;
import androidx.sqlite.SQLiteStatement;
import androidx.sqlite.driver.bundled.BundledSQLiteDriver;

import com.password4j.Argon2Function;
import com.password4j.Hash;

import java.util.Objects;

import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.EmailTakenException;
import ca.umanitoba.cs.code.caluni.model.exceptions.UsernameTakenException;
import ca.umanitoba.cs.code.caluni.persistence.DatabaseContract;

public class UserPersistenceSQL implements UserPersistence {

    private String dBFilepath;
    private SQLiteDriver driver;

    /**
     * Constructor for normal use. Use this one in normal code.
     *
     * @param dBFilepath the database file path
     */
    public UserPersistenceSQL(String dBFilepath) {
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
    public UserPersistenceSQL(String dBFilepath, SQLiteDriver driver) {
        this.dBFilepath = dBFilepath;
        this.driver = driver;
        initialize();
    }

    public void initialize() {
        try (SQLiteConnection conn = driver.open(dBFilepath)) {
            SQLite.execSQL(conn, DatabaseContract.UserSchema.SQL_INIT_TABLE);
        }
        insertDefaultUser();
    }

    @Override
    @Nullable
    public User getUser(String username) {
        Objects.requireNonNull(username);

        String query = """
                SELECT id, username, password_hash, first_name, last_name, email FROM User
                WHERE username = ?
                """;
        User result = null;
        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindText(1, username);
            if (statement.step()) {
                long id = statement.getLong(0);
                String returnedUsername = statement.getText(1);

                String hashString = statement.getText(2);
                Argon2Function hashFunc = Argon2Function.getInstanceFromHash(hashString);
                Hash passHash = new Hash(hashFunc, hashString, null, (byte[]) null);

                String firstName = statement.getText(3);
                String lastName = statement.getText(4);
                String email = statement.getText(5);
                result = new User(id, returnedUsername, passHash, firstName, lastName, email);
            }
        }
        return result;
    }

    @Override
    public void insertUser(User user) {
        Objects.requireNonNull(user);
        // Existing databases may have been created without a unique email constraint.
        String query = """
                INSERT INTO User(username, password_hash, first_name, last_name, email)
                SELECT ?, ?, ?, ?, ?
                WHERE NOT EXISTS (SELECT 1 FROM User WHERE email = ?)
                ON CONFLICT DO NOTHING
                RETURNING id
                """;

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindText(1, user.getUsername());
            statement.bindText(2, user.getPasswordHashString());
            statement.bindText(3, user.getFirstName());
            statement.bindText(4, user.getLastName());
            statement.bindText(5, user.getEmail());
            statement.bindText(6, user.getEmail());
            if (!statement.step()) {
                throw new EmailTakenException();
            }
            long newId = statement.getLong(0);
            user.setId(newId);
        }
    }

    private void insertDefaultUser() {
        User user = new User("student", "password123", "Test", "Student", "student@myumanitoba.ca");
        String query = """
                INSERT INTO User(username, password_hash, first_name, last_name, email)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT DO NOTHING
                """;

        try (
                SQLiteConnection conn = driver.open(dBFilepath);
                SQLiteStatement statement = conn.prepare(query)
        ) {
            statement.bindText(1, user.getUsername());
            statement.bindText(2, user.getPasswordHashString());
            statement.bindText(3, user.getFirstName());
            statement.bindText(4, user.getLastName());
            statement.bindText(5, user.getEmail());
            statement.step();
        }
    }
}
