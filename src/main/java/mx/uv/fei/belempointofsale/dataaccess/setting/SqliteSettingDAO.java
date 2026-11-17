package mx.uv.fei.belempointofsale.dataaccess.setting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public final class SqliteSettingDAO implements SettingDAO {

    private static final String SQL_SELECT_VALUE = "SELECT setting_value FROM setting WHERE setting_key = ?";
    private static final String SQL_UPSERT_VALUE = """
            INSERT INTO setting (setting_key, setting_value) VALUES (?, ?)
            ON CONFLICT (setting_key) DO UPDATE SET setting_value = excluded.setting_value
            """;
    private static final int KEY_PARAMETER = 1;
    private static final int VALUE_PARAMETER = 2;
    private static final String VALUE_COLUMN = "setting_value";
    private static final String READ_FAILED_MESSAGE = "Could not read the setting ";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the setting ";

    private final ConnectionProvider connectionProvider;

    public SqliteSettingDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<String> findValue(String key) throws DataAccessException {
        Optional<String> value;
        try (Connection connection = connectionProvider.openConnection();
                PreparedStatement statement = connection.prepareStatement(SQL_SELECT_VALUE)) {
            statement.setString(KEY_PARAMETER, key);
            value = readValue(statement);
        } catch (SQLException e) {
            throw new DataAccessException(READ_FAILED_MESSAGE + key, e);
        }
        return value;
    }

    @Override
    public void saveValue(String key, String value) throws DataAccessException {
        try (Connection connection = connectionProvider.openConnection();
                PreparedStatement statement = connection.prepareStatement(SQL_UPSERT_VALUE)) {
            statement.setString(KEY_PARAMETER, key);
            statement.setString(VALUE_PARAMETER, value);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(SAVE_FAILED_MESSAGE + key, e);
        }
    }

    private Optional<String> readValue(PreparedStatement statement) throws SQLException {
        Optional<String> value = Optional.empty();
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                value = Optional.of(resultSet.getString(VALUE_COLUMN));
            }
        }
        return value;
    }
}
