package mx.uv.fei.belempointofsale.logic.shortcut;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;


public final class ShortcutMap {

    private final Map<ShortcutAction, ShortcutKey> keys;

    private ShortcutMap(Map<ShortcutAction, ShortcutKey> keys) {
        this.keys = keys;
    }

    public static ShortcutMap defaults() {
        Map<ShortcutAction, ShortcutKey> defaultKeys = new EnumMap<>(ShortcutAction.class);
        for (ShortcutAction action : ShortcutAction.values()) {
            defaultKeys.put(action, action.defaultKey());
        }
        return new ShortcutMap(defaultKeys);
    }

    public ShortcutKey keyOf(ShortcutAction action) {
        return keys.get(action);
    }

    public Optional<ShortcutAction> findAction(ShortcutScope scope, ShortcutKey key) {
        return keys.entrySet().stream()
                .filter(entry -> entry.getKey().scope().overlaps(scope) && entry.getValue().equals(key))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    public Optional<ShortcutAction> findConflict(ShortcutAction action, ShortcutKey key) {
        return findAction(action.scope(), key).filter(holder -> holder != action);
    }

    public boolean isDefaultLeftUnused(ShortcutScope scope, ShortcutKey key) {
        boolean isDefaultInScope = false;
        for (ShortcutAction action : ShortcutAction.values()) {
            isDefaultInScope = isDefaultInScope
                    || action.scope().overlaps(scope) && action.defaultKey().equals(key);
        }
        return isDefaultInScope && findAction(scope, key).isEmpty();
    }

    public boolean isChanged() {
        return !keys.equals(defaults().keys);
    }

    public ShortcutMap with(ShortcutAction action, ShortcutKey key) {
        Map<ShortcutAction, ShortcutKey> changedKeys = new EnumMap<>(keys);
        changedKeys.put(action, key);
        return new ShortcutMap(changedKeys);
    }
}
