package mx.uv.fei.belempointofsale.logic.setting;

import java.sql.SQLException;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;


public final class FailingSettingDAO implements SettingDAO {

    private static final String FAILURE_MESSAGE = "Simulated storage failure";

    @Override
    public Optional<String> findValue(String key) throws DataAccessException {
        throw new DataAccessException(FAILURE_MESSAGE, new SQLException(FAILURE_MESSAGE));
    }

    @Override
    public void saveValue(String key, String value) throws DataAccessException {
        throw new DataAccessException(FAILURE_MESSAGE, new SQLException(FAILURE_MESSAGE));
    }
}
