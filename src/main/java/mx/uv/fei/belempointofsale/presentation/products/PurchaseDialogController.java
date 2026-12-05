package mx.uv.fei.belempointofsale.presentation.products;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_DARK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.OPTION_CONTENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.PurchaseLineDraft;
import mx.uv.fei.belempointofsale.dto.SupplierDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.barcode.Barcode;
import mx.uv.fei.belempointofsale.logic.barcode.InvalidBarcodeException;
import mx.uv.fei.belempointofsale.logic.product.ProductSearch;
import mx.uv.fei.belempointofsale.logic.product.PurchaseManager;
import mx.uv.fei.belempointofsale.logic.text.SearchText;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.OptionList;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.Scrolls;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


public final class PurchaseDialogController implements OverlayDialog {

    public static final String VIEW = "products/purchase-dialog.fxml";
    private static final double SUPPLIER_STEP_WIDTH = 640;
    private static final double LINES_STEP_WIDTH = 1060;
    private static final double ROW_PHOTO_SIZE = 40;
    private static final double MATCH_PHOTO_SIZE = 34;
    private static final int MAX_MATCHES = 5;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final String NOTHING = "";
    private static final String PRODUCT_SINGULAR = "producto";
    private static final String PRODUCT_PLURAL = "productos";
    private static final String NEW_SUPPLIER_OPTION = "+ Nuevo proveedor «%s»";
    private static final String NO_SUPPLIER = "Sin proveedor";
    private static final String NO_SUPPLIER_NOTE = "solo escanear lo que llegó";
    private static final String CONTINUE = "Seguir";
    private static final String SAVE = "Guardar pedido";
    private static final String ENTER = "Enter";
    private static final String F12 = "F12";
    private static final String ADDED_TO_SUPPLIER = "Se agrega a %s";
    private static final String FROM_OTHER_SUPPLIER = "Es de %s";
    private static final String RECEIVED_COUNT = "Llegaron %s";
    private static final String NO_MATCH = "Ningún producto se llama «%s». Dalo de alta en Productos (F6).";
    private static final String NOTHING_RECEIVED = "Escribe cuánto llegó de al menos un producto.";
    private static final String UNKNOWN_BARCODE =
            "No hay ningún producto con el código %s. Dalo de alta en Productos (F6) y vuelve a escanearlo.";
    private static final String INACTIVE_PRODUCT = "«%s» está desactivado. Actívalo en Productos para recibirlo.";
    private static final String INVALID_BARCODE = "El código leído no es válido. Vuelve a escanearlo.";
    private static final String UNSAVED_TITLE = "El pedido no se ha guardado";
    private static final String UNSAVED_TEXT = "Aprieta Esc otra vez para salir sin guardar, o F12 para guardarlo.";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the data to receive a purchase";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the received purchase";

    private final Managers managers;
    private final Workspace workspace;
    private final List<PurchaseLineRow> lineRows = new ArrayList<>();
    private List<ProductDTO> products = List.of();
    private List<SupplierDTO> suppliers = List.of();
    private List<SupplierChoice> supplierChoices = List.of();
    private List<ProductDTO> matches = List.of();
    private SupplierChoice chosenSupplier;
    private PurchaseLineRow currentRow;
    private Consumer<PurchaseOutcome> outcomeListener;
    private boolean isOnLinesStep;
    private boolean hasWarnedAboutLeaving;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private VBox supplierStepVBox;
    @FXML
    private FormField supplierFormField;
    @FXML
    private OptionList supplierOptionList;
    @FXML
    private VBox linesStepVBox;
    @FXML
    private Label supplierNameLabel;
    @FXML
    private Label newSupplierChipLabel;
    @FXML
    private Label changeSupplierLabel;
    @FXML
    private IconView addIconView;
    @FXML
    private TextField addTextField;
    @FXML
    private OptionList matchOptionList;
    @FXML
    private Label noMatchLabel;
    @FXML
    private ScrollPane linesScrollPane;
    @FXML
    private VBox lineRowsVBox;
    @FXML
    private VBox noLinesVBox;
    @FXML
    private BannerView messageBannerView;
    @FXML
    private HBox summaryHBox;
    @FXML
    private Label receivedCountLabel;
    @FXML
    private Label totalLabel;
    @FXML
    private ActionButton primaryActionButton;

