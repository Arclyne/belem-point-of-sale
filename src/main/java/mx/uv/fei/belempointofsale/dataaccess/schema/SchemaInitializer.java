package mx.uv.fei.belempointofsale.dataaccess.schema;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class SchemaInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(SchemaInitializer.class);
    private static final String SQL_CREATE_SCHEMA_VERSION_TABLE =
            "CREATE TABLE IF NOT EXISTS schema_version (version INTEGER NOT NULL)";
    private static final String SQL_SELECT_CURRENT_VERSION = "SELECT COALESCE(MAX(version), 0) FROM schema_version";
    private static final String SQL_INSERT_VERSION = "INSERT INTO schema_version (version) VALUES (?)";
    private static final int VERSION_COLUMN = 1;
    private static final String INITIALIZATION_FAILED_MESSAGE = "Could not bring the database schema up to date";
    private static final String MIGRATION_APPLIED_MESSAGE = "Database schema migrated to version {}";

    private final ConnectionProvider connectionProvider;
    private final List<SchemaMigration> migrations;

    public SchemaInitializer(ConnectionProvider connectionProvider) {
        this(connectionProvider, List.of(InitialSchema.migration()));
    }

    SchemaInitializer(ConnectionProvider connectionProvider, List<SchemaMigration> migrations) {
        this.connectionProvider = connectionProvider;
        this.migrations = List.copyOf(migrations);
    }

    public void initialize() throws DataAccessException {
        try (Connection connection = connectionProvider.openConnection()) {
            createVersionTable(connection);
            int currentVersion = readCurrentVersion(connection);
            for (SchemaMigration migration : migrations) {
                if (migration.version() > currentVersion) {
                    apply(connection, migration);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException(INITIALIZATION_FAILED_MESSAGE, e);
        }
    }

    private void createVersionTable(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(SQL_CREATE_SCHEMA_VERSION_TABLE);
        }
    }

    private int readCurrentVersion(Connection connection) throws SQLException {
        int currentVersion;
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(SQL_SELECT_CURRENT_VERSION)) {
            resultSet.next();
            currentVersion = resultSet.getInt(VERSION_COLUMN);
        }
        return currentVersion;
    }

    private void apply(Connection connection, SchemaMigration migration) throws SQLException {
        connection.setAutoCommit(false);
        try {
            executeStatements(connection, migration);
            recordVersion(connection, migration.version());
            connection.commit();
            LOG.info(MIGRATION_APPLIED_MESSAGE, migration.version());
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void executeStatements(Connection connection, SchemaMigration migration) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : migration.statements()) {
                statement.execute(sql);
            }
        }
    }

    private void recordVersion(Connection connection, int version) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_INSERT_VERSION)) {
            statement.setInt(VERSION_COLUMN, version);
            statement.executeUpdate();
        }
    }
}
