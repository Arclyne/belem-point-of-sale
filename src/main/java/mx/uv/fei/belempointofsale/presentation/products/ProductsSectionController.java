package mx.uv.fei.belempointofsale.presentation.products;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP_NEUTRAL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.DETAIL_HEAD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.DETAIL_NAMES;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_ROW_COMPACT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.NOWRAP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PANEL_EMPTY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PRIMARY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN_LINE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MARKER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_NUMBER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_PRICE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_STOCK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SHORTENS;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.STAT_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.STAT_VALUE_LARGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T13;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T14;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T21;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_INK;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;
import mx.uv.fei.belempointofsale.logic.barcode.Barcode;
import mx.uv.fei.belempointofsale.logic.barcode.InvalidBarcodeException;
import mx.uv.fei.belempointofsale.logic.product.ProductFilter;
import mx.uv.fei.belempointofsale.logic.product.ProductSearch;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.logic.text.SearchText;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.SectionController;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.ChoiceBar;
import mx.uv.fei.belempointofsale.presentation.control.Keycaps;
import mx.uv.fei.belempointofsale.presentation.control.ListViews;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.RowState;
import mx.uv.fei.belempointofsale.presentation.control.StatTile;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmChoice;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmRequest;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


public final class ProductsSectionController implements SectionController {

    private static final List<String> FILTER_TITLES = List.of("Todos", "Por agotarse", "Desactivados");
    private static final List<ProductFilter> FILTERS =
            List.of(ProductFilter.ALL, ProductFilter.LOW_STOCK, ProductFilter.INACTIVE);
    private static final Pattern TYPED_BARCODE = Pattern.compile("\\d{8,13}");
    private static final long NO_PRODUCT = 0;
    private static final int FIRST_ROW = 0;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final double ROW_PHOTO_SIZE = 36;
    private static final double DETAIL_PHOTO_SIZE = 96;
    private static final double MARKER_SIZE = 22;
    private static final double CHIP_ICON_SIZE = 14;
    private static final double EMPTY_ICON_SIZE = 44;
    private static final String NOTHING = "";
    private static final String SEPARATOR = " · ";
    private static final String LIST_TITLE = "Producto · %s";
    private static final String PRODUCT_SINGULAR = "producto";
    private static final String PRODUCT_PLURAL = "productos";
    private static final String EACH = "c/u";
    private static final String PER_KILO = "por kg";
    private static final String PER_PIECE = "por pieza";
    private static final String CHIP_LOW = "Por agotarse";
    private static final String CHIP_OUT = "Sin existencias";
    private static final String CHIP_INACTIVE = "Desactivado";
    private static final String NO_MATCH_TITLE = "Ningún producto coincide con «%s»";
    private static final String NO_MATCH_TEXT = "Revisa el nombre o da de alta uno nuevo con %s";
    private static final String NO_LOW_STOCK_TITLE = "Ningún producto está por agotarse";
    private static final String NO_INACTIVE_TITLE = "No hay productos desactivados";
    private static final String NO_PRODUCTS_TITLE = "Todavía no hay productos";
    private static final String NO_PRODUCTS_TEXT = "Da de alta el primero con F6 o importa tu lista de Excel con F8";
    private static final String NO_SELECTION = "Elige un producto de la lista para ver su ficha.";
    private static final String NO_BARCODE = "Sin código de barras";
    private static final String PRICE = "Precio";
    private static final String COST = "Costo";
    private static final String NO_COST = "—";
    private static final String COST_MISSING = "sin capturar";
    private static final String PROFIT = "ganas %s (%d %%)";
    private static final String LOSS = "pierdes %s";
    private static final String STOCK = "Existencias";
    private static final String STOCK_OUT = "Se acabó";
    private static final String MINIMUM = "Mínimo";
    private static final String MINIMUM_NOTE = "avisa al llegar aquí";
    private static final String EDIT = "Editar";
    private static final String ADJUST = "Ajustar";
    private static final String ACTIVATE = "Activar de nuevo";
    private static final String ACTIVATE_TITLE = "¿Activar «%s» de nuevo?";
    private static final String ACTIVATE_MESSAGE = "Vuelve a salir al cobrar, con el precio y las existencias que tenía.";
    private static final String ACTIVATE_YES = "Sí, activar";
    private static final String ACTIVATE_NO = "No";
    private static final String INACTIVE_TITLE = "Producto desactivado";
    private static final String INACTIVE_TEXT = "No sale al cobrar. Sus ventas se conservan.";
    private static final String UNKNOWN_BARCODE_TITLE = "No hay ningún producto con el código %s";
    private static final String CREATE_WITH_BARCODE = "Darlo de alta con este código";
    private static final String INVALID_BARCODE_TITLE = "El código leído no es válido";
    private static final String INVALID_BARCODE_TEXT = "Vuelve a escanearlo.";
    private static final String IMPORTED_NOTE = "Se importaron %s";
    private static final String CREATED_NOTE = "Se dio de alta «%s»";
    private static final String UPDATED_NOTE = "Se guardaron los cambios de «%s»";
    private static final String DEACTIVATED_NOTE = "«%s» quedó desactivado";
    private static final String DEACTIVATED_TEXT = "Lo encuentras en «Desactivados».";
    private static final String ACTIVATED_NOTE = "«%s» está activo otra vez";
    private static final String ACTIVATED_TEXT = "Ya sale al cobrar.";
    private static final String PURCHASE_NOTE = "Pedido%s guardado";
    private static final String PURCHASE_FROM = " de %s";
    private static final String PURCHASE_TEXT = "%s · total %s. Ya se sumaron las existencias.";
    private static final String PURCHASE_PAID_TEXT = " Se anotó que salió %s de la caja.";
    private static final String PAID_TITLE = "¿Pagaste el pedido con dinero de la caja?";
    private static final String PAID_MESSAGE =
            "El pedido%s fue de %s. Si lo pagaste con lo de la caja, la app lo anota como dinero que salió.";
    private static final String PAID_YES = "Sí, de la caja";
    private static final String PAID_NO = "No";
    private static final String PAID_NOTE = "Pedido%s";
    private static final String ENTER = "Enter";
    private static final String YES_KEYCAP = "S";
    private static final String NO_KEYCAP = "N";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the products";
    private static final String ACTIVATE_FAILED_MESSAGE = "Could not activate the product";
    private static final String CASH_FAILED_MESSAGE = "Could not record the purchase paid from the cash drawer";

