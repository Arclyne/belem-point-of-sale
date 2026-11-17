package mx.uv.fei.belempointofsale.logic.setting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import mx.uv.fei.belempointofsale.dataaccess.setting.SettingDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import org.junit.jupiter.api.Test;


class DisplaySettingsManagerTest {

    private static final String DISPLAY_SIZE_KEY = "display.size";
    private static final String UNKNOWN_SIZE_NAME = "GIGANTIC";
    private static final String COLOR_THEME_KEY = "display.theme";
    private static final String UNKNOWN_THEME_NAME = "SEPIA";

    @Test
    void loadDisplaySize_NothingStored_ReturnsNormal() throws OperationFailedException {
        DisplaySettingsManager manager = new DisplaySettingsManager(new InMemorySettingDAO());

        DisplaySize displaySize = manager.loadDisplaySize();

        assertEquals(DisplaySize.NORMAL, displaySize);
    }

    @Test
    void loadDisplaySize_LargeStored_ReturnsLarge() throws OperationFailedException {
        InMemorySettingDAO settingDAO = new InMemorySettingDAO();
        settingDAO.saveValue(DISPLAY_SIZE_KEY, DisplaySize.LARGE.name());
        DisplaySettingsManager manager = new DisplaySettingsManager(settingDAO);

        DisplaySize displaySize = manager.loadDisplaySize();

        assertEquals(DisplaySize.LARGE, displaySize);
    }

    @Test
    void loadDisplaySize_UnknownNameStored_ReturnsNormal() throws OperationFailedException {
        InMemorySettingDAO settingDAO = new InMemorySettingDAO();
        settingDAO.saveValue(DISPLAY_SIZE_KEY, UNKNOWN_SIZE_NAME);
        DisplaySettingsManager manager = new DisplaySettingsManager(settingDAO);

        DisplaySize displaySize = manager.loadDisplaySize();

        assertEquals(DisplaySize.NORMAL, displaySize);
    }

    @Test
    void loadDisplaySize_StorageFails_ThrowsOperationFailedException() {
        DisplaySettingsManager manager = new DisplaySettingsManager(new FailingSettingDAO());

        assertThrows(OperationFailedException.class, manager::loadDisplaySize);
    }

    @Test
    void saveDisplaySize_ExtraLarge_StoresItsName() throws OperationFailedException {
        SettingDAO settingDAO = new InMemorySettingDAO();
        DisplaySettingsManager manager = new DisplaySettingsManager(settingDAO);

        manager.saveDisplaySize(DisplaySize.EXTRA_LARGE);

        assertEquals(DisplaySize.EXTRA_LARGE, manager.loadDisplaySize());
    }

    @Test
    void saveDisplaySize_StorageFails_ThrowsOperationFailedException() {
        DisplaySettingsManager manager = new DisplaySettingsManager(new FailingSettingDAO());

        assertThrows(OperationFailedException.class, () -> manager.saveDisplaySize(DisplaySize.LARGE));
    }

    @Test
    void loadColorTheme_NothingStored_ReturnsLight() throws OperationFailedException {
        DisplaySettingsManager manager = new DisplaySettingsManager(new InMemorySettingDAO());

        ColorTheme colorTheme = manager.loadColorTheme();

        assertEquals(ColorTheme.LIGHT, colorTheme);
    }

    @Test
    void loadColorTheme_DarkStored_ReturnsDark() throws OperationFailedException {
        InMemorySettingDAO settingDAO = new InMemorySettingDAO();
        settingDAO.saveValue(COLOR_THEME_KEY, ColorTheme.DARK.name());
        DisplaySettingsManager manager = new DisplaySettingsManager(settingDAO);

        ColorTheme colorTheme = manager.loadColorTheme();

        assertEquals(ColorTheme.DARK, colorTheme);
    }

    @Test
    void loadColorTheme_UnknownNameStored_ReturnsLight() throws OperationFailedException {
        InMemorySettingDAO settingDAO = new InMemorySettingDAO();
        settingDAO.saveValue(COLOR_THEME_KEY, UNKNOWN_THEME_NAME);
        DisplaySettingsManager manager = new DisplaySettingsManager(settingDAO);

        ColorTheme colorTheme = manager.loadColorTheme();

        assertEquals(ColorTheme.LIGHT, colorTheme);
    }

    @Test
    void loadColorTheme_StorageFails_ThrowsOperationFailedException() {
        DisplaySettingsManager manager = new DisplaySettingsManager(new FailingSettingDAO());

        assertThrows(OperationFailedException.class, manager::loadColorTheme);
    }

    @Test
    void saveColorTheme_Dark_KeepsDisplaySize() throws OperationFailedException {
        DisplaySettingsManager manager = new DisplaySettingsManager(new InMemorySettingDAO());
        manager.saveDisplaySize(DisplaySize.LARGE);

        manager.saveColorTheme(ColorTheme.DARK);

        assertEquals(DisplaySize.LARGE, manager.loadDisplaySize());
    }

    @Test
    void saveColorTheme_Dark_StoresItsName() throws OperationFailedException {
        DisplaySettingsManager manager = new DisplaySettingsManager(new InMemorySettingDAO());

        manager.saveColorTheme(ColorTheme.DARK);

        assertEquals(ColorTheme.DARK, manager.loadColorTheme());
    }

    @Test
    void saveColorTheme_StorageFails_ThrowsOperationFailedException() {
        DisplaySettingsManager manager = new DisplaySettingsManager(new FailingSettingDAO());

        assertThrows(OperationFailedException.class, () -> manager.saveColorTheme(ColorTheme.DARK));
    }
}
