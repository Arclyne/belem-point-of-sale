package mx.uv.fei.belempointofsale.logic.setting;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;


public final class InMemorySettingDAO implements SettingDAO {

    private final Map<String, String> values = new HashMap<>();

    @Override
    public Optional<String> findValue(String key) {
        return Optional.ofNullable(values.get(key));
    }

    @Override
    public void saveValue(String key, String value) {
        values.put(key, value);
    }
}
