package mx.uv.fei.belempointofsale.dataaccess;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public final class SqliteConnectionProvider implements ConnectionProvider {

    private static final String JDBC_URL_PREFIX = "jdbc:sqlite:";
    private static final String SQL_ENABLE_FOREIGN_KEYS = "PRAGMA foreign_keys = ON";
    private static final String CONNECTION_FAILED_MESSAGE = "Could not open the database at ";

    private final Path databaseFile;

    public SqliteConnectionProvider(Path databaseFile) {
        this.databaseFile = databaseFile;
    }

    @Override
    public Connection openConnection() throws DataAccessException {
        Connection connection;
        try {
            connection = DriverManager.getConnection(JDBC_URL_PREFIX + databaseFile);
            enableForeignKeys(connection);
        } catch (SQLException e) {
            throw new DataAccessException(CONNECTION_FAILED_MESSAGE + databaseFile, e);
        }
        return connection;
    }

    private void enableForeignKeys(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(SQL_ENABLE_FOREIGN_KEYS);
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }
}
