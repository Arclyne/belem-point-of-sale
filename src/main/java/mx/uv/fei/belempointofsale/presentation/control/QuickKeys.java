package mx.uv.fei.belempointofsale.presentation.control;

import java.util.List;
import java.util.OptionalInt;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public final class QuickKeys {

    private static final List<KeyCode> DIGIT_KEYS = List.of(
            KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4, KeyCode.DIGIT5,
            KeyCode.DIGIT6, KeyCode.DIGIT7, KeyCode.DIGIT8, KeyCode.DIGIT9);
    private static final List<KeyCode> KEYPAD_KEYS = List.of(
            KeyCode.NUMPAD1, KeyCode.NUMPAD2, KeyCode.NUMPAD3, KeyCode.NUMPAD4, KeyCode.NUMPAD5,
            KeyCode.NUMPAD6, KeyCode.NUMPAD7, KeyCode.NUMPAD8, KeyCode.NUMPAD9);
    private static final String KEYCAP = "Ctrl %d";
    private static final int FIRST_NUMBER = 1;

    private QuickKeys() {
    }

    public static OptionalInt indexOf(KeyEvent event) {
        int index = Math.max(DIGIT_KEYS.indexOf(event.getCode()), KEYPAD_KEYS.indexOf(event.getCode()));
        return event.isShortcutDown() && index >= 0 ? OptionalInt.of(index) : OptionalInt.empty();
    }

    public static OptionalInt indexOf(KeyCode keyCode) {
        int index = Math.max(DIGIT_KEYS.indexOf(keyCode), KEYPAD_KEYS.indexOf(keyCode));
        return index >= 0 ? OptionalInt.of(index) : OptionalInt.empty();
    }

    public static String keycap(int index) {
        return String.format(KEYCAP, index + FIRST_NUMBER);
    }
}
