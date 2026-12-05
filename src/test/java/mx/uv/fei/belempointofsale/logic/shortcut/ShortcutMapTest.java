package mx.uv.fei.belempointofsale.logic.shortcut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;


class ShortcutMapTest {

    private static final ShortcutKey F6 = ShortcutKey.plain("F6");
    private static final ShortcutKey F10 = ShortcutKey.plain("F10");
    private static final ShortcutKey F12 = ShortcutKey.plain("F12");

    @Test
    void findAction_KeySharedByThreeScreens_ReturnsTheOneOfThatScreen() {
        ShortcutMap shortcuts = ShortcutMap.defaults();

        Optional<ShortcutAction> action = shortcuts.findAction(ShortcutScope.CREDIT, F6);

        assertEquals(Optional.of(ShortcutAction.NEW_CUSTOMER), action);
    }

    @Test
    void findAction_KeyOfAnotherScreen_ReturnsEmpty() {
        ShortcutMap shortcuts = ShortcutMap.defaults();

        Optional<ShortcutAction> action = shortcuts.findAction(ShortcutScope.PRODUCTS, F12);

        assertTrue(action.isEmpty());
    }

    @Test
    void isDefaultLeftUnused_DefaultKeyAfterMovingItsAction_ReturnsTrue() {
        ShortcutMap shortcuts = ShortcutMap.defaults().with(ShortcutAction.CHARGE, F10);

        boolean isLeftUnused = shortcuts.isDefaultLeftUnused(ShortcutScope.CHECKOUT, F12);

        assertTrue(isLeftUnused);
    }

    @Test
    void isDefaultLeftUnused_DefaultKeyGivenToAnotherAction_ReturnsFalse() {
        ShortcutMap shortcuts = ShortcutMap.defaults()
                .with(ShortcutAction.CHARGE, F10)
                .with(ShortcutAction.HOUSE_USE, F12);

        boolean isLeftUnused = shortcuts.isDefaultLeftUnused(ShortcutScope.CHECKOUT, F12);

        assertFalse(isLeftUnused);
    }
}
