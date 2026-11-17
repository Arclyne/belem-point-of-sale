package mx.uv.fei.belempointofsale.dataaccess.schema;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqliteConnectionProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SchemaInitializerTest {

    private static final String DATABASE_FILE_NAME = "test.db";
    private static final String SQL_SELECT_TABLE_NAMES =
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'";
    private static final String SQL_COUNT_VERSION_ROWS = "SELECT COUNT(*) FROM schema_version";
    private static final String SQL_CREATE_EXTRA_TABLE = "CREATE TABLE extra (extra_id INTEGER PRIMARY KEY)";
    private static final String SQL_INVALID_STATEMENT = "CREATE TABLE";
    private static final String EXTRA_TABLE_NAME = "extra";
    private static final int FOLLOWING_VERSION = 2;
    private static final int FIRST_COLUMN = 1;
    private static final int SINGLE_VERSION_ROW = 1;
    private static final Set<String> EXPECTED_TABLE_NAMES = Set.of(
            "schema_version", "category", "supplier", "product", "customer", "sale", "sale_line", "sale_return",
            "sale_return_line", "customer_payment", "purchase", "purchase_line", "stock_adjustment", "cash_count",
            "cash_withdrawal", "house_use", "house_use_line", "open_sale_line", "setting");

    @TempDir
    Path temporaryDirectory;
    private ConnectionProvider connectionProvider;

    @BeforeEach
    void createConnectionProvider() {
        connectionProvider = new SqliteConnectionProvider(temporaryDirectory.resolve(DATABASE_FILE_NAME));
    }

    @Test
    void initialize_EmptyDatabase_CreatesEveryTable() throws DataAccessException, SQLException {
        SchemaInitializer schemaInitializer = new SchemaInitializer(connectionProvider);

        schemaInitializer.initialize();

        assertEquals(new TreeSet<>(EXPECTED_TABLE_NAMES), readTableNames());
    }

    @Test
    void initialize_AlreadyInitializedDatabase_DoesNotApplyMigrationsAgain() throws DataAccessException, SQLException {
        SchemaInitializer schemaInitializer = new SchemaInitializer(connectionProvider);
        schemaInitializer.initialize();

        schemaInitializer.initialize();

        assertEquals(SINGLE_VERSION_ROW, countVersionRows());
    }

    @Test
    void initialize_NewerMigrationAvailable_AppliesOnlyThePendingOne() throws DataAccessException, SQLException {
        new SchemaInitializer(connectionProvider).initialize();
        SchemaMigration followingMigration = new SchemaMigration(FOLLOWING_VERSION, List.of(SQL_CREATE_EXTRA_TABLE));
        SchemaInitializer upgradedInitializer =
                new SchemaInitializer(connectionProvider, List.of(InitialSchema.migration(), followingMigration));

        upgradedInitializer.initialize();

        assertTrue(readTableNames().contains(EXTRA_TABLE_NAME));
    }

    @Test
    void initialize_MigrationWithInvalidStatement_ThrowsDataAccessException() {
        SchemaMigration brokenMigration =
                new SchemaMigration(FOLLOWING_VERSION, List.of(SQL_CREATE_EXTRA_TABLE, SQL_INVALID_STATEMENT));
        SchemaInitializer brokenInitializer = new SchemaInitializer(connectionProvider, List.of(brokenMigration));

        assertThrows(DataAccessException.class, brokenInitializer::initialize);
    }

    @Test
    void initialize_MigrationWithInvalidStatement_RollsBackItsEarlierStatements() throws SQLException,
            DataAccessException {
        SchemaMigration brokenMigration =
                new SchemaMigration(FOLLOWING_VERSION, List.of(SQL_CREATE_EXTRA_TABLE, SQL_INVALID_STATEMENT));
        SchemaInitializer brokenInitializer = new SchemaInitializer(connectionProvider, List.of(brokenMigration));

        assertThrows(DataAccessException.class, brokenInitializer::initialize);

        assertFalse(readTableNames().contains(EXTRA_TABLE_NAME));
    }

    private Set<String> readTableNames() throws DataAccessException, SQLException {
        Set<String> tableNames = new TreeSet<>();
        try (Connection connection = connectionProvider.openConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(SQL_SELECT_TABLE_NAMES)) {
            while (resultSet.next()) {
                tableNames.add(resultSet.getString(FIRST_COLUMN));
            }
        }
        return tableNames;
    }

    private int countVersionRows() throws DataAccessException, SQLException {
        int versionRowCount;
        try (Connection connection = connectionProvider.openConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(SQL_COUNT_VERSION_ROWS)) {
            resultSet.next();
            versionRowCount = resultSet.getInt(FIRST_COLUMN);
        }
        return versionRowCount;
    }
}
