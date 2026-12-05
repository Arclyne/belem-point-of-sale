package mx.uv.fei.belempointofsale.presentation.products;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.dto.SupplierDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.logic.product.InvalidProductException;
import mx.uv.fei.belempointofsale.logic.product.ProductField;
import mx.uv.fei.belempointofsale.logic.product.ProductIssue;
import mx.uv.fei.belempointofsale.logic.product.ProductManager;
import mx.uv.fei.belempointofsale.logic.product.ProductSearch;
import mx.uv.fei.belempointofsale.logic.product.ProductValidationContext;
import mx.uv.fei.belempointofsale.logic.product.ProductValidator;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.ChoiceBar;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.FieldFocus;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmChoice;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmRequest;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class ProductFormDialogController implements OverlayDialog {

    public static final String VIEW = "products/product-form-dialog.fxml";
    private static final List<String> UNIT_TITLES = List.of("Pieza", "Kilo");
    private static final List<SaleUnit> UNITS = List.of(SaleUnit.PIECE, SaleUnit.KILOGRAM);
    private static final int MAX_NAME_LENGTH = 60;
    private static final int MAX_BARCODE_LENGTH = 48;
    private static final int MAX_MONEY_DIGITS = 5;
    private static final int MONEY_DECIMALS = 2;
    private static final int MAX_QUANTITY_DIGITS = 5;
    private static final int WEIGHT_DECIMALS = 3;
    private static final int PIECE_DECIMALS = 0;
    private static final int MAX_SUGGESTIONS = 4;
    private static final int FIRST_COLUMN = 0;
    private static final int BOTH_COLUMNS = 2;
    private static final int FORWARD = 1;
    private static final int BACKWARD = -1;
    private static final char DECIMAL_POINT = '.';
    private static final String NOTHING = "";
    private static final String NEW_TITLE = "Nuevo producto";
    private static final String EDIT_TITLE = "Editar producto";
    private static final String PER_KILO_SUFFIX = "por kg";
    private static final String KILO_SUFFIX = "kg";
    private static final String NAME_HINT = "Con marca y tamaño, como lo buscarías al cobrar.";
    private static final String BARCODE_SCANNED_HINT = "Código leído del lector.";
    private static final String BARCODE_FOCUSED_HINT =
            "Con el lector, escanea el producto en cualquier campo y el código se pone aquí.";
    private static final String BARCODE_EMPTY_HINT = "Sin código, se busca por nombre al cobrar.";
    private static final String NEW_CATEGORY_HINT = "Se crea la categoría «%s»";
    private static final String NEW_SUPPLIER_HINT = "Se crea el proveedor «%s»";
    private static final String PROFIT_HINT = "Ganas %s %s (%d %%)";
    private static final String PER_PIECE = "por pieza";
    private static final String PER_KILO = "por kg";
    private static final String LOSS_HINT = "Se vende más barato de lo que cuesta";
    private static final String CHOOSE_PHOTO = "Elegir foto";
    private static final String CHANGE_PHOTO = "Cambiar foto";
    private static final String PHOTO_FAILED_TITLE = "No se pudo usar esa imagen";
    private static final String PHOTO_FAILED_TEXT = "Prueba con una foto JPG o PNG.";
    private static final String UNSAVED_TITLE = "Hay cambios sin guardar";
    private static final String UNSAVED_TEXT = "Aprieta Esc otra vez para salir sin guardar, o F12 para guardar.";
    private static final String DEACTIVATE_TITLE = "¿Desactivar «%s»?";
    private static final String DEACTIVATE_MESSAGE = "Ya no sale al cobrar ni en la lista. Sus ventas se conservan y "
            + "lo puedes activar otra vez desde «Desactivados».";
    private static final String DEACTIVATE_YES = "Sí, desactivar";
    private static final String DEACTIVATE_NO = "No";
    private static final String ENTER_KEYCAP = "Enter";
    private static final String SUGGESTION_STYLE_CLASS = "suggestion-chip";
    private static final String SUGGESTION_NOTE_STYLE_CLASS = "form-message";
    private static final String WARNING_HINT_STYLE_CLASS = "warning-hint";
    private static final String OK_HINT_STYLE_CLASS = "ok-hint";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the product from the form";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the data the product form needs";
    private static final String DEACTIVATE_FAILED_MESSAGE = "Could not deactivate the product";

    private final ProductManager productManager;
    private final Managers managers;
    private final Workspace workspace;
    private final Map<ProductField, FormField> issueFields = new EnumMap<>(ProductField.class);
    private List<ProductDTO> existingProducts = List.of();
    private List<String> categoryNames = List.of();
    private List<String> supplierNames = List.of();
    private Optional<ProductDTO> editedProduct = Optional.empty();
    private Consumer<ProductFormOutcome> outcomeListener;
    private FieldFocus fieldFocus;
    private String imageFile = NOTHING;
    private boolean isDirty;
    private boolean hasWarnedAboutLeaving;
    private boolean hasScannedBarcode;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private PhotoView photoView;
    @FXML
    private ActionButton choosePhotoActionButton;
    @FXML
    private ActionButton removePhotoActionButton;
    @FXML
    private Label photoHintLabel;
    @FXML
    private ChoiceBar unitChoiceBar;
    @FXML
    private FormField nameFormField;
    @FXML
    private FormField barcodeFormField;
    @FXML
    private FormField categoryFormField;
    @FXML
    private FormField supplierFormField;
    @FXML
    private FormField priceFormField;
    @FXML
    private FormField costFormField;
    @FXML
    private FormField stockFormField;
    @FXML
    private FormField minimumFormField;
    @FXML
    private BannerView noticeBannerView;
    @FXML
    private ActionButton deactivateActionButton;

    public ProductFormDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.productManager = managers.products();
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        issueFields.put(ProductField.NAME, nameFormField);
        issueFields.put(ProductField.BARCODE, barcodeFormField);
        issueFields.put(ProductField.SALE_PRICE, priceFormField);
        unitChoiceBar.setOptions(UNIT_TITLES);
        unitChoiceBar.setOnChoice(_ -> onUnitChanged());
        nameFormField.getTextField().setTextFormatter(TextFilters.maxLength(MAX_NAME_LENGTH));
        barcodeFormField.getTextField().setTextFormatter(TextFilters.barcode(MAX_BARCODE_LENGTH));
        categoryFormField.getTextField().setTextFormatter(TextFilters.maxLength(MAX_NAME_LENGTH));
        supplierFormField.getTextField().setTextFormatter(TextFilters.maxLength(MAX_NAME_LENGTH));
        priceFormField.getTextField().setTextFormatter(TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS));
        costFormField.getTextField().setTextFormatter(TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS));
    }

    public void open(ProductFormRequest request, Consumer<ProductFormOutcome> formOutcomeListener) {
        this.outcomeListener = formOutcomeListener;
        this.editedProduct = request.editedProduct();
        loadSuggestions();
        dialogFrame.setTitle(editedProduct.isPresent() ? EDIT_TITLE : NEW_TITLE);
        dialogFrame.setIcon(editedProduct.isPresent() ? Icon.BOX : Icon.PLUS);
        Nodes.setShown(deactivateActionButton, editedProduct.isPresent());
        Nodes.setShown(stockFormField, editedProduct.isEmpty());
        if (editedProduct.isPresent()) {
            GridPane.setColumnIndex(minimumFormField, FIRST_COLUMN);
            GridPane.setColumnSpan(minimumFormField, BOTH_COLUMNS);
        }
        nameFormField.setText(request.presetName());
        barcodeFormField.setText(request.presetBarcode());
        editedProduct.ifPresent(this::fillFrom);
        applyUnit();
        showPhoto();
        List<Node> fieldOrder = editedProduct.isPresent()
                ? List.of(nameFormField.getTextField(), barcodeFormField.getTextField(), unitChoiceBar,
                        categoryFormField.getTextField(), supplierFormField.getTextField(),
                        priceFormField.getTextField(), costFormField.getTextField(),
                        minimumFormField.getTextField())
                : List.of(nameFormField.getTextField(), barcodeFormField.getTextField(), unitChoiceBar,
                        categoryFormField.getTextField(), supplierFormField.getTextField(),
                        priceFormField.getTextField(), costFormField.getTextField(), stockFormField.getTextField(),
                        minimumFormField.getTextField());
        fieldFocus = new FieldFocus(fieldOrder);
        fieldFocus.setOnFocus(_ -> onFocusMoved());
        for (FormField formField : List.of(nameFormField, barcodeFormField, categoryFormField, supplierFormField,
                priceFormField, costFormField, stockFormField, minimumFormField)) {
            formField.getTextField().textProperty().addListener((_, _, _) -> onFieldEdited());
        }
        fieldFocus.remember(startingField(request));
        refreshHints();
        isDirty = false;
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isOnUnit = fieldFocus.current() == unitChoiceBar;
        boolean isSaveKey = keyCode == KeyCode.F12 || keyCode == KeyCode.ENTER && event.isShortcutDown();
        if (isSaveKey) {
            save();
        } else if (keyCode == KeyCode.ESCAPE) {
            leave();
        } else if (keyCode == KeyCode.ENTER && fieldFocus.isOnLast()) {
            save();
        } else if (keyCode == KeyCode.ENTER || keyCode == KeyCode.DOWN || keyCode == KeyCode.TAB && !event.isShiftDown()) {
            fieldFocus.move(FORWARD);
        } else if (keyCode == KeyCode.UP || keyCode == KeyCode.TAB) {
            fieldFocus.move(BACKWARD);
        } else if (isOnUnit && Set.of(KeyCode.LEFT, KeyCode.RIGHT, KeyCode.SPACE).contains(keyCode)) {
            unitChoiceBar.chooseNext(FORWARD);
        }
        if (Set.of(KeyCode.F12, KeyCode.ESCAPE, KeyCode.ENTER, KeyCode.DOWN, KeyCode.UP, KeyCode.TAB).contains(keyCode)
                || isOnUnit) {
            event.consume();
        }
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        boolean isOnUnit = fieldFocus.current() == unitChoiceBar;
        if (isOnUnit && keyCode == KeyCode.P) {
            unitChoiceBar.choose(UNITS.indexOf(SaleUnit.PIECE));
        } else if (isOnUnit && keyCode == KeyCode.K) {
            unitChoiceBar.choose(UNITS.indexOf(SaleUnit.KILOGRAM));
        }
    }

    @Override
    public void restoreFocus() {
        fieldFocus.restore();
    }

    @Override
    public boolean canAcceptScans() {
        return true;
    }

    @Override
    public void handleBarcodeScanned(String barcode) {
        barcodeFormField.setText(barcode.length() > MAX_BARCODE_LENGTH ? NOTHING : barcode);
        hasScannedBarcode = true;
        refreshHints();
    }

    @FXML
    private void onChoosePhotoAction() {
        Optional<Path> chosenFile = workspace.chooseImageFile();
        try {
            if (chosenFile.isPresent()) {
                imageFile = productManager.importImage(chosenFile.get());
                isDirty = true;
                noticeBannerView.hide();
            }
        } catch (OperationFailedException _) {
            noticeBannerView.show(BannerKind.DANGER, PHOTO_FAILED_TITLE, PHOTO_FAILED_TEXT);
        }
        showPhoto();
    }

    @FXML
    private void onRemovePhotoAction() {
        imageFile = NOTHING;
        isDirty = true;
        showPhoto();
    }

    @FXML
    private void onDeactivateAction() {
        ProductDTO product = editedProduct.orElseThrow();
        ConfirmRequest request = new ConfirmRequest(
                String.format(DEACTIVATE_TITLE, product.name()),
                Icon.WARNING,
                DEACTIVATE_MESSAGE,
                List.of(),
                new ConfirmChoice(DEACTIVATE_YES, NOTHING, Set.of(), ConfirmChoice.DANGER),
                new ConfirmChoice(DEACTIVATE_NO, ENTER_KEYCAP, Set.of(KeyCode.ENTER), ConfirmChoice.HIGHLIGHTED));
        Optional<ConfirmDialogController> confirmDialog = workspace.openDialog(ConfirmDialogController.VIEW);
        confirmDialog.ifPresent(dialog -> dialog.open(request, () -> deactivate(product)));
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onSaveAction() {
        save();
    }

    private void loadSuggestions() {
        try {
            existingProducts = productManager.listProducts();
            categoryNames = ProductSearch.categoryNames(existingProducts);
            supplierNames = managers.purchases().listSuppliers().stream().map(SupplierDTO::name).toList();
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
    }

    private void fillFrom(ProductDTO product) {
        nameFormField.setText(product.name());
        barcodeFormField.setText(product.barcode());
        unitChoiceBar.select(UNITS.indexOf(product.saleUnit()));
        categoryFormField.setText(product.categoryName());
        supplierFormField.setText(product.supplierName());
        priceFormField.setText(DecimalInput.centsToText(product.salePriceCents()));
        costFormField.setText(DecimalInput.centsToText(product.costCents()));
        minimumFormField.setText(DecimalInput.milliToText(product.minimumStockMilli()));
        imageFile = product.imageFile();
    }

    private Node startingField(ProductFormRequest request) {
        Node startingField = nameFormField.getTextField();
        if (request.editedProduct().isPresent()) {
            startingField = priceFormField.getTextField();
        } else if (!request.presetName().isEmpty()) {
            startingField = barcodeFormField.getTextField();
        }
        return startingField;
    }

    private SaleUnit unit() {
        return UNITS.get(unitChoiceBar.selectedIndex());
    }

    private void onUnitChanged() {
        isDirty = true;
        applyUnit();
        refreshHints();
    }

    private void applyUnit() {
        boolean isByWeight = unit() == SaleUnit.KILOGRAM;
        int quantityDecimals = isByWeight ? WEIGHT_DECIMALS : PIECE_DECIMALS;
        priceFormField.setSuffix(isByWeight ? PER_KILO_SUFFIX : NOTHING);
        costFormField.setSuffix(isByWeight ? PER_KILO_SUFFIX : NOTHING);
        for (FormField quantityField : List.of(stockFormField, minimumFormField)) {
            String keptText = isByWeight ? quantityField.getText() : wholePart(quantityField.getText());
            quantityField.getTextField().setTextFormatter(null);
            quantityField.setText(keptText);
            quantityField.getTextField()
                    .setTextFormatter(TextFilters.decimal(MAX_QUANTITY_DIGITS, quantityDecimals));
            quantityField.setSuffix(isByWeight ? KILO_SUFFIX : NOTHING);
        }
    }

    private String wholePart(String decimalText) {
        int pointIndex = decimalText.indexOf(DECIMAL_POINT);
        return pointIndex < 0 ? decimalText : decimalText.substring(0, pointIndex);
    }

    private void showPhoto() {
        photoView.show(workspace.photos().find(imageFile));
        choosePhotoActionButton.setLabel(imageFile.isEmpty() ? CHOOSE_PHOTO : CHANGE_PHOTO);
        Nodes.setShown(removePhotoActionButton, !imageFile.isEmpty());
        Nodes.setShown(photoHintLabel, imageFile.isEmpty());
    }

    private void onFieldEdited() {
        isDirty = true;
        hasWarnedAboutLeaving = false;
        hasScannedBarcode = hasScannedBarcode && !barcodeFormField.getTextField().isFocused();
        noticeBannerView.hide();
        refreshHints();
    }

    private void onFocusMoved() {
        Node focusedField = fieldFocus.current();
        dialogFrame.reveal(focusedField == unitChoiceBar ? focusedField : focusedField.getParent().getParent());
        refreshHints();
    }

    private void refreshHints() {
        showIssues(ProductValidator.validate(
                draft(), new ProductValidationContext(editedId(), existingProducts, false)));
        nameFormField.setHint(nameFormField.getTextField().isFocused() ? NAME_HINT : NOTHING);
        refreshBarcodeHint();
        refreshSuggestions(categoryFormField, categoryNames, NEW_CATEGORY_HINT);
        refreshSuggestions(supplierFormField, supplierNames, NEW_SUPPLIER_HINT);
        refreshProfitHint();
    }

    private void refreshBarcodeHint() {
        barcodeFormField.getStyleClass().remove(OK_HINT_STYLE_CLASS);
        if (hasScannedBarcode) {
            barcodeFormField.setHint(BARCODE_SCANNED_HINT);
            barcodeFormField.getStyleClass().add(OK_HINT_STYLE_CLASS);
        } else if (barcodeFormField.getTextField().isFocused()) {
            barcodeFormField.setHint(BARCODE_FOCUSED_HINT);
        } else {
            barcodeFormField.setHint(barcodeFormField.getText().isEmpty() ? BARCODE_EMPTY_HINT : NOTHING);
        }
    }

    private void refreshSuggestions(FormField formField, List<String> knownNames, String newNameHint) {
        String typedName = formField.getText().trim();
        boolean isFocused = formField.getTextField().isFocused();
        formField.getExtras().clear();
        if (isFocused) {
            for (String suggestion : ProductSearch.suggestNames(knownNames, typedName, MAX_SUGGESTIONS)) {
                Label chip = Nodes.label(suggestion, SUGGESTION_STYLE_CLASS);
                chip.setOnMouseClicked(_ -> pickSuggestion(formField, suggestion));
                formField.getExtras().add(chip);
            }
            if (!typedName.isEmpty() && !ProductSearch.hasName(knownNames, typedName)) {
                formField.getExtras().add(
                        Nodes.label(String.format(newNameHint, typedName), SUGGESTION_NOTE_STYLE_CLASS));
            }
        }
        formField.showExtras(isFocused && !formField.getExtras().isEmpty());
    }

    private void pickSuggestion(FormField formField, String suggestion) {
        formField.setText(suggestion);
        fieldFocus.focus(formField.getTextField());
        fieldFocus.move(FORWARD);
    }

    private void refreshProfitHint() {
        long priceCents = DecimalInput.toCents(priceFormField.getText());
        long costCents = DecimalInput.toCents(costFormField.getText());
        long profitCents = priceCents - costCents;
        costFormField.getStyleClass().remove(WARNING_HINT_STYLE_CLASS);
        if (priceCents == 0 || costCents == 0) {
            costFormField.setHint(NOTHING);
        } else if (profitCents >= 0) {
            costFormField.setHint(String.format(
                    PROFIT_HINT,
                    Formats.money(profitCents),
                    Formats.perUnit(unit(), PER_PIECE, PER_KILO),
                    Amounts.percentOf(profitCents, costCents)));
        } else {
            costFormField.setHint(LOSS_HINT);
            costFormField.getStyleClass().add(WARNING_HINT_STYLE_CLASS);
        }
    }

    private void showIssues(List<ProductIssue> issues) {
        issueFields.values().forEach(FormField::clearError);
        for (ProductIssue issue : issues) {
            issueFields.get(issue.field()).showError(ProductTexts.issueMessage(issue));
        }
    }

    private long editedId() {
        return editedProduct.map(ProductDTO::id).orElse(ProductManager.NEW_PRODUCT_ID);
    }

    private ProductDraft draft() {
        return new ProductDraft(
                nameFormField.getText(),
                barcodeFormField.getText(),
                unit(),
                categoryFormField.getText().trim(),
                supplierFormField.getText().trim(),
                DecimalInput.toCents(priceFormField.getText()),
                DecimalInput.toCents(costFormField.getText()),
                DecimalInput.toMilli(stockFormField.getText()),
                DecimalInput.toMilli(minimumFormField.getText()),
                imageFile);
    }

    private void save() {
        try {
            long productId = editedId();
            if (editedProduct.isPresent()) {
                productManager.update(productId, draft());
            } else {
                productId = productManager.create(draft());
            }
            Optional<ProductDTO> savedProduct = ProductSearch.findById(productManager.listProducts(), productId);
            ProductFormResult result = editedProduct.isPresent() ? ProductFormResult.UPDATED : ProductFormResult.CREATED;
            workspace.closeDialog();
            savedProduct.ifPresent(product -> outcomeListener.accept(new ProductFormOutcome(result, product)));
        } catch (InvalidProductException e) {
            showIssues(e.issues());
            fieldFocus.focus(issueFields.get(e.issues().getFirst().field()).getTextField());
        } catch (OperationFailedException e) {
            workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
        }
    }

    private void leave() {
        if (isDirty && !hasWarnedAboutLeaving) {
            hasWarnedAboutLeaving = true;
            noticeBannerView.show(BannerKind.WARNING, UNSAVED_TITLE, UNSAVED_TEXT);
            dialogFrame.reveal(noticeBannerView);
        } else {
            workspace.closeDialog();
        }
    }

    private void deactivate(ProductDTO product) {
        try {
            productManager.setActive(product.id(), false);
            workspace.closeDialog();
            outcomeListener.accept(new ProductFormOutcome(ProductFormResult.DEACTIVATED, product));
        } catch (OperationFailedException e) {
            workspace.reportFailure(DEACTIVATE_FAILED_MESSAGE, e);
        }
    }
}