    public PurchaseDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    public void open(String preferredSupplierName, Consumer<PurchaseOutcome> purchaseOutcomeListener) {
        this.outcomeListener = purchaseOutcomeListener;
        try {
            products = managers.products().listProducts();
            suppliers = managers.purchases().listSuppliers();
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
        supplierFormField.getTextField().textProperty().addListener((_, _, _) -> showSupplierChoices(0));
        supplierOptionList.setOnPick(this::chooseSupplier);
        matchOptionList.setOnPick(this::addMatch);
        addTextField.textProperty().addListener((_, _, _) -> showMatches());
        showSupplierChoices(0);
        showMatches();
        for (int index = 0; index < supplierChoices.size(); index++) {
            if (!preferredSupplierName.isEmpty() && supplierChoices.get(index).name().equals(preferredSupplierName)) {
                supplierOptionList.select(index);
            }
        }
        showStep(false);
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        if (isOnLinesStep) {
            handleLinesKey(event);
        } else {
            handleSupplierKey(event);
        }
    }

    @Override
    public void restoreFocus() {
        boolean isAnyCellFocused = lineRows.stream().anyMatch(PurchaseLineRow::hasFocus);
        if (!isOnLinesStep) {
            supplierFormField.getTextField().requestFocus();
        } else if (!isAnyCellFocused && !addTextField.isFocused()) {
            focusCurrentCellOrAddField();
        }
    }

    @Override
    public boolean canAcceptScans() {
        return isOnLinesStep;
    }

    @Override
    public void handleBarcodeScanned(String barcode) {
        addTextField.clear();
        Optional<ProductDTO> scannedProduct = ProductSearch.findByBarcode(products, barcode);
        if (scannedProduct.isEmpty()) {
            showError(String.format(UNKNOWN_BARCODE, barcode));
        } else if (!scannedProduct.get().isActive()) {
            showError(String.format(INACTIVE_PRODUCT, scannedProduct.get().name()));
        } else {
            PurchaseLineRow row = addLine(scannedProduct.get(), true);
            if (!scannedProduct.get().isSoldByWeight()) {
                row.addOnePiece();
            }
            focusCell(row, row.quantityTextField());
            row.quantityTextField().selectAll();
        }
    }

    @Override
    public void handleScanRejected() {
        showError(INVALID_BARCODE);
    }

    @FXML
    private void onChangeSupplierClicked() {
        lineRows.clear();
        lineRowsVBox.getChildren().clear();
        currentRow = null;
        showStep(false);
        restoreFocus();
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onPrimaryAction() {
        if (isOnLinesStep) {
            save();
        } else {
            chooseSupplier(supplierOptionList.selectedIndex());
        }
    }

    private void handleSupplierKey(KeyEvent event) {
        boolean isHandled = true;
        switch (event.getCode()) {
            case DOWN -> supplierOptionList.move(NEXT);
            case UP -> supplierOptionList.move(PREVIOUS);
            case ENTER -> chooseSupplier(supplierOptionList.selectedIndex());
            case ESCAPE -> leaveSupplierStep();
            default -> isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    private void leaveSupplierStep() {
        if (supplierFormField.getText().isEmpty()) {
            workspace.closeDialog();
        } else {
            supplierFormField.setText(NOTHING);
        }
    }

    private void handleLinesKey(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isAdding = addTextField.isFocused();
        boolean isHandled = true;
        if (keyCode == KeyCode.F12 || keyCode == KeyCode.ENTER && event.isShortcutDown()) {
            save();
        } else if (keyCode == KeyCode.ESCAPE) {
            leaveLinesStep();
        } else if (isAdding && (keyCode == KeyCode.DOWN || keyCode == KeyCode.UP)) {
            matchOptionList.move(keyCode == KeyCode.DOWN ? NEXT : PREVIOUS);
        } else if (isAdding && keyCode == KeyCode.ENTER && matches.isEmpty()) {
            lookUpTypedCode(addTextField.getText().trim());
        } else if (isAdding && keyCode == KeyCode.ENTER) {
            addMatch(matchOptionList.selectedIndex());
        } else if (keyCode == KeyCode.ENTER || keyCode == KeyCode.DOWN) {
            moveRow(NEXT);
        } else if (keyCode == KeyCode.UP) {
            moveRow(PREVIOUS);
        } else if (keyCode == KeyCode.TAB) {
            switchColumn();
        } else {
            isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    private void lookUpTypedCode(String typedCode) {
        try {
            if (!typedCode.isEmpty()) {
                handleBarcodeScanned(Barcode.of(typedCode).value());
            }
        } catch (InvalidBarcodeException _) {
            handleScanRejected();
        }
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        if (isOnLinesStep && keyCode.isLetterKey() && !addTextField.isFocused()) {
            addTextField.requestFocus();
            addTextField.appendText(keyCode.getName().toLowerCase(Locale.ROOT));
        }
    }

    private void leaveLinesStep() {
        boolean hasQuantities = lineRows.stream().anyMatch(PurchaseLineRow::isReceived);
        if (!addTextField.getText().isEmpty()) {
            addTextField.clear();
            focusCurrentCellOrAddField();
        } else if (hasQuantities && !hasWarnedAboutLeaving) {
            hasWarnedAboutLeaving = true;
            messageBannerView.show(BannerKind.WARNING, UNSAVED_TITLE, UNSAVED_TEXT);
        } else {
            workspace.closeDialog();
        }
    }

    private void showSupplierChoices(int selectedIndex) {
        String query = supplierFormField.getText();
        String foldedQuery = SearchText.fold(query);
        List<SupplierChoice> choices = new ArrayList<>();
        suppliers.stream()
                .filter(supplier -> SearchText.fold(supplier.name()).contains(foldedQuery))
                .map(supplier -> new SupplierChoice(supplier.name(), supplier.activeProductCount(), false))
                .forEach(choices::add);
        boolean isKnownName = suppliers.stream()
                .anyMatch(supplier -> NameNormalizer.normalize(supplier.name()).equals(NameNormalizer.normalize(query)));
        if (!foldedQuery.isEmpty() && !isKnownName) {
            choices.add(new SupplierChoice(NameNormalizer.clean(query), 0, true));
        }
        choices.add(new SupplierChoice(NOTHING, 0, false));
        supplierChoices = choices;
        supplierOptionList.setOptions(choices.stream().map(this::buildSupplierOption).toList());
        supplierOptionList.select(selectedIndex);
    }

    private Node buildSupplierOption(SupplierChoice choice) {
        Node option;
        if (choice.isNew()) {
            option = Nodes.label(String.format(NEW_SUPPLIER_OPTION, choice.name()), T18, BOLD, ACCENT_DARK);
        } else if (choice.name().isEmpty()) {
            option = Nodes.row(
                    OPTION_CONTENT,
                    Nodes.label(NO_SUPPLIER, T18, SEMIBOLD),
                    Nodes.spacer(),
                    Nodes.label(NO_SUPPLIER_NOTE, T18, MEDIUM, INK2));
        } else {
            option = Nodes.row(
                    OPTION_CONTENT,
                    Nodes.label(choice.name(), T18, SEMIBOLD),
                    Nodes.spacer(),
                    Nodes.label(
                            Formats.count(choice.activeProductCount(), PRODUCT_SINGULAR, PRODUCT_PLURAL),
                            T18, MEDIUM, INK2));
        }
        return option;
    }

    private void chooseSupplier(int choiceIndex) {
        chosenSupplier = supplierChoices.get(choiceIndex);
        lineRows.clear();
        lineRowsVBox.getChildren().clear();
        currentRow = null;
        if (!chosenSupplier.isNew() && !chosenSupplier.name().isEmpty()) {
            products.stream()
                    .filter(ProductDTO::isActive)
                    .filter(product -> product.supplierName().equals(chosenSupplier.name()))
                    .forEach(product -> addLine(product, false));
        }
        supplierNameLabel.setText(chosenSupplier.name().isEmpty() ? NO_SUPPLIER : chosenSupplier.name());
        Nodes.setShown(newSupplierChipLabel, chosenSupplier.isNew());
        currentRow = lineRows.isEmpty() ? null : lineRows.getFirst();
        showStep(true);
        refreshLines();
        focusCurrentCellOrAddField();
    }

    private void showStep(boolean isLinesStep) {
        isOnLinesStep = isLinesStep;
        Nodes.setShown(supplierStepVBox, !isLinesStep);
        Nodes.setShown(linesStepVBox, isLinesStep);
        Nodes.setShown(summaryHBox, isLinesStep);
        dialogFrame.setMaxWidth(isLinesStep ? LINES_STEP_WIDTH : SUPPLIER_STEP_WIDTH);
        dialogFrame.setPrefWidth(isLinesStep ? LINES_STEP_WIDTH : SUPPLIER_STEP_WIDTH);
        primaryActionButton.setLabel(isLinesStep ? SAVE : CONTINUE);
        primaryActionButton.setShortcut(isLinesStep ? F12 : ENTER);
        messageBannerView.hide();
        hasWarnedAboutLeaving = false;
    }

    private PurchaseLineRow addLine(ProductDTO product, boolean isAddedByHand) {
        Optional<PurchaseLineRow> existingRow =
                lineRows.stream().filter(row -> row.product().id() == product.id()).findFirst();
        PurchaseLineRow row = existingRow.orElseGet(() -> createRow(product, isAddedByHand));
        messageBannerView.hide();
        return row;
    }

    private PurchaseLineRow createRow(ProductDTO product, boolean isAddedByHand) {
        PurchaseLineRow row = new PurchaseLineRow(
                product,
                PhotoView.of(workspace.photos().find(product.imageFile()), ROW_PHOTO_SIZE),
                isAddedByHand ? supplierChip(product) : NOTHING);
        for (TextField cell : List.of(row.quantityTextField(), row.costTextField())) {
            cell.textProperty().addListener((_, _, _) -> onCellEdited());
            cell.focusedProperty().addListener((_, _, isFocused) -> onCellFocusChanged(row, isFocused));
        }
        lineRows.add(row);
        lineRowsVBox.getChildren().add(row);
        return row;
    }

    private String supplierChip(ProductDTO product) {
        String chipText = NOTHING;
        if (!chosenSupplier.name().isEmpty() && product.supplierName().isEmpty()) {
            chipText = String.format(ADDED_TO_SUPPLIER, chosenSupplier.name());
        } else if (!chosenSupplier.name().isEmpty() && !product.supplierName().equals(chosenSupplier.name())) {
            chipText = String.format(FROM_OTHER_SUPPLIER, product.supplierName());
        }
        return chipText;
    }

    private void onCellEdited() {
        hasWarnedAboutLeaving = false;
        messageBannerView.hide();
        refreshLines();
    }

    private void onCellFocusChanged(PurchaseLineRow row, boolean isFocused) {
        if (isFocused) {
            currentRow = row;
            refreshLines();
            Scrolls.reveal(linesScrollPane, row);
        }
    }

    private void refreshLines() {
        long receivedCount = lineRows.stream().filter(PurchaseLineRow::isReceived).count();
        long totalCents = lineRows.stream()
                .filter(PurchaseLineRow::isReceived)
                .mapToLong(PurchaseLineRow::amountCents)
                .sum();
        for (int index = 0; index < lineRows.size(); index++) {
            lineRows.get(index).refresh(index + 1, lineRows.get(index) == currentRow && !addTextField.isFocused());
        }
        Nodes.setShown(noLinesVBox, lineRows.isEmpty());
        Nodes.setShown(linesScrollPane, !lineRows.isEmpty());
        Nodes.setShown(changeSupplierLabel, receivedCount == 0);
        receivedCountLabel.setText(
                String.format(RECEIVED_COUNT, Formats.count(receivedCount, PRODUCT_SINGULAR, PRODUCT_PLURAL)));
        totalLabel.setText(Formats.money(totalCents));
    }

    private void showMatches() {
        String query = addTextField.getText();
        boolean isSearching = ProductSearch.isNameQuery(query);
        matches = isSearching ? ProductSearch.findActiveByName(products, query, MAX_MATCHES) : List.of();
        addIconView.setIcon(query.isEmpty() ? Icon.BARCODE : Icon.SEARCH);
        matchOptionList.setOptions(matches.stream().map(this::buildMatchOption).toList());
        matchOptionList.select(0);
        Nodes.setShown(matchOptionList, !matches.isEmpty());
        Nodes.setShown(noMatchLabel, isSearching && matches.isEmpty());
        noMatchLabel.setText(String.format(NO_MATCH, query.trim()));
        refreshLines();
    }

    private Node buildMatchOption(ProductDTO product) {
        return Nodes.row(
                OPTION_CONTENT,
                PhotoView.of(workspace.photos().find(product.imageFile()), MATCH_PHOTO_SIZE),
                Nodes.growing(Nodes.label(product.name(), T18, SEMIBOLD)),
                Nodes.label(product.costCents() > 0 ? Formats.money(product.costCents()) : NOTHING, T18, MONO, BOLD));
    }

    private void addMatch(int matchIndex) {
        if (matchIndex >= 0 && matchIndex < matches.size()) {
            PurchaseLineRow row = addLine(matches.get(matchIndex), true);
            addTextField.clear();
            focusCell(row, row.quantityTextField());
        }
    }

    private void moveRow(int step) {
        int targetIndex = lineRows.indexOf(currentRow) + step;
        if (currentRow != null && targetIndex >= 0 && targetIndex < lineRows.size()) {
            PurchaseLineRow targetRow = lineRows.get(targetIndex);
            focusCell(targetRow, currentRow.costTextField().isFocused() ? targetRow.costTextField() : targetRow.quantityTextField());
        }
    }

    private void switchColumn() {
        if (currentRow != null) {
            focusCell(
                    currentRow,
                    currentRow.quantityTextField().isFocused() ? currentRow.costTextField() : currentRow.quantityTextField());
        }
    }

    private void focusCell(PurchaseLineRow row, TextField cell) {
        currentRow = row;
        cell.requestFocus();
        cell.end();
        refreshLines();
    }

    private void focusCurrentCellOrAddField() {
        if (currentRow == null) {
            addTextField.requestFocus();
        } else {
            focusCell(currentRow, currentRow.quantityTextField());
        }
    }

    private void showError(String message) {
        messageBannerView.show(BannerKind.DANGER, message, NOTHING);
    }

    private void save() {
        List<PurchaseLineDraft> receivedLines =
                lineRows.stream().filter(PurchaseLineRow::isReceived).map(PurchaseLineRow::toDraft).toList();
        if (receivedLines.isEmpty()) {
            showError(NOTHING_RECEIVED);
        } else {
            try {
                long purchaseId = managers.purchases().receive(chosenSupplier.name(), receivedLines);
                workspace.closeDialog();
                outcomeListener.accept(new PurchaseOutcome(
                        purchaseId,
                        chosenSupplier.name(),
                        receivedLines.size(),
                        PurchaseManager.totalCents(receivedLines)));
            } catch (OperationFailedException e) {
                workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
            }
        }
    }

    private record SupplierChoice(String name, int activeProductCount, boolean isNew) {
    }
}
