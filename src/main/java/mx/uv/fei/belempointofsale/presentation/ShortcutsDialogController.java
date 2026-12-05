package mx.uv.fei.belempointofsale.presentation;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutKey;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutManager;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutScope;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutTakenException;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.Keycaps;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmChoice;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmRequest;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class ShortcutsDialogController implements OverlayDialog {

    public static final String VIEW = "shortcuts-dialog.fxml";

    private static final PseudoClass SELECTED_PSEUDO_CLASS = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass ERROR_PSEUDO_CLASS = PseudoClass.getPseudoClass("error");
    private static final String GROUP_STYLE_CLASS = "dialog-subtitle";
    private static final String ROW_STYLE_CLASS = "shortcut-row";
    private static final String NAME_STYLE_CLASS = "shortcut-name";
    private static final String HINT_STYLE_CLASS = "dialog-note";
    private static final String KEYCAP_STYLE_CLASS = "keycap";
    private static final Map<ShortcutScope, String> SCOPE_TITLES = Map.of(
            ShortcutScope.EVERYWHERE, "En todas las pantallas",
            ShortcutScope.CHECKOUT, "En Cobrar",
            ShortcutScope.PRODUCTS, "En Productos",
            ShortcutScope.CREDIT, "En Fiado",
            ShortcutScope.CASH, "En Caja");
    private static final Map<ShortcutAction, String> ACTION_NAMES = Map.ofEntries(
            Map.entry(ShortcutAction.OPEN_CHECKOUT, "Ir a Cobrar"),
            Map.entry(ShortcutAction.OPEN_PRODUCTS, "Ir a Productos"),
            Map.entry(ShortcutAction.OPEN_CREDIT, "Ir a Fiado"),
            Map.entry(ShortcutAction.OPEN_CASH, "Ir a Caja"),
            Map.entry(ShortcutAction.OPEN_REPORTS, "Ir a Reportes"),
            Map.entry(ShortcutAction.CHARGE, "Cobrar la venta"),
            Map.entry(ShortcutAction.CANCEL_SALE, "Cancelar la venta"),
            Map.entry(ShortcutAction.HOUSE_USE, "Para la casa"),
            Map.entry(ShortcutAction.CREATE_SCANNED_PRODUCT, "Dar de alta el producto que no se encontró"),
            Map.entry(ShortcutAction.NEW_PRODUCT, "Nuevo producto"),
            Map.entry(ShortcutAction.RECEIVE_PURCHASE, "Recibir pedido"),
            Map.entry(ShortcutAction.IMPORT_PRODUCTS, "Importar desde Excel"),
            Map.entry(ShortcutAction.ADJUST_STOCK, "Ajustar existencias"),
            Map.entry(ShortcutAction.NEW_CUSTOMER, "Cliente nuevo"),
            Map.entry(ShortcutAction.RENAME_CUSTOMER, "Renombrar al cliente"),
            Map.entry(ShortcutAction.SHOW_LAST_CREDIT_SALE, "Ver su última compra fiada"),
            Map.entry(ShortcutAction.WITHDRAW_CASH, "Sacar dinero"),
            Map.entry(ShortcutAction.SHOW_CASH_COUNTS, "Ver todos los conteos"));
    private static final Set<KeyCode> MODIFIER_KEYS = Set.of(
            KeyCode.CONTROL, KeyCode.SHIFT, KeyCode.ALT, KeyCode.ALT_GRAPH, KeyCode.META, KeyCode.COMMAND,
            KeyCode.WINDOWS);
    private static final String WAITING_KEYCAP = "…";
    private static final String NO_HINT = "";
    private static final String CAPTURE_HINT = "Aprieta la tecla nueva. Con Esc se queda como está.";
    private static final String INVALID_HINT =
            "Esa tecla no se puede usar. Prueba de F1 a F12, o Ctrl con una letra (menos A, C, F, V, X y Z).";
    private static final String TAKEN_HINT = "%s ya es de «%s». Aprieta otra tecla, o cambia primero esa.";
    private static final String SAVED_HINT = "Guardado. Ya funciona en toda la app.";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the chosen shortcut";
    private static final String RESET_FAILED_MESSAGE = "Could not reset the shortcuts";
    private static final String RESET_TITLE = "¿Volver a los atajos de fábrica?";
    private static final String RESET_MESSAGE = "Se quitan las teclas que elegiste y todo vuelve a como venía.";
    private static final String RESET_YES = "Sí, volver";
    private static final String RESET_NO = "No, dejar así";
    private static final String YES_KEYCAP = "S";
    private static final String ENTER_KEYCAP = "Enter";
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;

    private final ShortcutManager shortcutManager;
    private final Workspace workspace;
    private final List<ShortcutAction> actions = List.of(ShortcutAction.values());
    private final Map<ShortcutAction, HBox> rows = new EnumMap<>(ShortcutAction.class);
    private final Map<ShortcutAction, Label> keycapLabels = new EnumMap<>(ShortcutAction.class);
    private final Map<ShortcutAction, Label> hintLabels = new EnumMap<>(ShortcutAction.class);
    private int selectedIndex;
    private boolean isCapturing;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private VBox rowsVBox;
    @FXML
    private ActionButton resetActionButton;

    public ShortcutsDialogController(Managers managers, Workspace workspace) {
        this.shortcutManager = managers.shortcuts();
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        ShortcutScope lastScope = null;
        for (ShortcutAction action : actions) {
            if (action.scope() != lastScope) {
                Label groupLabel = new Label(SCOPE_TITLES.get(action.scope()));
                groupLabel.getStyleClass().add(GROUP_STYLE_CLASS);
                rowsVBox.getChildren().add(groupLabel);
                lastScope = action.scope();
            }
            rowsVBox.getChildren().add(createRow(action));
        }
        showKeys(NO_HINT, false);
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        if (isCapturing) {
            captureKey(event);
        } else {
            navigate(event.getCode());
        }
        event.consume();
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        if (isCapturing) {
            showKeys(INVALID_HINT, true);
        } else if (keyCode == KeyCode.R) {
            onResetAction();
        }
    }

    @FXML
    private void onResetAction() {
        if (shortcutManager.current().isChanged()) {
            ConfirmRequest request = new ConfirmRequest(
                    RESET_TITLE,
                    Icon.WARNING,
                    RESET_MESSAGE,
                    List.of(),
                    new ConfirmChoice(RESET_YES, YES_KEYCAP, Set.of(KeyCode.S), ConfirmChoice.DANGER),
                    new ConfirmChoice(RESET_NO, ENTER_KEYCAP, Set.of(KeyCode.ENTER), ConfirmChoice.HIGHLIGHTED));
            Optional<ConfirmDialogController> confirmDialog = workspace.openDialog(ConfirmDialogController.VIEW);
            confirmDialog.ifPresent(dialog -> dialog.open(request, this::resetAll));
        }
    }

    @FXML
    private void onCloseAction() {
        workspace.closeDialog();
    }

    private void navigate(KeyCode keyCode) {
        switch (keyCode) {
            case DOWN -> select(selectedIndex + NEXT);
            case UP -> select(selectedIndex + PREVIOUS);
            case ENTER -> startCapture();
            case ESCAPE -> workspace.closeDialog();
            default -> showKeys(NO_HINT, false);
        }
    }

    private void captureKey(KeyEvent event) {
        Optional<ShortcutKey> pressedKey = Keycaps.keyOf(event);
        if (event.getCode() == KeyCode.ESCAPE) {
            isCapturing = false;
            showKeys(NO_HINT, false);
        } else if (pressedKey.isPresent()) {
            assign(pressedKey.get());
        } else if (!MODIFIER_KEYS.contains(event.getCode())) {
            showKeys(INVALID_HINT, true);
        }
    }

    private void assign(ShortcutKey key) {
        ShortcutAction action = actions.get(selectedIndex);
        try {
            shortcutManager.assign(action, key);
            isCapturing = false;
            showKeys(SAVED_HINT, false);
        } catch (ShortcutTakenException e) {
            showKeys(String.format(TAKEN_HINT, Keycaps.of(key), ACTION_NAMES.get(e.holder())), true);
        } catch (OperationFailedException e) {
            isCapturing = false;
            showKeys(NO_HINT, false);
            workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
        }
    }

    private void resetAll() {
        try {
            shortcutManager.resetAll();
            showKeys(NO_HINT, false);
        } catch (OperationFailedException e) {
            workspace.reportFailure(RESET_FAILED_MESSAGE, e);
        }
    }

    private void select(int index) {
        selectedIndex = Math.clamp(index, 0, actions.size() - 1);
        showKeys(NO_HINT, false);
        Platform.runLater(() -> dialogFrame.reveal(rows.get(actions.get(selectedIndex))));
    }

    private void startCapture() {
        isCapturing = true;
        showKeys(CAPTURE_HINT, false);
    }

    private void startCaptureOf(ShortcutAction action) {
        selectedIndex = actions.indexOf(action);
        startCapture();
    }

    private void showKeys(String selectedHint, boolean isError) {
        ShortcutAction selectedAction = actions.get(selectedIndex);
        for (ShortcutAction action : actions) {
            boolean isSelected = action == selectedAction;
            String keycap = Keycaps.of(shortcutManager.current().keyOf(action));
            String hint = isSelected ? selectedHint : NO_HINT;
            Label hintLabel = hintLabels.get(action);
            rows.get(action).pseudoClassStateChanged(SELECTED_PSEUDO_CLASS, isSelected);
            keycapLabels.get(action).setText(isSelected && isCapturing ? WAITING_KEYCAP : keycap);
            hintLabel.setText(hint);
            hintLabel.pseudoClassStateChanged(ERROR_PSEUDO_CLASS, isError);
            hintLabel.setVisible(!hint.isEmpty());
            hintLabel.setManaged(!hint.isEmpty());
        }
        resetActionButton.setDisable(!shortcutManager.current().isChanged());
    }

    private HBox createRow(ShortcutAction action) {
        Label nameLabel = new Label(ACTION_NAMES.get(action));
        nameLabel.getStyleClass().add(NAME_STYLE_CLASS);
        Label hintLabel = new Label();
        hintLabel.getStyleClass().add(HINT_STYLE_CLASS);
        hintLabel.setWrapText(true);
        Label keycapLabel = new Label();
        keycapLabel.getStyleClass().add(KEYCAP_STYLE_CLASS);
        VBox texts = new VBox(nameLabel, hintLabel);
        texts.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texts, Priority.ALWAYS);
        HBox row = new HBox(texts, keycapLabel);
        row.getStyleClass().add(ROW_STYLE_CLASS);
        row.setOnMouseClicked(_ -> startCaptureOf(action));
        rows.put(action, row);
        keycapLabels.put(action, keycapLabel);
        hintLabels.put(action, hintLabel);
        return row;
    }
}
