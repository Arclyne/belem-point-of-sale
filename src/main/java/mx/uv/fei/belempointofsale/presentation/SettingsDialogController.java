package mx.uv.fei.belempointofsale.presentation;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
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
import mx.uv.fei.belempointofsale.logic.backup.BackupManager;
import mx.uv.fei.belempointofsale.logic.backup.ExternalCopyStatus;
import mx.uv.fei.belempointofsale.logic.backup.InvalidBackupException;
import mx.uv.fei.belempointofsale.logic.setting.ColorTheme;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySettingsManager;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySize;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmChoice;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmRequest;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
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
    private static final String BACKUP_NEVER = "Todavía no se ha guardado ningún respaldo en una USB.";
    private static final String BACKUP_TODAY = "Último respaldo en USB: hoy.";
    private static final String BACKUP_YESTERDAY = "Último respaldo en USB: ayer.";
    private static final String BACKUP_DAYS_AGO = "Último respaldo en USB: hace %d días.";
    private static final String BACKUP_STATUS_FAILED_LOG_MESSAGE = "Could not read the state of the external backup";
    private static final String EXPORT_FAILED_LOG_MESSAGE = "Could not save the backup in the chosen folder";
    private static final String EXPORT_DONE_TITLE = "Respaldo guardado";
    private static final String EXPORT_DONE_TEXT = "Quedó en la carpeta «%s». Ya puedes quitar la memoria.";
    private static final String EXPORT_FAILED_TITLE = "No se pudo guardar el respaldo ahí";
    private static final String EXPORT_FAILED_TEXT = "Revisa que la memoria esté conectada y tenga espacio, y vuelve a intentar.";
    private static final String RESTORE_TITLE = "¿Restaurar este respaldo?";
    private static final String RESTORE_MESSAGE =
            "Todo lo que hay ahora (productos, ventas, fiado y caja) se cambia por lo que tiene el respaldo «%s». "
            + "Antes se guarda una copia de lo actual. Al terminar, el punto de venta se cierra.";
    private static final String RESTORE_YES = "Sí, restaurar";
    private static final String RESTORE_NO = "No, dejar como está";
    private static final String YES_KEYCAP = "S";
    private static final String ENTER_KEYCAP = "Enter";
    private static final String RESTORE_INVALID_TITLE = "Ese archivo no es un respaldo del punto de venta";
    private static final String RESTORE_INVALID_TEXT = "No se cambió nada. Elige el archivo .db que está dentro de la carpeta del respaldo.";
    private static final String RESTORE_FAILED_TITLE = "No se pudo restaurar el respaldo";
    private static final String RESTORE_FAILED_TEXT = "Cierra el punto de venta, ábrelo otra vez y revisa que todo esté bien.";
    private static final String RESTORE_FAILED_LOG_MESSAGE = "Could not restore the chosen backup";
    private static final long ONE_DAY = 1;

    private final DisplaySettingsManager displaySettingsManager;
    private final BackupManager backupManager;
    private final Workspace workspace;
    private final Map<DisplaySize, HBox> sizeOptions = new EnumMap<>(DisplaySize.class);
    private final Map<ColorTheme, HBox> themeOptions = new EnumMap<>(ColorTheme.class);
    private Appearance appearance;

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
    @FXML
    private Label backupStatusLabel;

    public SettingsDialogController(Managers managers, Workspace workspace) {
        this.displaySettingsManager = managers.displaySettings();
        this.backupManager = managers.backups();
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        sizeOptions.put(DisplaySize.NORMAL, normalOptionHBox);
        sizeOptions.put(DisplaySize.LARGE, largeOptionHBox);
        sizeOptions.put(DisplaySize.EXTRA_LARGE, extraLargeOptionHBox);
        themeOptions.put(ColorTheme.LIGHT, lightOptionHBox);
        themeOptions.put(ColorTheme.DARK, darkOptionHBox);
    }

    public void open(Appearance appearance) {
        this.appearance = appearance;
        markSelected(sizeOptions, appearance.displaySize());
        markSelected(themeOptions, appearance.colorTheme());
        showNote(SAVED_NOTE, false);
        showBackupStatus();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        if (CLOSE_KEYS.contains(event.getCode())) {
            workspace.closeDialog();
            event.consume();
        }
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        DisplaySize requestedSize = SIZE_SHORTCUTS.get(keyCode);
        ColorTheme requestedTheme = THEME_SHORTCUTS.get(keyCode);
        if (requestedSize != null) {
            chooseSize(requestedSize);
        } else if (requestedTheme != null) {
            chooseTheme(requestedTheme);
        } else if (keyCode == KeyCode.U) {
            onExportBackupAction();
        } else if (keyCode == KeyCode.R) {
            onRestoreBackupAction();
        } else if (keyCode == KeyCode.A) {
            onShortcutsAction();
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
        workspace.closeDialog();
    }

    @FXML
    private void onShortcutsAction() {
        workspace.openDialog(ShortcutsDialogController.VIEW);
    }

    @FXML
    private void onExportBackupAction() {
        workspace.chooseBackupFolder().ifPresent(this::exportBackup);
    }

    @FXML
    private void onRestoreBackupAction() {
        workspace.chooseBackupFile(backupManager.backupsDirectory()).ifPresent(this::confirmRestore);
    }

    private void exportBackup(Path folder) {
        try {
            Path exportFolder = backupManager.exportTo(folder);
            workspace.showNotice(
                    BannerKind.OK, EXPORT_DONE_TITLE, String.format(EXPORT_DONE_TEXT, exportFolder.getFileName()));
            showBackupStatus();
        } catch (OperationFailedException e) {
            LOG.error(EXPORT_FAILED_LOG_MESSAGE, e);
            workspace.showNotice(BannerKind.DANGER, EXPORT_FAILED_TITLE, EXPORT_FAILED_TEXT);
        }
    }

    private void confirmRestore(Path backupFile) {
        ConfirmRequest request = new ConfirmRequest(
                RESTORE_TITLE,
                Icon.WARNING,
                String.format(RESTORE_MESSAGE, backupFile.getFileName()),
                List.of(),
                new ConfirmChoice(RESTORE_YES, YES_KEYCAP, Set.of(KeyCode.S), ConfirmChoice.DANGER),
                new ConfirmChoice(RESTORE_NO, ENTER_KEYCAP, Set.of(KeyCode.ENTER), ConfirmChoice.HIGHLIGHTED));
        Optional<ConfirmDialogController> confirmDialog = workspace.openDialog(ConfirmDialogController.VIEW);
        confirmDialog.ifPresent(dialog -> dialog.open(request, () -> restoreBackup(backupFile)));
    }

    private void restoreBackup(Path backupFile) {
        try {
            backupManager.restoreFrom(backupFile);
            workspace.exitApplication();
        } catch (InvalidBackupException _) {
            workspace.showNotice(BannerKind.DANGER, RESTORE_INVALID_TITLE, RESTORE_INVALID_TEXT);
        } catch (OperationFailedException e) {
            LOG.error(RESTORE_FAILED_LOG_MESSAGE, e);
            workspace.showNotice(BannerKind.DANGER, RESTORE_FAILED_TITLE, RESTORE_FAILED_TEXT);
        }
    }

    private void showBackupStatus() {
        try {
            ExternalCopyStatus status = backupManager.findExternalCopyStatus();
            backupStatusLabel.setText(describe(status));
            backupStatusLabel.pseudoClassStateChanged(ERROR_PSEUDO_CLASS, status.isOverdue());
        } catch (OperationFailedException e) {
            LOG.error(BACKUP_STATUS_FAILED_LOG_MESSAGE, e);
        }
    }

    private String describe(ExternalCopyStatus status) {
        String description = String.format(BACKUP_DAYS_AGO, status.daysWithoutCopy());
        if (!status.hasCopy()) {
            description = BACKUP_NEVER;
        } else if (status.daysWithoutCopy() < ONE_DAY) {
            description = BACKUP_TODAY;
        } else if (status.daysWithoutCopy() == ONE_DAY) {
            description = BACKUP_YESTERDAY;
        }
        return description;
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
