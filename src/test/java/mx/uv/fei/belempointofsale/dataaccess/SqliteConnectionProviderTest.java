package mx.uv.fei.belempointofsale.dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteConnectionProviderTest {

    private static final String DATABASE_FILE_NAME = "test.db";
    private static final String MISSING_DIRECTORY_NAME = "missing";
    private static final String SQL_SELECT_FOREIGN_KEYS = "PRAGMA foreign_keys";
    private static final int ENABLED = 1;
    private static final int FIRST_COLUMN = 1;

    @TempDir
    Path temporaryDirectory;

    @Test
    void openConnection_NewDatabaseFile_EnablesForeignKeys() throws DataAccessException, SQLException {
        ConnectionProvider connectionProvider =
                new SqliteConnectionProvider(temporaryDirectory.resolve(DATABASE_FILE_NAME));

        int foreignKeysState = readForeignKeysState(connectionProvider);

        assertEquals(ENABLED, foreignKeysState);
    }

    @Test
    void openConnection_DirectoryDoesNotExist_ThrowsDataAccessException() {
        Path unreachableDatabaseFile = temporaryDirectory.resolve(MISSING_DIRECTORY_NAME).resolve(DATABASE_FILE_NAME);
        ConnectionProvider connectionProvider = new SqliteConnectionProvider(unreachableDatabaseFile);

        assertThrows(DataAccessException.class, connectionProvider::openConnection);
    }

    private int readForeignKeysState(ConnectionProvider connectionProvider) throws DataAccessException, SQLException {
        int foreignKeysState;
        try (Connection connection = connectionProvider.openConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(SQL_SELECT_FOREIGN_KEYS)) {
            resultSet.next();
            foreignKeysState = resultSet.getInt(FIRST_COLUMN);
        }
        return foreignKeysState;
    }
}
