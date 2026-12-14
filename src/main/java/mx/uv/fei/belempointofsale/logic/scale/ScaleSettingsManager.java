package mx.uv.fei.belempointofsale.logic.scale;

import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class ScaleSettingsManager {

    private static final Logger LOG = LoggerFactory.getLogger(ScaleSettingsManager.class);
    private static final String MODE_KEY = "scale.mode";
    private static final String PORT_KEY = "scale.port";
    private static final String PROTOCOL_KEY = "scale.protocol";
    private static final String BAUD_RATE_KEY = "scale.baud";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the scale settings";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the scale settings";
    private static final String UNKNOWN_VALUE_MESSAGE = "Stored value {} for {} is unknown; using the default";

    private final SettingDAO settingDAO;

    public ScaleSettingsManager(SettingDAO settingDAO) {
        this.settingDAO = settingDAO;
    }

    public ScaleSettings load() throws OperationFailedException {
        ScaleSettings defaults = ScaleSettings.none();
        try {
            return new ScaleSettings(
                    loadChoice(MODE_KEY, defaults.mode()),
                    settingDAO.findValue(PORT_KEY).orElse(defaults.portName()),
                    loadChoice(PROTOCOL_KEY, defaults.protocol()),
                    loadBaudRate(defaults.baudRate()));
        } catch (DataAccessException e) {
            throw new OperationFailedException(LOAD_FAILED_MESSAGE, e);
        }
    }

    public void save(ScaleSettings settings) throws OperationFailedException {
        try {
            settingDAO.saveValue(MODE_KEY, settings.mode().name());
            settingDAO.saveValue(PORT_KEY, settings.portName());
            settingDAO.saveValue(PROTOCOL_KEY, settings.protocol().name());
            settingDAO.saveValue(BAUD_RATE_KEY, String.valueOf(settings.baudRate()));
        } catch (DataAccessException e) {
            throw new OperationFailedException(SAVE_FAILED_MESSAGE, e);
        }
    }

    private <E extends Enum<E>> E loadChoice(String key, E defaultChoice) throws DataAccessException {
        Optional<String> storedName = settingDAO.findValue(key);
        E choice = defaultChoice;
        if (storedName.isPresent()) {
            try {
                choice = Enum.valueOf(defaultChoice.getDeclaringClass(), storedName.get());
            } catch (IllegalArgumentException _) {
                LOG.warn(UNKNOWN_VALUE_MESSAGE, storedName.get(), key);
            }
        }
        return choice;
    }

    private int loadBaudRate(int defaultBaudRate) throws DataAccessException {
        Optional<String> stored = settingDAO.findValue(BAUD_RATE_KEY);
        int baudRate = defaultBaudRate;
        if (stored.isPresent()) {
            try {
                baudRate = Integer.parseInt(stored.get());
            } catch (NumberFormatException _) {
                LOG.warn(UNKNOWN_VALUE_MESSAGE, stored.get(), BAUD_RATE_KEY);
            }
        }
        return baudRate;
    }
}
