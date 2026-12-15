package integrationTest;

import androidx.sqlite.SQLiteConnection;
import androidx.sqlite.SQLiteDriver;
import androidx.sqlite.SQLiteStatement;
import androidx.sqlite.driver.bundled.BundledSQLiteDriver;

// using a wrapper because the persistence code always closes the connection after a method execution
public class InMemoryDatabaseHelper implements SQLiteDriver, AutoCloseable {
    static final String PATH = ":memory:";

    private final SQLiteConnection database = new BundledSQLiteDriver().open(PATH);
    private final SQLiteConnection nonClosingConnection = new SQLiteConnection() {
        @Override
        public SQLiteStatement prepare(String sql) {
            return database.prepare(sql);
        }

        @Override
        public boolean inTransaction() {
            return database.inTransaction();
        }

        @Override
        public void close() {
            // leaving this empty will prevent the closing connection to the in-memory db.
            // The test closes the real connection in tearDown().
        }
    };

    // Return the same connection for every persistence operation
    // so all operations access the same in-memory database.
    @Override
    public SQLiteConnection open(String fileName) {
        return nonClosingConnection;
    }

    @Override
    public boolean hasConnectionPool() {
        return false;
    }

    @Override
    public void close() {
        database.close();
    }
}