    private final Managers managers;
    private final Workspace workspace;
    private List<ProductDTO> products = List.of();
    private String unknownBarcode = NOTHING;

    @FXML
    private TextField searchTextField;
    @FXML
    private IconView searchIconView;
    @FXML
    private ChoiceBar filterChoiceBar;
    @FXML
    private BannerView noteBannerView;
    @FXML
    private Label listTitleLabel;
    @FXML
    private ListView<ProductDTO> productsListView;
    @FXML
    private VBox emptyStateVBox;
    @FXML
    private IconView emptyIconView;
    @FXML
    private Label emptyTitleLabel;
    @FXML
    private Label emptyTextLabel;
    @FXML
    private HBox selectionActionsHBox;
    @FXML
    private VBox detailPanelVBox;

    @FXML
    private ActionButton importActionButton;
    @FXML
    private ActionButton receiveActionButton;
    @FXML
    private ActionButton newProductActionButton;

    public ProductsSectionController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        filterChoiceBar.setOptions(FILTER_TITLES);
        filterChoiceBar.setOnChoice(_ -> refresh(NO_PRODUCT));
        ListViews.install(productsListView, this::buildRow);
        productsListView.getSelectionModel().selectedItemProperty().addListener((_, _, _) -> showSelection());
        searchTextField.textProperty().addListener((_, _, _) -> onSearchEdited());
    }

    @Override
    public void activate() {
        importActionButton.setShortcut(keycap(ShortcutAction.IMPORT_PRODUCTS));
        receiveActionButton.setShortcut(keycap(ShortcutAction.RECEIVE_PURCHASE));
        newProductActionButton.setShortcut(keycap(ShortcutAction.NEW_PRODUCT));
        long selectedId = selectedProduct().map(ProductDTO::id).orElse(NO_PRODUCT);
        loadProducts();
        refresh(selectedId);
    }

    @Override
    public void restoreFocus() {
        searchTextField.requestFocus();
    }

    @Override
    public boolean canAcceptScans() {
        return true;
    }

    @Override
    public void handleBarcodeScanned(String barcode) {
        searchTextField.clear();
        Optional<ProductDTO> scannedProduct = ProductSearch.findByBarcode(products, barcode);
        if (scannedProduct.isPresent()) {
            noteBannerView.hide();
            reveal(scannedProduct.get());
        } else {
            unknownBarcode = barcode;
            ActionButton createButton = ActionButton.of(CREATE_WITH_BARCODE, keycap(ShortcutAction.NEW_PRODUCT));
            createButton.setIcon(Icon.PLUS);
            createButton.setOnAction(_ -> onNewProductAction());
            noteBannerView.show(BannerKind.WARNING, String.format(UNKNOWN_BARCODE_TITLE, barcode), NOTHING);
            noteBannerView.showActions(createButton);
        }
    }

    @Override
    public void handleScanRejected() {
        searchTextField.clear();
        noteBannerView.show(BannerKind.DANGER, INVALID_BARCODE_TITLE, INVALID_BARCODE_TEXT);
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        boolean isHandled = true;
        switch (event.getCode()) {
            case F6 -> onNewProductAction();
            case F7 -> onReceivePurchaseAction();
            case F8 -> onImportAction();
            case F9 -> adjustSelected();
            case TAB -> filterChoiceBar.chooseNext(event.isShiftDown() ? PREVIOUS : NEXT);
            case DOWN -> ListViews.move(productsListView, NEXT);
            case UP -> ListViews.move(productsListView, PREVIOUS);
            case ESCAPE -> clearSearch();
            case ENTER -> onEnter();
            default -> isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @FXML
    private void onNewProductAction() {
        ProductFormRequest request = unknownBarcode.isEmpty()
                ? ProductFormRequest.forNew()
                : ProductFormRequest.forNewWithBarcode(unknownBarcode);
        openForm(request);
    }

    @FXML
    private void onReceivePurchaseAction() {
        String supplierName = selectedProduct().filter(ProductDTO::isActive).map(ProductDTO::supplierName).orElse(NOTHING);
        Optional<PurchaseDialogController> purchaseDialog = workspace.openDialog(PurchaseDialogController.VIEW);
        purchaseDialog.ifPresent(dialog -> dialog.open(supplierName, this::onPurchaseSaved));
    }

    @FXML
    private void onImportAction() {
        Optional<ProductImportDialogController> importDialog =
                workspace.openDialog(ProductImportDialogController.VIEW);
        importDialog.ifPresent(dialog -> dialog.open(this::onProductsImported));
    }

    private void onProductsImported(int importedCount) {
        if (importedCount > 0) {
            loadProducts();
            filterChoiceBar.select(FILTERS.indexOf(ProductFilter.ALL));
            searchTextField.clear();
            refresh(NO_PRODUCT);
            showSavedNote(String.format(
                    IMPORTED_NOTE, Formats.count(importedCount, PRODUCT_SINGULAR, PRODUCT_PLURAL)));
        }
    }

    private void loadProducts() {
        try {
            products = managers.products().listProducts();
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
    }

    private ProductFilter filter() {
        return FILTERS.get(filterChoiceBar.selectedIndex());
    }

    private Optional<ProductDTO> selectedProduct() {
        return Optional.ofNullable(productsListView.getSelectionModel().getSelectedItem());
    }

    private void refresh(long productIdToSelect) {
        List<ProductDTO> shownProducts = ProductSearch.filter(products, filter(), searchTextField.getText());
        int rowToSelect = FIRST_ROW;
        for (int index = 0; index < shownProducts.size(); index++) {
            if (shownProducts.get(index).id() == productIdToSelect) {
                rowToSelect = index;
            }
        }
        filterChoiceBar.setCounts(FILTERS.stream().map(filter -> ProductSearch.count(products, filter)).toList());
        ListViews.show(productsListView, shownProducts, rowToSelect);
        listTitleLabel.setText(String.format(
                LIST_TITLE, Formats.count(shownProducts.size(), PRODUCT_SINGULAR, PRODUCT_PLURAL)));
        showEmptyState(shownProducts.isEmpty());
        showSelection();
    }

    private void showEmptyState(boolean isEmpty) {
        String query = searchTextField.getText().trim();
        Nodes.setShown(emptyStateVBox, isEmpty);
        Nodes.setShown(productsListView, !isEmpty);
        emptyIconView.setIcon(filter() == ProductFilter.LOW_STOCK && query.isEmpty() ? Icon.CHECK : Icon.SEARCH);
        emptyIconView.setSize(EMPTY_ICON_SIZE);
        if (!query.isEmpty()) {
            emptyTitleLabel.setText(String.format(NO_MATCH_TITLE, query));
            emptyTextLabel.setText(String.format(NO_MATCH_TEXT, keycap(ShortcutAction.NEW_PRODUCT)));
        } else if (filter() == ProductFilter.LOW_STOCK) {
            emptyTitleLabel.setText(NO_LOW_STOCK_TITLE);
            emptyTextLabel.setText(NOTHING);
        } else if (filter() == ProductFilter.INACTIVE) {
            emptyTitleLabel.setText(NO_INACTIVE_TITLE);
            emptyTextLabel.setText(NOTHING);
        } else {
            emptyTitleLabel.setText(NO_PRODUCTS_TITLE);
            emptyTextLabel.setText(NO_PRODUCTS_TEXT);
        }
        Nodes.setShown(emptyTextLabel, !emptyTextLabel.getText().isEmpty());
    }

    private void onSearchEdited() {
        searchIconView.setIcon(SearchText.hasLetters(searchTextField.getText()) ? Icon.SEARCH : Icon.BARCODE);
        if (!searchTextField.getText().isEmpty()) {
            noteBannerView.hide();
            unknownBarcode = NOTHING;
        }
        refresh(NO_PRODUCT);
    }

    private void clearSearch() {
        searchTextField.clear();
        noteBannerView.hide();
        unknownBarcode = NOTHING;
    }

    private void onEnter() {
        String typedText = searchTextField.getText().trim();
        if (TYPED_BARCODE.matcher(typedText).matches() && productsListView.getItems().isEmpty()) {
            lookUpTypedBarcode(typedText);
        } else {
            selectedProduct().ifPresent(this::openSelected);
        }
    }

    private void lookUpTypedBarcode(String typedBarcode) {
        try {
            handleBarcodeScanned(Barcode.of(typedBarcode).value());
        } catch (InvalidBarcodeException _) {
            handleScanRejected();
        }
    }

    private void openSelected(ProductDTO product) {
        if (product.isActive()) {
            openForm(ProductFormRequest.forEditing(product));
        } else {
            confirmActivation(product);
        }
    }

    private void confirmActivation(ProductDTO product) {
        ConfirmRequest request = new ConfirmRequest(
                String.format(ACTIVATE_TITLE, product.name()),
                Icon.BOX,
                ACTIVATE_MESSAGE,
                List.of(),
                new ConfirmChoice(ACTIVATE_YES, YES_KEYCAP, Set.of(KeyCode.S), ConfirmChoice.PRIMARY),
                new ConfirmChoice(ACTIVATE_NO, ENTER, Set.of(KeyCode.ENTER), ConfirmChoice.HIGHLIGHTED));
        Optional<ConfirmDialogController> confirmDialog = workspace.openDialog(ConfirmDialogController.VIEW);
        confirmDialog.ifPresent(dialog -> dialog.open(request, () -> activateProduct(product)));
    }

    private void openForm(ProductFormRequest request) {
        Optional<ProductFormDialogController> formDialog = workspace.openDialog(ProductFormDialogController.VIEW);
        formDialog.ifPresent(dialog -> dialog.open(request, this::onFormClosed));
    }

    private void adjustSelected() {
        Optional<ProductDTO> product = selectedProduct().filter(ProductDTO::isActive);
        Optional<StockCountDialogController> countDialog =
                product.flatMap(_ -> workspace.openDialog(StockCountDialogController.VIEW));
        countDialog.ifPresent(dialog -> dialog.open(product.orElseThrow(), this::showSavedNote));
    }

    private void showSavedNote(String title) {
        workspace.showNotice(BannerKind.OK, title, NOTHING);
    }

    private void onFormClosed(ProductFormOutcome outcome) {
        ProductDTO product = outcome.product();
        unknownBarcode = NOTHING;
        switch (outcome.result()) {
            case CREATED -> {
                searchTextField.clear();
                reveal(product);
                showSavedNote(String.format(CREATED_NOTE, product.name()));
            }
            case UPDATED -> {
                refresh(product.id());
                showSavedNote(String.format(UPDATED_NOTE, product.name()));
            }
            default -> {
                refresh(NO_PRODUCT);
                workspace.showNotice(
                        BannerKind.OK, String.format(DEACTIVATED_NOTE, product.name()), DEACTIVATED_TEXT);
            }
        }
    }

    private void reveal(ProductDTO product) {
        filterChoiceBar.select(FILTERS.indexOf(product.isActive() ? ProductFilter.ALL : ProductFilter.INACTIVE));
        refresh(product.id());
    }

    private void activateProduct(ProductDTO product) {
        try {
            managers.products().setActive(product.id(), true);
            loadProducts();
            filterChoiceBar.select(FILTERS.indexOf(ProductFilter.ALL));
            refresh(product.id());
            workspace.showNotice(BannerKind.OK, String.format(ACTIVATED_NOTE, product.name()), ACTIVATED_TEXT);
        } catch (OperationFailedException e) {
            workspace.reportFailure(ACTIVATE_FAILED_MESSAGE, e);
        }
    }

    private void onPurchaseSaved(PurchaseOutcome outcome) {
        String supplierPart =
                outcome.supplierName().isEmpty() ? NOTHING : String.format(PURCHASE_FROM, outcome.supplierName());
        String title = String.format(PURCHASE_NOTE, supplierPart);
        String text = String.format(
                PURCHASE_TEXT,
                Formats.count(outcome.productCount(), PRODUCT_SINGULAR, PRODUCT_PLURAL),
                Formats.money(outcome.totalCents()));
        workspace.showNotice(BannerKind.OK, title, text);
        if (outcome.totalCents() > 0 && isCashCounted()) {
            askIfPaidFromCash(outcome, supplierPart);
        }
    }

    private boolean isCashCounted() {
        boolean isCashCounted = false;
        try {
            isCashCounted = managers.cash().findStatus().isPresent();
        } catch (OperationFailedException e) {
            workspace.reportFailure(CASH_FAILED_MESSAGE, e);
        }
        return isCashCounted;
    }

    private void askIfPaidFromCash(PurchaseOutcome outcome, String supplierPart) {
        ConfirmRequest request = new ConfirmRequest(
                PAID_TITLE,
                Icon.CASH,
                String.format(PAID_MESSAGE, supplierPart, Formats.money(outcome.totalCents())),
                List.of(),
                new ConfirmChoice(PAID_YES, YES_KEYCAP, Set.of(KeyCode.S, KeyCode.ENTER), ConfirmChoice.PRIMARY),
                new ConfirmChoice(PAID_NO, NO_KEYCAP, Set.of(KeyCode.N), ConfirmChoice.PLAIN));
        Optional<ConfirmDialogController> confirmDialog = workspace.openDialog(ConfirmDialogController.VIEW);
        confirmDialog.ifPresent(dialog -> dialog.open(request, () -> recordPaidFromCash(outcome, supplierPart)));
    }

    private void recordPaidFromCash(PurchaseOutcome outcome, String supplierPart) {
        try {
            managers.cash().withdraw(
                    outcome.totalCents(), String.format(PAID_NOTE, supplierPart), outcome.purchaseId());
            workspace.showNotice(
                    BannerKind.OK,
                    String.format(PURCHASE_NOTE, supplierPart),
                    String.format(
                            PURCHASE_TEXT,
                            Formats.count(outcome.productCount(), PRODUCT_SINGULAR, PRODUCT_PLURAL),
                            Formats.money(outcome.totalCents()))
                            + String.format(PURCHASE_PAID_TEXT, Formats.money(outcome.totalCents())));
        } catch (OperationFailedException e) {
            workspace.reportFailure(CASH_FAILED_MESSAGE, e);
        }
    }

    private Node buildRow(ProductDTO product, RowState state) {
        Node marker = state.isSelected()
                ? Nodes.icon(Icon.ARROW_RIGHT, MARKER_SIZE, ACCENT_ICON)
                : Nodes.label(String.valueOf(state.number()), ROW_NUMBER);
        HBox names = Nodes.row(
                ROW_MAIN_LINE,
                Nodes.label(product.name(), T18, BOLD, NOWRAP),
                Nodes.label(ProductTexts.categoryAndBarcode(product), T14, MEDIUM, INK2, SHORTENS));
        HBox price = Nodes.row(
                ROW_PRICE,
                Nodes.label(Formats.money(product.salePriceCents()), T18, MONO, BOLD),
                Nodes.label(Formats.perUnit(product.saleUnit(), EACH, PER_KILO), T13, MEDIUM, INK2));
        boolean isLow = product.isActive() && product.isLowOnStock();
        HBox stock = Nodes.row(ROW_STOCK);
        stockChip(product).ifPresent(stock.getChildren()::add);
        stock.getChildren().add(Nodes.label(ProductTexts.stock(product), T18, MONO, BOLD, isLow ? WARNING_INK : INK));
        HBox row = Nodes.row(
                LIST_ROW_COMPACT,
                Nodes.row(ROW_MARKER, marker),
                PhotoView.of(workspace.photos().find(product.imageFile()), ROW_PHOTO_SIZE),
                Nodes.growing(names),
                price,
                stock);
        if (state.isSelected()) {
            row.setOnMouseClicked(_ -> openSelected(product));
        }
        return row;
    }

    private Optional<Node> stockChip(ProductDTO product) {
        Optional<Node> chip = Optional.empty();
        if (!product.isActive()) {
            chip = Optional.of(Nodes.label(CHIP_INACTIVE, CHIP, CHIP_NEUTRAL));
        } else if (product.isLowOnStock()) {
            Label warningChip = Nodes.label(product.isOutOfStock() ? CHIP_OUT : CHIP_LOW, CHIP);
            warningChip.setGraphic(Nodes.icon(Icon.WARNING, CHIP_ICON_SIZE, WARNING_ICON));
            chip = Optional.of(warningChip);
        }
        return chip;
    }

    private void showSelection() {
        Optional<ProductDTO> product = selectedProduct();
        detailPanelVBox.getChildren().setAll(product.map(this::buildDetail).orElseGet(this::buildNoSelection));
        selectionActionsHBox.getChildren().setAll(product.map(this::buildSelectionActions).orElseGet(List::of));
    }

    private List<Node> buildNoSelection() {
        return List.of(Nodes.growing(Nodes.column(PANEL_EMPTY, Nodes.wrapping(NO_SELECTION, T17, SEMIBOLD, INK2))));
    }

    private List<Node> buildDetail(ProductDTO product) {
        List<Node> nodes = new ArrayList<>();
        String categoryAndSupplier = ProductTexts.categoryOrNone(product)
                + (product.supplierName().isEmpty() ? NOTHING : SEPARATOR + product.supplierName());
        nodes.add(Nodes.row(
                DETAIL_HEAD,
                PhotoView.of(workspace.photos().find(product.imageFile()), DETAIL_PHOTO_SIZE),
                Nodes.growing(Nodes.column(
                        DETAIL_NAMES,
                        Nodes.wrapping(product.name(), T21, BOLD),
                        Nodes.wrapping(categoryAndSupplier, T15, MEDIUM, INK2),
                        Nodes.label(product.barcode().isEmpty() ? NO_BARCODE : product.barcode(), T15, MONO, INK2)))));
        nodes.add(Nodes.row(STAT_ROW, priceTile(product), costTile(product)));
        nodes.add(Nodes.row(STAT_ROW, stockTile(product), minimumTile(product)));
        if (!product.isActive()) {
            BannerView inactiveBanner = new BannerView();
            inactiveBanner.show(BannerKind.INFO, INACTIVE_TITLE, INACTIVE_TEXT);
            nodes.add(inactiveBanner);
        }
        return nodes;
    }

    private StatTile priceTile(ProductDTO product) {
        return new StatTile(PRICE, Formats.money(product.salePriceCents()),
                Formats.perUnit(product.saleUnit(), PER_PIECE, PER_KILO)).withValueStyle(STAT_VALUE_LARGE);
    }

    private StatTile costTile(ProductDTO product) {
        long profitCents = product.salePriceCents() - product.costCents();
        String note = COST_MISSING;
        if (product.costCents() > 0 && profitCents >= 0) {
            note = String.format(PROFIT, Formats.money(profitCents), Amounts.percentOf(profitCents, product.costCents()));
        } else if (product.costCents() > 0) {
            note = String.format(LOSS, Formats.money(-profitCents));
        }
        return new StatTile(COST, product.costCents() > 0 ? Formats.money(product.costCents()) : NO_COST, note);
    }

    private StatTile stockTile(ProductDTO product) {
        boolean isLow = product.isActive() && product.isLowOnStock();
        String note = NOTHING;
        if (isLow) {
            note = product.isOutOfStock() ? STOCK_OUT : CHIP_LOW;
        }
        return new StatTile(STOCK, ProductTexts.stock(product), note)
                .withValueStyle(STAT_VALUE_LARGE, isLow ? WARNING_INK : INK)
                .withNoteStyle(WARNING_INK, BOLD);
    }

    private StatTile minimumTile(ProductDTO product) {
        return new StatTile(
                MINIMUM, Formats.quantity(product.saleUnit(), product.minimumStockMilli()), MINIMUM_NOTE);
    }

    private List<Node> buildSelectionActions(ProductDTO product) {
        List<Node> buttons = new ArrayList<>();
        if (product.isActive()) {
            buttons.add(actionButton(EDIT, ENTER, () -> openSelected(product)));
            buttons.add(actionButton(ADJUST, keycap(ShortcutAction.ADJUST_STOCK), this::adjustSelected));
        } else {
            ActionButton activateButton = actionButton(ACTIVATE, ENTER, () -> openSelected(product));
            activateButton.getStyleClass().add(PRIMARY);
            buttons.add(activateButton);
        }
        return buttons;
    }

    private ActionButton actionButton(String label, String shortcut, Runnable action) {
        ActionButton button = ActionButton.of(label, shortcut);
        button.setOnAction(_ -> action.run());
        return button;
    }

    private String keycap(ShortcutAction action) {
        return Keycaps.of(managers.shortcuts().current().keyOf(action));
    }
}
