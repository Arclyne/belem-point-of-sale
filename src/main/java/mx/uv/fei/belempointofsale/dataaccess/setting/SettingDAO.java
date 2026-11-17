package mx.uv.fei.belempointofsale.dataaccess.setting;

import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public interface SettingDAO {

    Optional<String> findValue(String key) throws DataAccessException;

    void saveValue(String key, String value) throws DataAccessException;
}
