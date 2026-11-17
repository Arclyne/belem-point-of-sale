package mx.uv.fei.belempointofsale.logic.setting;

import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class DisplaySettingsManager {

    private static final Logger LOG = LoggerFactory.getLogger(DisplaySettingsManager.class);
    private static final String DISPLAY_SIZE_KEY = "display.size";
    private static final String COLOR_THEME_KEY = "display.theme";
    private static final DisplaySize DEFAULT_DISPLAY_SIZE = DisplaySize.NORMAL;
    private static final ColorTheme DEFAULT_COLOR_THEME = ColorTheme.LIGHT;
    private static final String LOAD_FAILED_MESSAGE = "Could not load the setting ";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the setting ";
    private static final String UNKNOWN_VALUE_MESSAGE = "Stored value {} for {} is unknown; using the default";

    private final SettingDAO settingDAO;

    public DisplaySettingsManager(SettingDAO settingDAO) {
        this.settingDAO = settingDAO;
    }

    public DisplaySize loadDisplaySize() throws OperationFailedException {
        return loadChoice(DISPLAY_SIZE_KEY, DEFAULT_DISPLAY_SIZE);
    }

    public void saveDisplaySize(DisplaySize displaySize) throws OperationFailedException {
        saveChoice(DISPLAY_SIZE_KEY, displaySize);
    }

    public ColorTheme loadColorTheme() throws OperationFailedException {
        return loadChoice(COLOR_THEME_KEY, DEFAULT_COLOR_THEME);
    }

    public void saveColorTheme(ColorTheme colorTheme) throws OperationFailedException {
        saveChoice(COLOR_THEME_KEY, colorTheme);
    }

    private <E extends Enum<E>> E loadChoice(String key, E defaultChoice) throws OperationFailedException {
        E choice;
        try {
            Optional<String> storedName = settingDAO.findValue(key);
            choice = storedName.map(name -> parseChoice(key, name, defaultChoice)).orElse(defaultChoice);
        } catch (DataAccessException e) {
            throw new OperationFailedException(LOAD_FAILED_MESSAGE + key, e);
        }
        return choice;
    }

    private <E extends Enum<E>> void saveChoice(String key, E choice) throws OperationFailedException {
        try {
            settingDAO.saveValue(key, choice.name());
        } catch (DataAccessException e) {
            throw new OperationFailedException(SAVE_FAILED_MESSAGE + key, e);
        }
    }

    private <E extends Enum<E>> E parseChoice(String key, String storedName, E defaultChoice) {
        E choice = defaultChoice;
        try {
            choice = Enum.valueOf(defaultChoice.getDeclaringClass(), storedName);
        } catch (IllegalArgumentException _) {
            LOG.warn(UNKNOWN_VALUE_MESSAGE, storedName, key);
        }
        return choice;
    }
}
