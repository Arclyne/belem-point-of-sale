package mx.uv.fei.belempointofsale.logic.shortcut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;


class ShortcutKeyTest {

    @Test
    void isAssignable_FunctionKey_ReturnsTrue() {
        ShortcutKey key = ShortcutKey.plain("F10");

        boolean isAssignable = key.isAssignable();

        assertTrue(isAssignable);
    }

    @Test
    void isAssignable_DigitTheScannerTypes_ReturnsFalse() {
        ShortcutKey key = ShortcutKey.plain("DIGIT5");

        boolean isAssignable = key.isAssignable();

        assertFalse(isAssignable);
    }

    @Test
    void isAssignable_EnterTheScannerSends_ReturnsFalse() {
        ShortcutKey key = ShortcutKey.plain("ENTER");

        boolean isAssignable = key.isAssignable();

        assertFalse(isAssignable);
    }

    @Test
    void isAssignable_LetterWithoutControl_ReturnsFalse() {
        ShortcutKey key = ShortcutKey.plain("B");

        boolean isAssignable = key.isAssignable();

        assertFalse(isAssignable);
    }

    @Test
    void isAssignable_ControlWithFreeLetter_ReturnsTrue() {
        ShortcutKey key = ShortcutKey.withControl("B");

        boolean isAssignable = key.isAssignable();

        assertTrue(isAssignable);
    }

    @Test
    void isAssignable_ControlWithUndoLetter_ReturnsFalse() {
        ShortcutKey key = ShortcutKey.withControl("Z");

        boolean isAssignable = key.isAssignable();

        assertFalse(isAssignable);
    }

    @Test
    void parse_StoredControlLetter_ReturnsTheSameKey() {
        ShortcutKey key = ShortcutKey.withControl("B");

        Optional<ShortcutKey> parsedKey = ShortcutKey.parse(key.storedText());

        assertEquals(Optional.of(key), parsedKey);
    }

    @Test
    void parse_UnknownText_ReturnsEmpty() {
        Optional<ShortcutKey> parsedKey = ShortcutKey.parse("SPACE");

        assertTrue(parsedKey.isEmpty());
    }
}
