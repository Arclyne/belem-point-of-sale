package mx.uv.fei.belempointofsale.dataaccess.setting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqliteConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.schema.SchemaInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteSettingDAOTest {

    private static final String DATABASE_FILE_NAME = "test.db";
    private static final String SETTING_KEY = "display.size";
    private static final String FIRST_VALUE = "NORMAL";
    private static final String SECOND_VALUE = "LARGE";

    @TempDir
    Path temporaryDirectory;
    private SettingDAO settingDAO;

    @BeforeEach
    void createSettingDAO() throws DataAccessException {
        ConnectionProvider connectionProvider =
                new SqliteConnectionProvider(temporaryDirectory.resolve(DATABASE_FILE_NAME));
        new SchemaInitializer(connectionProvider).initialize();
        settingDAO = new SqliteSettingDAO(connectionProvider);
    }

    @Test
    void findValue_KeyNeverSaved_ReturnsEmpty() throws DataAccessException {
        String neverSavedKey = SETTING_KEY;

        Optional<String> value = settingDAO.findValue(neverSavedKey);

        assertTrue(value.isEmpty());
    }

    @Test
    void saveValue_NewKey_StoresTheValue() throws DataAccessException {
        String value = FIRST_VALUE;

        settingDAO.saveValue(SETTING_KEY, value);

        assertEquals(Optional.of(FIRST_VALUE), settingDAO.findValue(SETTING_KEY));
    }

    @Test
    void saveValue_ExistingKey_ReplacesTheValue() throws DataAccessException {
        settingDAO.saveValue(SETTING_KEY, FIRST_VALUE);

        settingDAO.saveValue(SETTING_KEY, SECOND_VALUE);

        assertEquals(Optional.of(SECOND_VALUE), settingDAO.findValue(SETTING_KEY));
    }
}
