package mx.uv.fei.belempointofsale.presentation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;
import javafx.util.Duration;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.backup.BackupManager;
import mx.uv.fei.belempointofsale.logic.backup.ExternalCopyStatus;
import mx.uv.fei.belempointofsale.logic.cash.CashManager;
import mx.uv.fei.belempointofsale.logic.cash.CashStatus;
import mx.uv.fei.belempointofsale.logic.setting.ColorTheme;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySettingsManager;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySize;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutKey;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutManager;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutMap;
import mx.uv.fei.belempointofsale.presentation.BarcodeScanAdapter.ScanOutcome;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.Keycaps;
import mx.uv.fei.belempointofsale.presentation.control.ToastStack;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class MainWindowController implements WorkspaceShell, Appearance {

    private static final Logger LOG = LoggerFactory.getLogger(MainWindowController.class);
    private static final PseudoClass SELECTED_PSEUDO_CLASS = PseudoClass.getPseudoClass("selected");
    private static final String SETTINGS_DIALOG_VIEW = "settings-dialog.fxml";
    private static final String SECTION_TAB_STYLE_CLASS = "section-tab";
    private static final String SECTION_TAB_CONTENT_STYLE_CLASS = "section-tab-content";
    private static final String SECTION_TAB_LABEL_STYLE_CLASS = "section-tab-label";
    private static final String KEYCAP_STYLE_CLASS = "keycap";
    private static final String COMPACT_STYLE_CLASS = "compact";
    private static final String STRIP_STYLE_CLASS = "strip";
    private static final String DARK_THEME_STYLE_CLASS = "dark-theme";
    private static final String DIALOG_VEIL_STYLE_CLASS = "dialog-veil";
    private static final double SECTION_TAB_ICON_SIZE = 22;
    private static final Section INITIAL_SECTION = Section.CHECKOUT;
    private static final char FIRST_PRINTABLE_CHARACTER = ' ';
    private static final char DELETE_CHARACTER = 127;
    private static final String DISPLAY_SIZE_LOAD_FAILED_MESSAGE = "Could not load the display size; using the default";
    private static final String COLOR_THEME_LOAD_FAILED_MESSAGE = "Could not load the color theme; using the default";
    private static final String VIEW_LOAD_FAILED_MESSAGE = "Could not show the view ";
    private static final String SCAN_IGNORED_TITLE = "Se ignoró una lectura del lector";
    private static final String SCAN_IGNORED_TEXT = "Aquí no se usa el lector. Ve a Cobrar (%s) para vender.";
    private static final String SHORTCUTS_LOAD_FAILED_MESSAGE = "Could not load the shortcuts; using the defaults";
    private static final String NO_TEXT = "";
    private static final String SCAN_IGNORED_IN_DIALOG_TEXT = "Termina o cierra esta ventana y vuelve a escanear.";
    private static final Set<KeyCode> KEYS_WITHOUT_REPEAT =
            Set.of(KeyCode.ENTER, KeyCode.DELETE, KeyCode.ESCAPE, KeyCode.SPACE);
    private static final Set<KeyCode> KEYPAD_DIGITS = Set.of(
            KeyCode.NUMPAD0, KeyCode.NUMPAD1, KeyCode.NUMPAD2, KeyCode.NUMPAD3, KeyCode.NUMPAD4,
            KeyCode.NUMPAD5, KeyCode.NUMPAD6, KeyCode.NUMPAD7, KeyCode.NUMPAD8, KeyCode.NUMPAD9);
    private static final long SHORTCUT_DELAY_MILLIS = 60;
    private static final Duration BACKUP_CHECK_INTERVAL = Duration.hours(1);
    private static final String BACKUP_FAILED_LOG_MESSAGE = "Could not save the automatic copy of the database";
    private static final String BACKUP_FAILED_TITLE = "No se pudo guardar la copia de seguridad de hoy";
    private static final String BACKUP_FAILED_TEXT =
            "Puedes seguir vendiendo. Avisa a quien instaló el programa para que revise el disco.";
    private static final String BACKUP_STATUS_FAILED_LOG_MESSAGE = "Could not read the state of the external backup";
    private static final String BACKUP_DUE_TITLE = "Hace %d días que no se guarda un respaldo en una USB";
    private static final String BACKUP_NEVER_TITLE = "Todavía no se ha guardado ningún respaldo en una USB";
    private static final String BACKUP_DUE_TEXT =
            "Conecta la memoria, abre Configuración (Ctrl + ,) y elige «Respaldar a USB».";
    private static final String CASH_STATUS_FAILED_MESSAGE = "Could not read how much cash should be in the drawer";
    private static final String CASH_IN_DRAWER = "En la caja: %s";
    private static final String CASH_NOT_COUNTED = "Caja sin contar";

    private final DisplaySettingsManager displaySettingsManager;
    private final CashManager cashManager;
    private final BackupManager backupManager;
    private final ShortcutManager shortcutManager;
    private final Workspace workspace;
    private final BarcodeScanAdapter scanAdapter = new BarcodeScanAdapter(System::currentTimeMillis);
    private final Map<Section, Button> sectionTabs = new EnumMap<>(Section.class);
    private final Map<Section, Label> sectionTabLabels = new EnumMap<>(Section.class);
    private final Map<Section, Label> sectionTabKeycaps = new EnumMap<>(Section.class);
    private final Map<Section, LoadedView<SectionController>> sectionViews = new EnumMap<>(Section.class);
    private final Deque<OverlayDialog> openDialogs = new ArrayDeque<>();
    private final Set<KeyCode> heldKeys = EnumSet.noneOf(KeyCode.class);
    private final PauseTransition shortcutDelay = new PauseTransition(Duration.millis(SHORTCUT_DELAY_MILLIS));
    private final Timeline backupTimeline =
            new Timeline(new KeyFrame(BACKUP_CHECK_INTERVAL, _ -> saveMissingDailyCopy()));
    private KeyboardTarget shortcutTarget;
    private KeyCode pendingShortcut;
    private long lastPlainKeyMillis;
    private Section currentSection = INITIAL_SECTION;
    private DisplaySize displaySize = DisplaySize.NORMAL;
    private ColorTheme colorTheme = ColorTheme.LIGHT;

    @FXML
    private ScaledPane rootScaledPane;
    @FXML
    private StackPane layersStackPane;
    @FXML
    private HBox sectionTabsHBox;
    @FXML
    private HBox cashIndicatorHBox;
    @FXML
    private Label cashIndicatorLabel;
    @FXML
    private Label settingsLabel;
    @FXML
    private StackPane sectionContentStackPane;
    @FXML
    private StackPane dialogLayerStackPane;
    @FXML
    private ToastStack toastStack;
    @FXML
    private HBox numLockIndicatorHBox;

    public MainWindowController(Managers managers, Workspace workspace) {
        this.displaySettingsManager = managers.displaySettings();
        this.cashManager = managers.cash();
        this.backupManager = managers.backups();
        this.shortcutManager = managers.shortcuts();
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        workspace.attach(this);
        loadShortcuts();
        for (Section section : Section.values()) {
            sectionTabsHBox.getChildren().add(createSectionTab(section));
        }
        applyDisplaySize(loadDisplaySize());
        applyColorTheme(loadColorTheme());
        showSection(INITIAL_SECTION);
    }

    public void attachTo(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::dispatchKey);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, this::releaseKey);
        scene.addEventFilter(KeyEvent.KEY_TYPED, this::noteTypedCharacter);
        scene.windowProperty().addListener((_, _, window) -> watchFocusOf(window));
        shortcutDelay.setOnFinished(_ -> firePendingShortcut());
        backupTimeline.setCycleCount(Animation.INDEFINITE);
        backupTimeline.play();
        Platform.runLater(this::saveOpeningCopy);
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, _ -> restoreFocusLater());
        restoreFocusLater();
    }

    @Override
    public void pushDialog(LoadedView<? extends OverlayDialog> dialog) {
        StackPane veil = new StackPane(dialog.root());
        veil.getStyleClass().add(DIALOG_VEIL_STYLE_CLASS);
        openDialogs.push(dialog.controller());
        dialogLayerStackPane.getChildren().add(veil);
        dialogLayerStackPane.setVisible(true);
        veil.applyCss();
        veil.layout();
        refreshCashIndicatorLater();
        restoreFocusLater();
    }

    @Override
    public void popDialog() {
        if (!openDialogs.isEmpty()) {
            openDialogs.pop();
            dialogLayerStackPane.getChildren().removeLast();
            dialogLayerStackPane.setVisible(!openDialogs.isEmpty());
            if (openDialogs.isEmpty()) {
                refreshTabKeycaps();
                sectionViews.get(currentSection).controller().activate();
            }
            refreshCashIndicatorLater();
            restoreFocusLater();
        }
    }

    @Override
    public void showSection(Section section) {
        currentSection = section;
        for (Map.Entry<Section, Button> sectionTab : sectionTabs.entrySet()) {
            boolean isSelected = sectionTab.getKey() == section;
            sectionTab.getValue().pseudoClassStateChanged(SELECTED_PSEUDO_CLASS, isSelected);
        }
        refreshLabelVisibility();
        showSectionContent(section);
        refreshCashIndicatorLater();
        restoreFocusLater();
    }

    @Override
    public void showNotice(BannerKind kind, String title, String text) {
        toastStack.show(kind, title, text);
    }

    @Override
    public void showStickyNotice(BannerKind kind, String title, String text) {
        toastStack.showSticky(kind, title, text);
    }

    @Override
    public Window window() {
        return rootScaledPane.getScene().getWindow();
    }

    @Override
    public DisplaySize displaySize() {
        return displaySize;
    }

    @Override
    public ColorTheme colorTheme() {
        return colorTheme;
    }

    @Override
    public void applyDisplaySize(DisplaySize newDisplaySize) {
        displaySize = newDisplaySize;
        rootScaledPane.setScale(newDisplaySize.scale());
        toggleStyleClass(layersStackPane, COMPACT_STYLE_CLASS, newDisplaySize != DisplaySize.NORMAL);
        toggleStyleClass(layersStackPane, STRIP_STYLE_CLASS, newDisplaySize == DisplaySize.EXTRA_LARGE);
        refreshLabelVisibility();
    }

    @Override
    public void applyColorTheme(ColorTheme newColorTheme) {
        colorTheme = newColorTheme;
        toggleStyleClass(rootScaledPane, DARK_THEME_STYLE_CLASS, newColorTheme == ColorTheme.DARK);
    }

    @FXML
    private void onSettingsAction() {
        Optional<SettingsDialogController> settingsDialog = workspace.openDialog(SETTINGS_DIALOG_VIEW);
        settingsDialog.ifPresent(dialog -> dialog.open(this));
    }

    private void dispatchKey(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isGuardedFromRepeat = keyCode.isFunctionKey()
                || KEYS_WITHOUT_REPEAT.contains(keyCode)
                || Keycaps.keyOf(event).isPresent();
        if (isGuardedFromRepeat && !heldKeys.add(keyCode)) {
            event.consume();
        } else if (keyCode == KeyCode.ESCAPE && toastStack.dismissSticky()) {
            event.consume();
        } else {
            dispatchFreshKey(event);
        }
    }

    private void dispatchFreshKey(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        Optional<ScanOutcome> scan = keyCode == KeyCode.ENTER
                ? scanAdapter.completeOnEnter(activeTarget().canAcceptScans())
                : Optional.empty();
        ShortcutMap shortcuts = shortcutManager.current();
        Optional<ShortcutKey> pressedKey = openDialogs.isEmpty() ? Keycaps.keyOf(event) : Optional.empty();
        Optional<ShortcutAction> requestedAction =
                pressedKey.flatMap(key -> shortcuts.findAction(currentSection.shortcutScope(), key));
        boolean isUnusedDefault = pressedKey
                .filter(key -> shortcuts.isDefaultLeftUnused(currentSection.shortcutScope(), key))
                .isPresent();
        if (scan.isPresent()) {
            shortcutDelay.stop();
            deliverScan(scan.get());
            event.consume();
        } else if (requestedAction.isPresent()) {
            runShortcut(requestedAction.get());
            event.consume();
        } else if (isUnusedDefault) {
            event.consume();
        } else if (keyCode == KeyCode.COMMA && event.isShortcutDown() && openDialogs.isEmpty()) {
            onSettingsAction();
            event.consume();
        } else if (isPlainCharacterKey(event)) {
            deferShortcut(keyCode);
        } else {
            activeTarget().handleKeyPressed(event);
            consumeIfNavigationKey(event);
        }
    }

    private void runShortcut(ShortcutAction action) {
        Optional<Section> requestedSection = Section.openedBy(action);
        if (requestedSection.isPresent()) {
            showSection(requestedSection.get());
        } else {
            KeyCode defaultKeyCode = Keycaps.keyCodeOf(action.defaultKey());
            activeTarget().handleKeyPressed(
                    new KeyEvent(KeyEvent.KEY_PRESSED, NO_TEXT, NO_TEXT, defaultKeyCode, false, false, false, false));
        }
    }

    private void loadShortcuts() {
        try {
            shortcutManager.load();
        } catch (OperationFailedException e) {
            LOG.error(SHORTCUTS_LOAD_FAILED_MESSAGE, e);
        }
    }

    private void refreshTabKeycaps() {
        ShortcutMap shortcuts = shortcutManager.current();
        for (Map.Entry<Section, Label> tabKeycap : sectionTabKeycaps.entrySet()) {
            tabKeycap.getValue().setText(Keycaps.of(shortcuts.keyOf(tabKeycap.getKey().openAction())));
        }
    }

    private boolean isPlainCharacterKey(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isCharacterKey = keyCode.isLetterKey() || keyCode.isDigitKey() || KEYPAD_DIGITS.contains(keyCode);
        return isCharacterKey && !event.isShortcutDown() && !event.isControlDown() && !event.isAltDown();
    }

    private void deferShortcut(KeyCode keyCode) {
        long nowMillis = System.currentTimeMillis();
        boolean isPartOfBurst = nowMillis - lastPlainKeyMillis <= SHORTCUT_DELAY_MILLIS;
        lastPlainKeyMillis = nowMillis;
        shortcutDelay.stop();
        if (!isPartOfBurst) {
            pendingShortcut = keyCode;
            shortcutTarget = activeTarget();
            shortcutDelay.playFromStart();
        }
    }

    private void firePendingShortcut() {
        if (shortcutTarget == activeTarget()) {
            shortcutTarget.handleShortcutKey(pendingShortcut);
        }
    }

    private void releaseKey(KeyEvent event) {
        heldKeys.remove(event.getCode());
        if (event.getCode() == KeyCode.NUM_LOCK) {
            Platform.runLater(this::refreshNumLockIndicator);
        }
    }

    private void watchFocusOf(Window window) {
        if (window != null) {
            window.focusedProperty().addListener((_, _, _) -> onWindowFocusChanged());
        }
    }

    private void onWindowFocusChanged() {
        heldKeys.clear();
        refreshNumLockIndicator();
    }

    private void refreshNumLockIndicator() {
        boolean isNumLockOff = !Platform.isKeyLocked(KeyCode.NUM_LOCK).orElse(true);
        setShown(numLockIndicatorHBox, isNumLockOff);
    }

    private void saveOpeningCopy() {
        refreshNumLockIndicator();
        try {
            backupManager.saveDailyCopy();
            remindExternalCopy();
        } catch (OperationFailedException e) {
            LOG.error(BACKUP_FAILED_LOG_MESSAGE, e);
            toastStack.showSticky(BannerKind.DANGER, BACKUP_FAILED_TITLE, BACKUP_FAILED_TEXT);
        }
    }

    private void saveMissingDailyCopy() {
        try {
            backupManager.saveDailyCopyIfMissing();
        } catch (OperationFailedException e) {
            LOG.error(BACKUP_FAILED_LOG_MESSAGE, e);
            toastStack.showSticky(BannerKind.DANGER, BACKUP_FAILED_TITLE, BACKUP_FAILED_TEXT);
        }
    }

    private void remindExternalCopy() {
        try {
            ExternalCopyStatus status = backupManager.findExternalCopyStatus();
            if (status.isOverdue()) {
                String title = status.hasCopy()
                        ? String.format(BACKUP_DUE_TITLE, status.daysWithoutCopy())
                        : BACKUP_NEVER_TITLE;
                toastStack.showSticky(BannerKind.WARNING, title, BACKUP_DUE_TEXT);
            }
        } catch (OperationFailedException e) {
            LOG.error(BACKUP_STATUS_FAILED_LOG_MESSAGE, e);
        }
    }

    private void noteTypedCharacter(KeyEvent event) {
        String typedText = event.getCharacter();
        boolean isPrintable = typedText.length() == 1
                && typedText.charAt(0) >= FIRST_PRINTABLE_CHARACTER
                && typedText.charAt(0) != DELETE_CHARACTER;
        if (isPrintable && !event.isShortcutDown()) {
            scanAdapter.noteCharacter(typedText.charAt(0), rootScaledPane.getScene().getFocusOwner());
        }
    }

    private void deliverScan(ScanOutcome scan) {
        KeyboardTarget target = activeTarget();
        if (!target.canAcceptScans()) {
            toastStack.show(
                    BannerKind.INFO,
                    SCAN_IGNORED_TITLE,
                    openDialogs.isEmpty() ? scanIgnoredText() : SCAN_IGNORED_IN_DIALOG_TEXT);
        } else if (scan.isValid()) {
            target.handleBarcodeScanned(scan.code());
        } else {
            target.handleScanRejected();
        }
    }

    private String scanIgnoredText() {
        ShortcutKey checkoutKey = shortcutManager.current().keyOf(ShortcutAction.OPEN_CHECKOUT);
        return String.format(SCAN_IGNORED_TEXT, Keycaps.of(checkoutKey));
    }

    private void refreshCashIndicatorLater() {
        Platform.runLater(this::refreshCashIndicator);
    }

    private void refreshCashIndicator() {
        try {
            String cashText = cashManager.findStatus()
                    .map(CashStatus::expectedCents)
                    .map(Formats::money)
                    .map(money -> String.format(CASH_IN_DRAWER, money))
                    .orElse(CASH_NOT_COUNTED);
            cashIndicatorLabel.setText(cashText);
        } catch (OperationFailedException e) {
            LOG.error(CASH_STATUS_FAILED_MESSAGE, e);
        }
    }

    private void consumeIfNavigationKey(KeyEvent event) {
        if (event.getCode() == KeyCode.TAB || event.getCode().isFunctionKey()) {
            event.consume();
        }
    }

    private KeyboardTarget activeTarget() {
        return openDialogs.isEmpty() ? sectionViews.get(currentSection).controller() : openDialogs.peek();
    }

    private void restoreFocusLater() {
        Platform.runLater(this::restoreFocus);
    }

    private void restoreFocus() {
        activeTarget().restoreFocus();
        if (!openDialogs.isEmpty() && !openDialogs.peek().shouldKeepBackgroundFocus()) {
            Node topDialog = dialogLayerStackPane.getChildren().getLast();
            if (!isInside(rootScaledPane.getScene().getFocusOwner(), topDialog)) {
                topDialog.requestFocus();
            }
        }
    }

    private boolean isInside(Node node, Node ancestor) {
        boolean isInside = false;
        Node current = node;
        while (current != null) {
            isInside = isInside || current == ancestor;
            current = current.getParent();
        }
        return isInside;
    }

    private Button createSectionTab(Section section) {
        IconView iconView = new IconView();
        iconView.setIcon(section.icon());
        iconView.setSize(SECTION_TAB_ICON_SIZE);
        Label titleLabel = new Label(section.title());
        titleLabel.getStyleClass().add(SECTION_TAB_LABEL_STYLE_CLASS);
        Label shortcutLabel = new Label(Keycaps.of(shortcutManager.current().keyOf(section.openAction())));
        sectionTabKeycaps.put(section, shortcutLabel);
        shortcutLabel.getStyleClass().add(KEYCAP_STYLE_CLASS);
        HBox content = new HBox(iconView, titleLabel, shortcutLabel);
        content.getStyleClass().add(SECTION_TAB_CONTENT_STYLE_CLASS);
        Button sectionTab = new Button();
        sectionTab.setGraphic(content);
        sectionTab.setAccessibleText(section.title());
        sectionTab.getStyleClass().setAll(SECTION_TAB_STYLE_CLASS);
        sectionTab.setOnAction(_ -> showSection(section));
        sectionTabs.put(section, sectionTab);
        sectionTabLabels.put(section, titleLabel);
        return sectionTab;
    }

    private DisplaySize loadDisplaySize() {
        DisplaySize storedDisplaySize = DisplaySize.NORMAL;
        try {
            storedDisplaySize = displaySettingsManager.loadDisplaySize();
        } catch (OperationFailedException e) {
            LOG.error(DISPLAY_SIZE_LOAD_FAILED_MESSAGE, e);
        }
        return storedDisplaySize;
    }

    private ColorTheme loadColorTheme() {
        ColorTheme storedColorTheme = ColorTheme.LIGHT;
        try {
            storedColorTheme = displaySettingsManager.loadColorTheme();
        } catch (OperationFailedException e) {
            LOG.error(COLOR_THEME_LOAD_FAILED_MESSAGE, e);
        }
        return storedColorTheme;
    }

    private void toggleStyleClass(Node node, String styleClass, boolean isActive) {
        node.getStyleClass().remove(styleClass);
        if (isActive) {
            node.getStyleClass().add(styleClass);
        }
    }

    private void showSectionContent(Section section) {
        try {
            if (!sectionViews.containsKey(section)) {
                sectionViews.put(section, workspace.loadSection(section));
            }
            LoadedView<SectionController> sectionView = sectionViews.get(section);
            sectionContentStackPane.getChildren().setAll(sectionView.root());
            sectionView.controller().activate();
        } catch (ViewLoadException e) {
            workspace.reportFailure(VIEW_LOAD_FAILED_MESSAGE + section, e);
        }
    }

    private void refreshLabelVisibility() {
        boolean hasRoomForTabNames = displaySize != DisplaySize.EXTRA_LARGE;
        boolean hasRoomForAllLabels = displaySize == DisplaySize.NORMAL;
        for (Map.Entry<Section, Label> sectionTabLabel : sectionTabLabels.entrySet()) {
            boolean isSelected = sectionTabLabel.getKey() == currentSection;
            setShown(sectionTabLabel.getValue(), hasRoomForTabNames || isSelected);
        }
        setShown(settingsLabel, hasRoomForAllLabels);
        setShown(cashIndicatorHBox, hasRoomForAllLabels);
    }

    private void setShown(Node node, boolean isShown) {
        node.setVisible(isShown);
        node.setManaged(isShown);
    }
}
