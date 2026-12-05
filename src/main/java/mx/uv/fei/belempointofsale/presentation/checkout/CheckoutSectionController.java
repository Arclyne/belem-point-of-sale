package mx.uv.fei.belempointofsale.presentation.checkout;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_DARK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOX_NEUTRAL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.EXTRABOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ICON_BUTTON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LINE_AMOUNT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LINE_PIECES;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LINE_QUANTITY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_ROW_COMPACT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MATCH_PRICE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.OPTION_CONTENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN_LINE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MARKER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_NUMBER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_UNIT_PRICE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SHORTENS;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T14;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T19;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T20;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T30;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T56;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_LARGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WEIGHT_BUTTON;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextFormatter.Change;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.barcode.Barcode;
import mx.uv.fei.belempointofsale.logic.barcode.InvalidBarcodeException;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.product.ProductSearch;
import mx.uv.fei.belempointofsale.logic.sale.Cart;
import mx.uv.fei.belempointofsale.logic.sale.CartLine;
import mx.uv.fei.belempointofsale.logic.sale.Payment;
import mx.uv.fei.belempointofsale.logic.sale.SaleReceipt;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.logic.text.SearchText;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.SectionController;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.Keycaps;
import mx.uv.fei.belempointofsale.presentation.control.ListViews;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.OptionList;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.RowState;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmChoice;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmRequest;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;
import mx.uv.fei.belempointofsale.presentation.products.ProductFormDialogController;
import mx.uv.fei.belempointofsale.presentation.products.ProductFormOutcome;
import mx.uv.fei.belempointofsale.presentation.products.ProductFormRequest;
import mx.uv.fei.belempointofsale.presentation.products.ProductFormResult;


public final class CheckoutSectionController implements SectionController {

