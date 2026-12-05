package mx.uv.fei.belempointofsale.logic.shortcut;

import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class ShortcutManager {

    private static final Logger LOG = LoggerFactory.getLogger(ShortcutManager.class);
    private static final String SETTING_KEY_PREFIX = "shortcut.";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the keyboard shortcuts";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the keyboard shortcut of ";
    private static final String IGNORED_VALUE_MESSAGE = "Stored key {} for {} cannot be used; keeping its default";
    private static final String KEY_NOT_ASSIGNABLE_MESSAGE = "This key cannot be a shortcut: ";

    private final SettingDAO settingDAO;
    private ShortcutMap current = ShortcutMap.defaults();

    public ShortcutManager(SettingDAO settingDAO) {
        this.settingDAO = settingDAO;
    }

    public ShortcutMap current() {
        return current;
    }

    public void load() throws OperationFailedException {
        ShortcutMap loaded = ShortcutMap.defaults();
        try {
            for (ShortcutAction action : ShortcutAction.values()) {
                Optional<String> storedText = settingDAO.findValue(SETTING_KEY_PREFIX + action.name());
                if (storedText.isPresent()) {
                    loaded = withStoredKey(loaded, action, storedText.get());
                }
            }
        } catch (DataAccessException e) {
            throw new OperationFailedException(LOAD_FAILED_MESSAGE, e);
        }
        current = loaded;
    }

    public void assign(ShortcutAction action, ShortcutKey key) throws OperationFailedException, ShortcutTakenException {
        if (!key.isAssignable()) {
            throw new IllegalArgumentException(KEY_NOT_ASSIGNABLE_MESSAGE + key.storedText());
        }
        Optional<ShortcutAction> holder = current.findConflict(action, key);
        if (holder.isPresent()) {
            throw new ShortcutTakenException(holder.get());
        }
        save(action, key);
        current = current.with(action, key);
    }

    public void resetAll() throws OperationFailedException {
        for (ShortcutAction action : ShortcutAction.values()) {
            if (!current.keyOf(action).equals(action.defaultKey())) {
                save(action, action.defaultKey());
            }
        }
        current = ShortcutMap.defaults();
    }

    private ShortcutMap withStoredKey(ShortcutMap shortcuts, ShortcutAction action, String storedText) {
        ShortcutMap changed = shortcuts;
        Optional<ShortcutKey> storedKey = ShortcutKey.parse(storedText);
        boolean isUsable = storedKey.isPresent() && shortcuts.with(action, storedKey.get())
                .findConflict(action, storedKey.get()).isEmpty();
        if (isUsable) {
            changed = shortcuts.with(action, storedKey.get());
        } else {
            LOG.warn(IGNORED_VALUE_MESSAGE, storedText, action);
        }
        return changed;
    }

    private void save(ShortcutAction action, ShortcutKey key) throws OperationFailedException {
        try {
            settingDAO.saveValue(SETTING_KEY_PREFIX + action.name(), key.storedText());
        } catch (DataAccessException e) {
            throw new OperationFailedException(SAVE_FAILED_MESSAGE + action, e);
        }
    }
}
