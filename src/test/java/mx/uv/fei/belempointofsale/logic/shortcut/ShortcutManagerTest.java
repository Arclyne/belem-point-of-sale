package mx.uv.fei.belempointofsale.logic.shortcut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.setting.FailingSettingDAO;
import mx.uv.fei.belempointofsale.logic.setting.InMemorySettingDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class ShortcutManagerTest {

    private static final ShortcutKey F8 = ShortcutKey.plain("F8");
    private static final ShortcutKey F10 = ShortcutKey.plain("F10");
    private static final ShortcutKey F12 = ShortcutKey.plain("F12");
    private static final ShortcutKey F1 = ShortcutKey.plain("F1");
    private static final ShortcutKey ENTER = ShortcutKey.plain("ENTER");
    private static final String CHARGE_SETTING = "shortcut.CHARGE";
    private static final String CANCEL_SALE_SETTING = "shortcut.CANCEL_SALE";

    private InMemorySettingDAO settingDAO;
    private ShortcutManager manager;

    @BeforeEach
    void createManager() {
        settingDAO = new InMemorySettingDAO();
        manager = new ShortcutManager(settingDAO);
    }

    @Test
    void load_NothingStored_KeepsTheDefaultKeys() throws OperationFailedException {
        manager.load();

        assertEquals(F12, manager.current().keyOf(ShortcutAction.CHARGE));
        assertFalse(manager.current().isChanged());
    }

    @Test
    void load_StoredKey_UsesItForThatAction() throws OperationFailedException {
        settingDAO.saveValue(CHARGE_SETTING, F10.storedText());

        manager.load();

        assertEquals(F10, manager.current().keyOf(ShortcutAction.CHARGE));
    }

    @Test
    void load_StoredKeyTheScannerTypes_KeepsTheDefault() throws OperationFailedException {
        settingDAO.saveValue(CHARGE_SETTING, ENTER.storedText());

        manager.load();

        assertEquals(F12, manager.current().keyOf(ShortcutAction.CHARGE));
    }

    @Test
    void load_TwoActionsStoredWithTheSameKey_KeepsTheDefaultOfTheSecond() throws OperationFailedException {
        settingDAO.saveValue(CHARGE_SETTING, F10.storedText());
        settingDAO.saveValue(CANCEL_SALE_SETTING, F10.storedText());

        manager.load();

        assertEquals(F10, manager.current().keyOf(ShortcutAction.CHARGE));
        assertEquals(F8, manager.current().keyOf(ShortcutAction.CANCEL_SALE));
    }

    @Test
    void load_StorageFails_ThrowsOperationFailedException() {
        ShortcutManager failingManager = new ShortcutManager(new FailingSettingDAO());

        assertThrows(OperationFailedException.class, failingManager::load);
    }

    @Test
    void assign_FreeKey_SavesItAndUsesIt() throws OperationFailedException, ShortcutTakenException {
        manager.assign(ShortcutAction.CHARGE, F10);

        assertEquals(F10, manager.current().keyOf(ShortcutAction.CHARGE));
        assertEquals(Optional.of(F10.storedText()), settingDAO.findValue(CHARGE_SETTING));
    }

    @Test
    void assign_KeyOfAnotherActionOfTheSameScreen_ThrowsShortcutTakenException() {
        ShortcutTakenException exception = assertThrows(
                ShortcutTakenException.class, () -> manager.assign(ShortcutAction.CHARGE, F8));

        assertEquals(ShortcutAction.CANCEL_SALE, exception.holder());
    }

    @Test
    void assign_KeyThatOpensASection_ThrowsShortcutTakenException() {
        ShortcutTakenException exception = assertThrows(
                ShortcutTakenException.class, () -> manager.assign(ShortcutAction.WITHDRAW_CASH, F1));

        assertEquals(ShortcutAction.OPEN_CHECKOUT, exception.holder());
    }

    @Test
    void assign_KeyUsedOnlyInAnotherScreen_SavesIt() throws OperationFailedException, ShortcutTakenException {
        manager.assign(ShortcutAction.WITHDRAW_CASH, F12);

        assertEquals(F12, manager.current().keyOf(ShortcutAction.WITHDRAW_CASH));
    }

    @Test
    void assign_KeyTheScannerTypes_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> manager.assign(ShortcutAction.CHARGE, ENTER));
    }

    @Test
    void resetAll_AfterAChange_GoesBackToTheDefaultKeys() throws OperationFailedException, ShortcutTakenException {
        manager.assign(ShortcutAction.CHARGE, F10);

        manager.resetAll();

        assertEquals(F12, manager.current().keyOf(ShortcutAction.CHARGE));
        assertEquals(Optional.of(F12.storedText()), settingDAO.findValue(CHARGE_SETTING));
    }
}