    private static final Pattern MULTIPLIER = Pattern.compile("[1-9]\\d{0,2}|0[1-9]\\d?|00[1-9]");
    private static final String MULTIPLY_SIGN = "*";
    private static final String PLUS_SIGN = "+";
    private static final String MINUS_SIGN = "-";
    private static final String SPACE = " ";
    private static final int MAX_MATCHES = 5;
    private static final int NO_MULTIPLIER = 0;
    private static final long NO_DEBT = 0;
    private static final int ONE_PIECE = 1;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final double MATCH_PHOTO_SIZE = 38;
    private static final double MARKER_SIZE = 22;
    private static final double BUTTON_ICON_SIZE = 20;
    private static final double WARNING_ICON_SIZE = 20;
    private static final double LARGE_EMPTY_ICON_SIZE = 56;
    private static final double SMALL_EMPTY_ICON_SIZE = 40;
    private static final String NOTHING = "";
    private static final long NO_PRODUCT = -1;
    private static final String LAST_SCANNED_PIECES = "%d × %s = %s";
    private static final String LAST_SCANNED_WEIGHT = "%s × %s = %s";
    private static final String REMOVED_TITLE = "Se quitó «%s» de la venta";
    private static final String REMOVED_TEXT = "Con Ctrl + Z regresa.";
    private static final String CHARGED_TITLE = "Venta cobrada";
    private static final String CHARGED_CHANGE_TITLE = "Venta cobrada · cambio %s";
    private static final String MULTIPLIER_TEXT = "× %d";
    private static final String ARTICLE_SINGULAR = "artículo";
    private static final String ARTICLE_PLURAL = "artículos";
    private static final String STRIP_COUNT = "Total · %s";
    private static final String EACH = "%s c/u";
    private static final String PER_KILO = "%s por kg";
    private static final String NO_STOCK_RECORDED = "Sin existencias registradas";
    private static final String OUT_OF_STOCK = "Sin existencias";
    private static final String IN_STOCK = "Hay %s";
    private static final String MATCH_PRICE_PER_KILO = "%s / kg";
    private static final String NO_MATCH = "Ningún producto se llama «%s».";
    private static final String START_TITLE = "Escanea un producto para empezar";
    private static final String NEXT_TITLE = "Escanea el siguiente producto";
    private static final String UNKNOWN_BARCODE_TITLE = "No hay ningún producto con el código %s";
    private static final String SEARCH_BY_NAME = "Buscar por nombre";
    private static final String CREATE_PRODUCT = "Dar de alta";
    private static final String INVALID_BARCODE_TITLE = "El código leído no es válido";
    private static final String INVALID_BARCODE_TEXT = "Vuelve a escanearlo. Si sigue igual, escribe el nombre del producto.";
    private static final String INACTIVE_TITLE = "«%s» está desactivado";
    private static final String INACTIVE_TEXT = "Actívalo en Productos (%s) para venderlo.";
    private static final String CREATED_TITLE = "Se dio de alta «%s»";
    private static final String CREATED_TEXT = "Y se agregó a esta venta.";
    private static final String RECOVERED_TITLE = "Se recuperó la venta que estaba a medias";
    private static final String RECOVERED_TEXT = "Revisa los artículos antes de cobrar.";
    private static final String CANCEL_TITLE = "¿Cancelar la venta?";
    private static final String CANCEL_MESSAGE = "Se quitan los %s de esta venta. No se guarda nada.";
    private static final String CANCEL_YES = "Sí, cancelar";
    private static final String CANCEL_NO = "No, seguir";
    private static final String HOUSE_TITLE = "¿Se lo llevan para la casa?";
    private static final String HOUSE_MESSAGE =
            "Los %s de las existencias sin cobrar. En Reportes se ve aparte, a lo que te costaron.";
    private static final String HOUSE_ONE = "1 artículo sale";
    private static final String HOUSE_MANY = "%d artículos salen";
    private static final String HOUSE_COST = "A costo";
    private static final String HOUSE_PRICE = "A precio de venta serían %s";
    private static final String HOUSE_YES = "Sí, para la casa";
    private static final String HOUSE_NO = "No, regresar";
    private static final String HOUSE_DONE_TITLE = "Se anotó para la casa: %s";
    private static final String HOUSE_DONE_TEXT = "Valen %s a costo. No entra dinero a la caja.";
    private static final String DONE_SUMMARY = "Última venta · total %s · pagó %s";
    private static final String DONE_OWES = "%s quedó a deber %s";
    private static final String DONE_TOTAL_DEBT = "Ahora debe en total %s";
    private static final String DONE_CHANGE = "Cambio a entregar";
    private static final String DONE_NO_CHANGE = "Sin cambio";
    private static final String DONE_EXACT = "Pagó exacto, sin cambio";
    private static final String LESS = "Uno menos";
    private static final String MORE = "Uno más";
    private static final String CHANGE_WEIGHT = "Cambiar kilos";
    private static final String REMOVE = "Quitar";
    private static final String ENTER = "Enter";
    private static final String CHARGE_KEYCAPS = "%s · Espacio";
    private static final String YES_KEYCAP = "S";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the products to sell";
    private static final String OPEN_SALE_FAILED_MESSAGE = "Could not keep the sale in progress";
    private static final String CHARGE_FAILED_MESSAGE = "Could not charge the sale";
    private static final String HOUSE_FAILED_MESSAGE = "Could not record the products taken for the house";

    private final Managers managers;
    private final Workspace workspace;
    private Cart cart = new Cart();
    private List<ProductDTO> products = List.of();
    private List<ProductDTO> matches = List.of();
    private Optional<SaleReceipt> lastReceipt = Optional.empty();
    private Optional<CartLine> removedLine = Optional.empty();
    private int removedLineIndex;
    private long lastReceiptDebtCents;
    private String unknownBarcode = NOTHING;
    private int multiplier = NO_MULTIPLIER;
    private long lastAddedProductId = NO_PRODUCT;
    private boolean hasRecoveredOpenSale;
    private boolean isDropdownDismissed;

    @FXML
    private TextField searchTextField;
    @FXML
    private IconView searchIconView;
    @FXML
    private Label multiplierLabel;
    @FXML
    private BannerView noteBannerView;
    @FXML
    private ListView<CartLine> linesListView;
    @FXML
    private VBox emptyStateVBox;
    @FXML
    private VBox lastSaleVBox;
    @FXML
    private IconView emptyIconView;
    @FXML
    private Label emptyTitleLabel;
    @FXML
    private VBox dropdownVBox;
    @FXML
    private OptionList matchOptionList;
    @FXML
    private VBox noMatchVBox;
    @FXML
    private Label noMatchLabel;
    @FXML
    private HBox dropdownFooterHBox;
    @FXML
    private Label totalLabel;
    @FXML
    private Label countLabel;
    @FXML
    private Label stripCountLabel;
    @FXML
    private Label stripTotalLabel;
    @FXML
    private ActionButton chargeActionButton;
    @FXML
    private ActionButton removeActionButton;
    @FXML
    private ActionButton cancelActionButton;
    @FXML
    private ActionButton houseActionButton;
    @FXML
    private ActionButton createActionButton;
    @FXML
    private HBox lastScannedHBox;
    @FXML
    private PhotoView lastScannedPhotoView;
    @FXML
    private Label lastScannedNameLabel;
    @FXML
    private Label lastScannedDetailLabel;
    @FXML
    private ActionButton stripChargeActionButton;
    @FXML
    private ActionButton stripRemoveActionButton;
    @FXML
    private ActionButton stripCancelActionButton;
    @FXML
    private ActionButton stripHouseActionButton;

