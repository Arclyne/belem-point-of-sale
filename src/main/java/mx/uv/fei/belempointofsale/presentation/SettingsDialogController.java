package mx.uv.fei.belempointofsale.presentation;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.setting.ColorTheme;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySettingsManager;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySize;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class SettingsDialogController implements OverlayDialog {

    private static final Logger LOG = LoggerFactory.getLogger(SettingsDialogController.class);
    private static final PseudoClass SELECTED_PSEUDO_CLASS = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass ERROR_PSEUDO_CLASS = PseudoClass.getPseudoClass("error");
    private static final Map<KeyCode, DisplaySize> SIZE_SHORTCUTS = Map.of(
            KeyCode.DIGIT1, DisplaySize.NORMAL,
            KeyCode.NUMPAD1, DisplaySize.NORMAL,
            KeyCode.DIGIT2, DisplaySize.LARGE,
            KeyCode.NUMPAD2, DisplaySize.LARGE,
            KeyCode.DIGIT3, DisplaySize.EXTRA_LARGE,
            KeyCode.NUMPAD3, DisplaySize.EXTRA_LARGE);
    private static final Map<KeyCode, ColorTheme> THEME_SHORTCUTS = Map.of(
            KeyCode.DIGIT4, ColorTheme.LIGHT,
            KeyCode.NUMPAD4, ColorTheme.LIGHT,
            KeyCode.DIGIT5, ColorTheme.DARK,
            KeyCode.NUMPAD5, ColorTheme.DARK);
    private static final String CHECK_ICON_SELECTOR = ".size-option-check";
    private static final Set<KeyCode> CLOSE_KEYS = Set.of(KeyCode.ESCAPE, KeyCode.ENTER);
    private static final String SAVED_NOTE = "Se guarda en esta computadora y se aplica al momento.";
    private static final String SIZE_SAVE_FAILED_NOTE =
            "No se pudo guardar el tamaño. Se usará así solo hasta que cierres la aplicación.";
    private static final String THEME_SAVE_FAILED_NOTE =
            "No se pudo guardar el tema. Se usará así solo hasta que cierres la aplicación.";
    private static final String SIZE_SAVE_FAILED_LOG_MESSAGE = "Could not save the chosen display size";
    private static final String THEME_SAVE_FAILED_LOG_MESSAGE = "Could not save the chosen color theme";

    private final DisplaySettingsManager displaySettingsManager;
    private final Map<DisplaySize, HBox> sizeOptions = new EnumMap<>(DisplaySize.class);
    private final Map<ColorTheme, HBox> themeOptions = new EnumMap<>(ColorTheme.class);
    private Appearance appearance;
    private Runnable closeListener;

    @FXML
    private DialogFrame settingsDialogFrame;
    @FXML
    private HBox normalOptionHBox;
    @FXML
    private HBox largeOptionHBox;
    @FXML
    private HBox extraLargeOptionHBox;
    @FXML
    private HBox lightOptionHBox;
    @FXML
    private HBox darkOptionHBox;
    @FXML
    private Label noteLabel;

    public SettingsDialogController(DisplaySettingsManager displaySettingsManager) {
        this.displaySettingsManager = displaySettingsManager;
    }

    @FXML
    private void initialize() {
        sizeOptions.put(DisplaySize.NORMAL, normalOptionHBox);
        sizeOptions.put(DisplaySize.LARGE, largeOptionHBox);
        sizeOptions.put(DisplaySize.EXTRA_LARGE, extraLargeOptionHBox);
        themeOptions.put(ColorTheme.LIGHT, lightOptionHBox);
        themeOptions.put(ColorTheme.DARK, darkOptionHBox);
    }

    public void open(Appearance appearance, Runnable closeListener) {
        this.appearance = appearance;
        this.closeListener = closeListener;
        markSelected(sizeOptions, appearance.displaySize());
        markSelected(themeOptions, appearance.colorTheme());
        showNote(SAVED_NOTE, false);
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        DisplaySize requestedSize = SIZE_SHORTCUTS.get(event.getCode());
        ColorTheme requestedTheme = THEME_SHORTCUTS.get(event.getCode());
        if (requestedSize != null) {
            chooseSize(requestedSize);
        } else if (requestedTheme != null) {
            chooseTheme(requestedTheme);
        } else if (CLOSE_KEYS.contains(event.getCode())) {
            closeListener.run();
        }
    }

    @FXML
    private void onSizeOptionClicked(MouseEvent event) {
        findClickedOption(sizeOptions, event).ifPresent(this::chooseSize);
    }

    @FXML
    private void onThemeOptionClicked(MouseEvent event) {
        findClickedOption(themeOptions, event).ifPresent(this::chooseTheme);
    }

    @FXML
    private void onCloseAction() {
        closeListener.run();
    }

    private void chooseSize(DisplaySize size) {
        markSelected(sizeOptions, size);
        appearance.applyDisplaySize(size);
        Platform.runLater(() -> settingsDialogFrame.reveal(sizeOptions.get(size)));
        try {
            displaySettingsManager.saveDisplaySize(size);
            showNote(SAVED_NOTE, false);
        } catch (OperationFailedException e) {
            LOG.error(SIZE_SAVE_FAILED_LOG_MESSAGE, e);
            showNote(SIZE_SAVE_FAILED_NOTE, true);
        }
    }

    private void chooseTheme(ColorTheme theme) {
        markSelected(themeOptions, theme);
        appearance.applyColorTheme(theme);
        Platform.runLater(() -> settingsDialogFrame.reveal(themeOptions.get(theme)));
        try {
            displaySettingsManager.saveColorTheme(theme);
            showNote(SAVED_NOTE, false);
        } catch (OperationFailedException e) {
            LOG.error(THEME_SAVE_FAILED_LOG_MESSAGE, e);
            showNote(THEME_SAVE_FAILED_NOTE, true);
        }
    }

    private <E extends Enum<E>> Optional<E> findClickedOption(Map<E, HBox> options, MouseEvent event) {
        return options.entrySet().stream()
                .filter(option -> option.getValue() == event.getSource())
                .map(Map.Entry::getKey)
                .findFirst();
    }

    private <E extends Enum<E>> void markSelected(Map<E, HBox> options, E selectedChoice) {
        for (Map.Entry<E, HBox> option : options.entrySet()) {
            boolean isSelected = option.getKey() == selectedChoice;
            option.getValue().pseudoClassStateChanged(SELECTED_PSEUDO_CLASS, isSelected);
            Node checkIcon = option.getValue().lookup(CHECK_ICON_SELECTOR);
            checkIcon.setVisible(isSelected);
            checkIcon.setManaged(isSelected);
        }
    }

    private void showNote(String text, boolean isError) {
        noteLabel.setText(text);
        noteLabel.pseudoClassStateChanged(ERROR_PSEUDO_CLASS, isError);
    }
}
