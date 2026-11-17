package mx.uv.fei.belempointofsale.presentation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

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
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.cash.CashManager;
import mx.uv.fei.belempointofsale.logic.cash.CashStatus;
import mx.uv.fei.belempointofsale.logic.setting.ColorTheme;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySettingsManager;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySize;
import mx.uv.fei.belempointofsale.presentation.BarcodeScanAdapter.ScanOutcome;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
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
    private static final String SCAN_IGNORED_TEXT = "Termina o cierra esta ventana y vuelve a escanear.";
    private static final String CASH_STATUS_FAILED_MESSAGE = "Could not read how much cash should be in the drawer";
    private static final String CASH_IN_DRAWER = "En la caja: %s";
    private static final String CASH_NOT_COUNTED = "Caja sin contar";

    private final DisplaySettingsManager displaySettingsManager;
    private final CashManager cashManager;
    private final Workspace workspace;
    private final BarcodeScanAdapter scanAdapter = new BarcodeScanAdapter(System::currentTimeMillis);
    private final Map<Section, Button> sectionTabs = new EnumMap<>(Section.class);
    private final Map<Section, Label> sectionTabLabels = new EnumMap<>(Section.class);
    private final Map<Section, LoadedView<SectionController>> sectionViews = new EnumMap<>(Section.class);
    private final Deque<OverlayDialog> openDialogs = new ArrayDeque<>();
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
    private BannerView noticeBannerView;

    public MainWindowController(Managers managers, Workspace workspace) {
        this.displaySettingsManager = managers.displaySettings();
        this.cashManager = managers.cash();
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        workspace.attach(this);
        for (Section section : Section.values()) {
            sectionTabsHBox.getChildren().add(createSectionTab(section));
        }
        applyDisplaySize(loadDisplaySize());
        applyColorTheme(loadColorTheme());
        showSection(INITIAL_SECTION);
    }

    public void attachTo(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::dispatchKey);
        scene.addEventFilter(KeyEvent.KEY_TYPED, this::noteTypedCharacter);
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, _ -> restoreFocusLater());
        restoreFocusLater();
    }

    @Override
    public void dispatchKey(KeyEvent event) {
        noticeBannerView.hide();
        Optional<ScanOutcome> scan =
                event.getCode() == KeyCode.ENTER ? scanAdapter.completeOnEnter() : Optional.empty();
        Optional<Section> requestedSection =
                openDialogs.isEmpty() ? Section.ofShortcut(event.getCode()) : Optional.empty();
        if (scan.isPresent()) {
            deliverScan(scan.get());
            event.consume();
        } else if (requestedSection.isPresent()) {
            showSection(requestedSection.get());
            event.consume();
        } else {
            activeTarget().handleKeyPressed(event);
            consumeIfNavigationKey(event);
        }
    }

    @Override
    public void dispatchScan(String barcode) {
        deliverScan(new ScanOutcome(barcode, true));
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
        noticeBannerView.show(kind, title, text);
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
        settingsDialog.ifPresent(dialog -> dialog.open(this, this::popDialog));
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
            if (!openDialogs.isEmpty()) {
                noticeBannerView.show(BannerKind.INFO, SCAN_IGNORED_TITLE, SCAN_IGNORED_TEXT);
            }
        } else if (scan.isValid()) {
            target.handleBarcodeScanned(scan.code());
        } else {
            target.handleScanRejected();
        }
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
        Label shortcutLabel = new Label(section.shortcut().getName());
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
        boolean hasRoomForAllLabels = displaySize == DisplaySize.NORMAL;
        for (Map.Entry<Section, Label> sectionTabLabel : sectionTabLabels.entrySet()) {
            boolean isSelected = sectionTabLabel.getKey() == currentSection;
            setShown(sectionTabLabel.getValue(), hasRoomForAllLabels || isSelected);
        }
        setShown(settingsLabel, hasRoomForAllLabels);
        setShown(cashIndicatorHBox, hasRoomForAllLabels);
    }

    private void setShown(Node node, boolean isShown) {
        node.setVisible(isShown);
        node.setManaged(isShown);
    }
}