    public CheckoutSectionController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        ListViews.install(linesListView, this::buildLineRow);
        searchTextField.setTextFormatter(new TextFormatter<>(this::interceptQuantityShortcut));
        searchTextField.textProperty().addListener((_, _, _) -> onSearchEdited());
        matchOptionList.setOnPick(this::addMatch);
        showMatches();
    }

    @Override
    public void activate() {
        showKeycaps();
        loadProducts();
        if (!hasRecoveredOpenSale) {
            recoverOpenSale();
        }
        refresh(selectedIndex());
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
        if (scannedProduct.isEmpty()) {
            showUnknownBarcode(barcode);
        } else if (!scannedProduct.get().isActive()) {
            multiplier = NO_MULTIPLIER;
            noteBannerView.show(
                    BannerKind.INFO, String.format(INACTIVE_TITLE, scannedProduct.get().name()), String.format(INACTIVE_TEXT, keycap(ShortcutAction.OPEN_PRODUCTS)));
            refresh(selectedIndex());
        } else {
            addProduct(scannedProduct.get());
        }
    }

    @Override
    public void handleScanRejected() {
        searchTextField.clear();
        multiplier = NO_MULTIPLIER;
        noteBannerView.show(BannerKind.DANGER, INVALID_BARCODE_TITLE, INVALID_BARCODE_TEXT);
        refresh(selectedIndex());
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        boolean isHandled = true;
        switch (event.getCode()) {
            case F12 -> onChargeAction();
            case F8 -> onCancelSaleAction();
            case F9 -> onHouseUseAction();
            case F6 -> onCreateProductAction();
            case ENTER -> onEnter();
            case DOWN -> moveSelection(NEXT);
            case UP -> moveSelection(PREVIOUS);
            case DELETE -> isHandled = removeLineIfNotEditing();
            case Z -> isHandled = undoRemovalIfAsked(event);
            case ESCAPE -> onEscape();
            default -> isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    private void showKeycaps() {
        String chargeKeycap = keycap(ShortcutAction.CHARGE);
        chargeActionButton.setShortcut(String.format(CHARGE_KEYCAPS, chargeKeycap));
        stripChargeActionButton.setShortcut(chargeKeycap);
        cancelActionButton.setShortcut(keycap(ShortcutAction.CANCEL_SALE));
        stripCancelActionButton.setShortcut(keycap(ShortcutAction.CANCEL_SALE));
        houseActionButton.setShortcut(keycap(ShortcutAction.HOUSE_USE));
        stripHouseActionButton.setShortcut(keycap(ShortcutAction.HOUSE_USE));
        createActionButton.setShortcut(keycap(ShortcutAction.CREATE_SCANNED_PRODUCT));
    }

    @FXML
    private void onChargeAction() {
        if (!cart.isEmpty()) {
            hideDropdown();
            Optional<PaymentDialogController> paymentDialog = workspace.openDialog(PaymentDialogController.VIEW);
            paymentDialog.ifPresent(dialog -> dialog.open(cart.totalCents(), this::charge));
        }
    }

    @FXML
    private void onRemoveLineAction() {
        int lineIndex = selectedIndex();
        if (lineIndex >= 0 && lineIndex < cart.size()) {
            removeLine(lineIndex);
        }
    }

    @FXML
    private void onCreateProductAction() {
        String typedName = searchTextField.getText().trim();
        if (!unknownBarcode.isEmpty()) {
            openProductForm(ProductFormRequest.forNewWithBarcode(unknownBarcode));
        } else if (SearchText.hasLetters(typedName)) {
            searchTextField.clear();
            openProductForm(ProductFormRequest.forNewWithName(typedName));
        }
    }

    private boolean removeLineIfNotEditing() {
        boolean isEditing = !searchTextField.getText().isEmpty();
        if (!isEditing) {
            onRemoveLineAction();
        }
        return !isEditing;
    }

    private boolean undoRemovalIfAsked(KeyEvent event) {
        boolean isAsked = event.isShortcutDown() && removedLine.isPresent();
        if (isAsked) {
            cart.insert(removedLineIndex, removedLine.get());
            removedLine = Optional.empty();
            keepOpenSale();
            refresh(removedLineIndex);
        }
        return isAsked;
    }

    @FXML
    private void onCancelSaleAction() {
        if (!cart.isEmpty()) {
            ConfirmRequest request = new ConfirmRequest(
                    CANCEL_TITLE,
                    Icon.WARNING,
                    String.format(CANCEL_MESSAGE, Formats.count(cart.size(), ARTICLE_SINGULAR, ARTICLE_PLURAL)),
                    List.of(),
                    new ConfirmChoice(CANCEL_YES, YES_KEYCAP, Set.of(KeyCode.S), ConfirmChoice.DANGER),
                    new ConfirmChoice(CANCEL_NO, ENTER, Set.of(KeyCode.ENTER), ConfirmChoice.HIGHLIGHTED));
            Optional<ConfirmDialogController> confirmDialog = workspace.openDialog(ConfirmDialogController.VIEW);
            confirmDialog.ifPresent(dialog -> dialog.open(request, this::cancelSale));
        }
    }

    @FXML
    private void onHouseUseAction() {
        if (!cart.isEmpty()) {
            String articles = cart.size() == 1 ? HOUSE_ONE : String.format(HOUSE_MANY, cart.size());
            VBox costBox = Nodes.column(
                    BOX_NEUTRAL,
                    ValueRow.of(HOUSE_COST, Formats.money(cart.costCents()), VALUE_ROW_LARGE),
                    Nodes.label(String.format(HOUSE_PRICE, Formats.money(cart.totalCents())), T15, MEDIUM, INK2));
            ConfirmRequest request = new ConfirmRequest(
                    HOUSE_TITLE,
                    Icon.BOX,
                    String.format(HOUSE_MESSAGE, articles),
                    List.of(costBox),
                    new ConfirmChoice(HOUSE_YES, YES_KEYCAP, Set.of(KeyCode.S), ConfirmChoice.PRIMARY),
                    new ConfirmChoice(HOUSE_NO, ENTER, Set.of(KeyCode.ENTER), ConfirmChoice.HIGHLIGHTED));
            Optional<ConfirmDialogController> confirmDialog = workspace.openDialog(ConfirmDialogController.VIEW);
            confirmDialog.ifPresent(dialog -> dialog.open(request, this::registerHouseUse));
        }
    }

    private void loadProducts() {
        try {
            products = managers.products().listProducts();
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
    }

    private void recoverOpenSale() {
        try {
            cart = managers.sales().recoverOpenSale(products);
            hasRecoveredOpenSale = true;
            if (!cart.isEmpty()) {
                workspace.showNotice(BannerKind.INFO, RECOVERED_TITLE, RECOVERED_TEXT);
            }
        } catch (OperationFailedException e) {
            workspace.reportFailure(OPEN_SALE_FAILED_MESSAGE, e);
        }
    }

    private void keepOpenSale() {
        try {
            managers.sales().saveOpenSale(cart);
        } catch (OperationFailedException e) {
            workspace.reportFailure(OPEN_SALE_FAILED_MESSAGE, e);
        }
    }

    private int selectedIndex() {
        return linesListView.getSelectionModel().getSelectedIndex();
    }

    private Change interceptQuantityShortcut(Change change) {
        Change acceptedChange = change;
        String typedText = change.getText();
        String textBefore = change.getControlText();
        if (typedText.equals(MULTIPLY_SIGN)) {
            Platform.runLater(() -> applyMultiplier(textBefore));
            acceptedChange = null;
        } else if (textBefore.isEmpty() && typedText.equals(SPACE)) {
            Platform.runLater(this::onChargeAction);
            acceptedChange = null;
        } else if (textBefore.isEmpty() && (typedText.equals(PLUS_SIGN) || typedText.equals(MINUS_SIGN))) {
            Platform.runLater(() -> changeSelectedQuantity(typedText.equals(PLUS_SIGN) ? ONE_PIECE : -ONE_PIECE));
            acceptedChange = null;
        }
        return acceptedChange;
    }

    private void applyMultiplier(String typedNumber) {
        if (MULTIPLIER.matcher(typedNumber).matches()) {
            multiplier = Integer.parseInt(typedNumber);
            searchTextField.clear();
            refresh(selectedIndex());
        }
    }

    private void changeSelectedQuantity(int piecesDelta) {
        int lineIndex = selectedIndex();
        if (lineIndex >= 0 && lineIndex < cart.size()) {
            CartLine line = cart.lines().get(lineIndex);
            if (line.product().isSoldByWeight()) {
                openWeighedDialog(line.product(), Optional.of(lineIndex));
            } else {
                cart.changePieces(lineIndex, piecesDelta);
                keepOpenSale();
                refresh(lineIndex);
            }
        }
    }

    private void onSearchEdited() {
        String query = searchTextField.getText();
        searchIconView.setIcon(SearchText.hasLetters(query) ? Icon.SEARCH : Icon.BARCODE);
        isDropdownDismissed = false;
        if (!query.isEmpty()) {
            noteBannerView.hide();
            unknownBarcode = NOTHING;
        }
        showMatches();
    }

    private void showMatches() {
        String query = searchTextField.getText();
        boolean isSearching = ProductSearch.isNameQuery(query) && !isDropdownDismissed;
        matches = isSearching ? ProductSearch.findActiveByName(products, query, MAX_MATCHES) : List.of();
        matchOptionList.setOptions(matches.stream().map(this::buildMatchOption).toList());
        matchOptionList.select(0);
        noMatchLabel.setText(String.format(NO_MATCH, query.trim()));
        Nodes.setShown(dropdownVBox, isSearching);
        Nodes.setShown(matchOptionList, !matches.isEmpty());
        Nodes.setShown(dropdownFooterHBox, !matches.isEmpty());
        Nodes.setShown(noMatchVBox, isSearching && matches.isEmpty());
    }

    private void hideDropdown() {
        isDropdownDismissed = true;
        showMatches();
    }

    private Node buildMatchOption(ProductDTO product) {
        long availableMilli = product.stockMilli() - cart.quantityOf(product.id());
        Label stockLabel = availableMilli <= 0
                ? Nodes.label(OUT_OF_STOCK, CHIP)
                : Nodes.label(
                        String.format(IN_STOCK, Formats.quantity(product.saleUnit(), product.stockMilli())),
                        T14, MEDIUM, INK2);
        String price = Formats.money(product.salePriceCents());
        return Nodes.row(
                OPTION_CONTENT,
                PhotoView.of(workspace.photos().find(product.imageFile()), MATCH_PHOTO_SIZE),
                Nodes.growing(Nodes.label(product.name(), T18, SEMIBOLD)),
                stockLabel,
                Nodes.label(
                        product.isSoldByWeight() ? String.format(MATCH_PRICE_PER_KILO, price) : price,
                        T18, MONO, BOLD, MATCH_PRICE));
    }

    private void onEnter() {
        String typedText = searchTextField.getText().trim();
        if (dropdownVBox.isVisible() && !matches.isEmpty()) {
            addMatch(matchOptionList.selectedIndex());
        } else if (!typedText.isEmpty() && !dropdownVBox.isVisible()) {
            lookUpTypedCode(typedText);
        } else if (typedText.isEmpty() && multiplier != NO_MULTIPLIER) {
            setSelectedQuantity();
        }
    }

    private void setSelectedQuantity() {
        int lineIndex = selectedIndex();
        boolean hasPieceLine = lineIndex >= 0
                && lineIndex < cart.size()
                && !cart.lines().get(lineIndex).product().isSoldByWeight();
        if (hasPieceLine) {
            cart.setPieces(lineIndex, multiplier);
            multiplier = NO_MULTIPLIER;
            keepOpenSale();
            refresh(lineIndex);
        }
    }

    private void lookUpTypedCode(String typedCode) {
        try {
            handleBarcodeScanned(Barcode.of(typedCode).value());
        } catch (InvalidBarcodeException _) {
            handleScanRejected();
        }
    }

    private void addMatch(int matchIndex) {
        if (matchIndex >= 0 && matchIndex < matches.size()) {
            ProductDTO product = matches.get(matchIndex);
            searchTextField.clear();
            addProduct(product);
        }
    }

    private void moveSelection(int step) {
        if (dropdownVBox.isVisible()) {
            matchOptionList.move(step);
        } else {
            ListViews.move(linesListView, step);
        }
    }

    private void onEscape() {
        if (dropdownVBox.isVisible()) {
            hideDropdown();
        } else if (!searchTextField.getText().isEmpty()) {
            searchTextField.clear();
        } else {
            noteBannerView.hide();
            unknownBarcode = NOTHING;
            multiplier = NO_MULTIPLIER;
            refresh(selectedIndex());
        }
    }

    private void showUnknownBarcode(String barcode) {
        multiplier = NO_MULTIPLIER;
        unknownBarcode = barcode;
        ActionButton searchButton = ActionButton.of(SEARCH_BY_NAME, NOTHING);
        searchButton.setIcon(Icon.SEARCH);
        searchButton.setOnAction(_ -> noteBannerView.hide());
        ActionButton createButton = ActionButton.of(CREATE_PRODUCT, keycap(ShortcutAction.CREATE_SCANNED_PRODUCT));
        createButton.setIcon(Icon.PLUS);
        createButton.setOnAction(_ -> onCreateProductAction());
        noteBannerView.show(BannerKind.WARNING, String.format(UNKNOWN_BARCODE_TITLE, barcode), NOTHING);
        noteBannerView.showActions(searchButton, createButton);
        refresh(selectedIndex());
    }

    private void openProductForm(ProductFormRequest request) {
        noteBannerView.hide();
        Optional<ProductFormDialogController> formDialog = workspace.openDialog(ProductFormDialogController.VIEW);
        formDialog.ifPresent(dialog -> dialog.open(request, this::onProductCreated));
    }

    private void onProductCreated(ProductFormOutcome outcome) {
        if (outcome.result() == ProductFormResult.CREATED) {
            loadProducts();
            addProduct(outcome.product());
            workspace.showNotice(
                    BannerKind.OK, String.format(CREATED_TITLE, outcome.product().name()), CREATED_TEXT);
        }
    }

    private void addProduct(ProductDTO product) {
        lastReceipt = Optional.empty();
        removedLine = Optional.empty();
        lastAddedProductId = product.id();
        noteBannerView.hide();
        unknownBarcode = NOTHING;
        if (product.isSoldByWeight()) {
            multiplier = NO_MULTIPLIER;
            refresh(selectedIndex());
            openWeighedDialog(product, Optional.empty());
        } else {
            int lineIndex = cart.addPieces(product, multiplier == NO_MULTIPLIER ? ONE_PIECE : multiplier);
            multiplier = NO_MULTIPLIER;
            keepOpenSale();
            refresh(lineIndex);
        }
    }

    private void openWeighedDialog(ProductDTO product, Optional<Integer> editedLineIndex) {
        Optional<CartLine> editedLine = editedLineIndex.map(cart.lines()::get);
        Optional<WeighedDialogController> weighedDialog = workspace.openDialog(WeighedDialogController.VIEW);
        weighedDialog.ifPresent(
                dialog -> dialog.open(product, editedLine, line -> placeWeighedLine(line, editedLineIndex)));
    }

    private void placeWeighedLine(CartLine line, Optional<Integer> editedLineIndex) {
        int lineIndex = editedLineIndex.orElse(cart.size());
        if (editedLineIndex.isPresent()) {
            cart.replace(lineIndex, line);
        } else {
            cart.add(line);
        }
        keepOpenSale();
        refresh(lineIndex);
    }

    private void cancelSale() {
        cart.clear();
        multiplier = NO_MULTIPLIER;
        keepOpenSale();
        refresh(0);
    }

    private void registerHouseUse() {
        try {
            int articleCount = cart.size();
            long costCents = managers.houseUse().register(cart);
            cart.clear();
            loadProducts();
            refresh(0);
            workspace.showNotice(
                    BannerKind.OK,
                    String.format(HOUSE_DONE_TITLE, Formats.count(articleCount, ARTICLE_SINGULAR, ARTICLE_PLURAL)),
                    String.format(HOUSE_DONE_TEXT, Formats.money(costCents)));
        } catch (OperationFailedException e) {
            workspace.reportFailure(HOUSE_FAILED_MESSAGE, e);
        }
    }

    private void charge(Payment payment) {
        try {
            SaleReceipt receipt = managers.sales().charge(cart, payment);
            lastReceiptDebtCents = receipt.hasCredit() ? debtOf(receipt.customerName()) : NO_DEBT;
            cart.clear();
            lastReceipt = Optional.of(receipt);
            removedLine = Optional.empty();
            lastAddedProductId = NO_PRODUCT;
            noteBannerView.hide();
            loadProducts();
            refresh(0);
            String chargedTitle = receipt.changeCents() > 0
                    ? String.format(CHARGED_CHANGE_TITLE, Formats.money(receipt.changeCents()))
                    : CHARGED_TITLE;
            workspace.showNotice(BannerKind.OK, chargedTitle, NOTHING);
        } catch (OperationFailedException e) {
            workspace.reportFailure(CHARGE_FAILED_MESSAGE, e);
        }
    }

    private long debtOf(String customerName) throws OperationFailedException {
        return CustomerManager.findByName(managers.customers().listCustomers(), customerName)
                .map(CustomerDTO::debtCents)
                .orElse(NO_DEBT);
    }

    private List<Node> buildReceiptBody(SaleReceipt receipt) {
        List<Node> body = new ArrayList<>();
        body.add(Nodes.label(
                String.format(DONE_SUMMARY, Formats.money(receipt.totalCents()), Formats.money(receipt.paidCents())),
                T16, SEMIBOLD, INK2));
        if (receipt.changeCents() > 0) {
            body.add(Nodes.label(DONE_CHANGE, T18, BOLD, INK2));
            body.add(Nodes.label(Formats.money(receipt.changeCents()), T56, MONO, BOLD, ACCENT));
        } else {
            body.add(Nodes.label(receipt.hasCredit() ? DONE_NO_CHANGE : DONE_EXACT, T30, EXTRABOLD, ACCENT_DARK));
        }
        if (receipt.hasCredit()) {
            body.add(Nodes.label(
                    String.format(DONE_OWES, receipt.customerName(), Formats.money(receipt.creditCents())),
                    T18, BOLD));
            body.add(Nodes.label(
                    String.format(DONE_TOTAL_DEBT, Formats.money(lastReceiptDebtCents)), T16, SEMIBOLD, INK2));
        }
        return body;
    }

    private void refresh(int lineIndexToSelect) {
        boolean hasLines = !cart.isEmpty();
        String articleCount = Formats.count(cart.size(), ARTICLE_SINGULAR, ARTICLE_PLURAL);
        String total = Formats.money(cart.totalCents());
        ListViews.show(linesListView, cart.lines(), lineIndexToSelect);
        Nodes.setShown(linesListView, hasLines);
        Nodes.setShown(emptyStateVBox, !hasLines);
        totalLabel.setText(total);
        countLabel.setText(articleCount);
        stripTotalLabel.setText(total);
        stripCountLabel.setText(String.format(STRIP_COUNT, articleCount));
        multiplierLabel.setText(String.format(MULTIPLIER_TEXT, multiplier));
        Nodes.setShown(multiplierLabel, multiplier != NO_MULTIPLIER);
        for (ActionButton saleButton : List.of(chargeActionButton, removeActionButton, cancelActionButton,
                houseActionButton, stripChargeActionButton, stripRemoveActionButton, stripCancelActionButton,
                stripHouseActionButton)) {
            saleButton.setDisable(!hasLines);
        }
        showEmptyState();
        showLastScanned();
    }

    private void showLastScanned() {
        Optional<CartLine> lastScannedLine = cart.lines().stream()
                .filter(line -> line.product().id() == lastAddedProductId)
                .reduce((_, laterLine) -> laterLine);
        Optional<Image> photo = lastScannedLine.flatMap(line -> workspace.photos().find(line.product().imageFile()));
        lastScannedPhotoView.show(photo);
        Nodes.setShown(lastScannedPhotoView, photo.isPresent());
        lastScannedNameLabel.setText(lastScannedLine.map(line -> line.product().name()).orElse(NOTHING));
        lastScannedDetailLabel.setText(lastScannedLine.map(this::describeLine).orElse(NOTHING));
        Nodes.setShown(lastScannedHBox, lastScannedLine.isPresent());
    }

    private String describeLine(CartLine line) {
        String price = Formats.money(line.product().salePriceCents());
        String total = Formats.money(line.totalCents());
        return line.product().isSoldByWeight()
                ? String.format(LAST_SCANNED_WEIGHT, Formats.weight(line.quantityMilli()), price, total)
                : String.format(LAST_SCANNED_PIECES, line.pieces(), price, total);
    }

    private void showEmptyState() {
        Nodes.setShown(lastSaleVBox, lastReceipt.isPresent());
        emptyIconView.setSize(lastReceipt.isPresent() ? SMALL_EMPTY_ICON_SIZE : LARGE_EMPTY_ICON_SIZE);
        emptyTitleLabel.setText(lastReceipt.isPresent() ? NEXT_TITLE : START_TITLE);
        lastReceipt.ifPresent(receipt -> lastSaleVBox.getChildren().setAll(buildReceiptBody(receipt)));
    }

    private Node buildLineRow(CartLine line, RowState state) {
        ProductDTO product = line.product();
        Node marker = state.isSelected()
                ? Nodes.icon(Icon.ARROW_RIGHT, MARKER_SIZE, ACCENT_ICON)
                : Nodes.label(String.valueOf(state.number()), ROW_NUMBER);
        String price = Formats.money(product.salePriceCents());
        HBox names = Nodes.row(ROW_MAIN_LINE, Nodes.label(product.name(), T18, BOLD, SHORTENS));
        if (product.stockMilli() - cart.quantityOf(product.id()) < 0) {
            IconView warningIcon = Nodes.icon(Icon.WARNING, WARNING_ICON_SIZE, WARNING_ICON);
            Tooltip.install(warningIcon, new Tooltip(NO_STOCK_RECORDED));
            names.getChildren().add(warningIcon);
        }
        return Nodes.row(
                LIST_ROW_COMPACT,
                Nodes.row(ROW_MARKER, marker),
                Nodes.growing(names),
                Nodes.label(String.format(product.isSoldByWeight() ? PER_KILO : EACH, price), T15, MEDIUM, INK2, ROW_UNIT_PRICE),
                buildQuantityControls(line, state.index()),
                Nodes.label(Formats.money(line.totalCents()), T19, MONO, BOLD, LINE_AMOUNT),
                iconButton(Icon.TRASH, REMOVE, () -> removeLine(state.index())));
    }

    private Node buildQuantityControls(CartLine line, int lineIndex) {
        HBox controls;
        if (line.product().isSoldByWeight()) {
            Button weightButton = new Button(Formats.weight(line.quantityMilli()));
            weightButton.setGraphic(Nodes.icon(Icon.SCALE, BUTTON_ICON_SIZE));
            weightButton.setAccessibleText(CHANGE_WEIGHT);
            weightButton.getStyleClass().setAll(WEIGHT_BUTTON);
            weightButton.setOnAction(_ -> openWeighedDialog(line.product(), Optional.of(lineIndex)));
            controls = Nodes.row(LINE_QUANTITY, weightButton);
        } else {
            controls = Nodes.row(
                    LINE_QUANTITY,
                    iconButton(Icon.MINUS, LESS, () -> changePieces(lineIndex, -ONE_PIECE)),
                    Nodes.label(String.valueOf(line.pieces()), T20, MONO, BOLD, LINE_PIECES),
                    iconButton(Icon.PLUS, MORE, () -> changePieces(lineIndex, ONE_PIECE)));
        }
        return controls;
    }

    private Button iconButton(Icon icon, String accessibleText, Runnable action) {
        Button button = new Button();
        button.setGraphic(Nodes.icon(icon, BUTTON_ICON_SIZE));
        button.setAccessibleText(accessibleText);
        button.getStyleClass().setAll(ICON_BUTTON);
        button.setOnAction(_ -> action.run());
        return button;
    }

    private void changePieces(int lineIndex, int piecesDelta) {
        cart.changePieces(lineIndex, piecesDelta);
        keepOpenSale();
        refresh(lineIndex);
    }

    private void removeLine(int lineIndex) {
        CartLine line = cart.lines().get(lineIndex);
        removedLine = Optional.of(line);
        removedLineIndex = lineIndex;
        cart.remove(lineIndex);
        keepOpenSale();
        refresh(Math.min(lineIndex, cart.size() - 1));
        workspace.showNotice(BannerKind.INFO, String.format(REMOVED_TITLE, line.product().name()), REMOVED_TEXT);
    }

    private String keycap(ShortcutAction action) {
        return Keycaps.of(managers.shortcuts().current().keyOf(action));
    }
}
