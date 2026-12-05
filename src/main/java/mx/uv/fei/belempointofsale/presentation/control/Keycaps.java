package mx.uv.fei.belempointofsale.presentation.control;

import java.util.Optional;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutKey;


public final class Keycaps {

    private static final String CONTROL_PATTERN = "Ctrl %s";

    private Keycaps() {
    }

    public static String of(ShortcutKey key) {
        return key.isWithControl() ? String.format(CONTROL_PATTERN, key.keyName()) : key.keyName();
    }

    public static KeyCode keyCodeOf(ShortcutKey key) {
        return KeyCode.valueOf(key.keyName());
    }

    public static Optional<ShortcutKey> keyOf(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean hasControl = event.isShortcutDown() || event.isControlDown();
        boolean hasOtherModifier = event.isAltDown() || event.isShiftDown();
        ShortcutKey key = new ShortcutKey(keyCode.name(), hasControl);
        return !hasOtherModifier && key.isAssignable() ? Optional.of(key) : Optional.empty();
    }
}
