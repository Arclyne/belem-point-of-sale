package mx.uv.fei.belempointofsale.presentation.products;

import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class StockCountDialogController implements OverlayDialog {

    public static final String VIEW = "products/stock-count-dialog.fxml";
    private static final int MAX_QUANTITY_DIGITS = 5;
    private static final int WEIGHT_DECIMALS = 3;
    private static final int PIECE_DECIMALS = 0;
    private static final String CURRENT_STOCK = "La app dice que hay %s";
    private static final String LONE_DECIMAL_POINT = ".";
    private static final String PIECES_SUFFIX = "piezas";
    private static final String KILO_SUFFIX = "kg";
    private static final String CHANGE = "%s → %s";
    private static final String UNKNOWN_RESULT = "…";
    private static final String MISSING_COUNT = "Escribe cuántas hay.";
    private static final String SAVED_NOTE = "Existencias de «%s»: %s → %s";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the stock count";

    private final Managers managers;
    private final Workspace workspace;
    private ProductDTO product;
    private Consumer<String> savedListener;

    @FXML
    private PhotoView photoView;
    @FXML
    private Label nameLabel;
    @FXML
    private Label currentStockLabel;
    @FXML
    private FormField countFormField;
    @FXML
    private ValueRow changeValueRow;

    public StockCountDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    public void open(ProductDTO countedProduct, Consumer<String> stockSavedListener) {
        this.product = countedProduct;
        this.savedListener = stockSavedListener;
        photoView.show(workspace.photos().find(countedProduct.imageFile()));
        nameLabel.setText(countedProduct.name());
        currentStockLabel.setText(String.format(CURRENT_STOCK, ProductTexts.stock(countedProduct)));
        countFormField.setSuffix(countedProduct.isSoldByWeight() ? KILO_SUFFIX : PIECES_SUFFIX);
        countFormField.getTextField().setTextFormatter(TextFilters.decimal(
                MAX_QUANTITY_DIGITS, countedProduct.isSoldByWeight() ? WEIGHT_DECIMALS : PIECE_DECIMALS));
        countFormField.getTextField().textProperty().addListener((_, _, _) -> refreshChange());
        refreshChange();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            workspace.closeDialog();
            event.consume();
        } else if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.F12) {
            save();
            event.consume();
        }
    }

    @Override
    public void restoreFocus() {
        countFormField.getTextField().requestFocus();
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onSaveAction() {
        save();
    }

    private boolean hasCount() {
        return !countFormField.getText().isEmpty() && !countFormField.getText().equals(LONE_DECIMAL_POINT);
    }

    private String countedText() {
        return Formats.quantity(product.saleUnit(), DecimalInput.toMilli(countFormField.getText()));
    }

    private void refreshChange() {
        countFormField.clearError();
        changeValueRow.setValue(
                String.format(CHANGE, ProductTexts.stock(product), hasCount() ? countedText() : UNKNOWN_RESULT));
    }

    private void save() {
        if (hasCount()) {
            try {
                managers.products().recordStockCount(product.id(), DecimalInput.toMilli(countFormField.getText()));
                workspace.closeDialog();
                savedListener.accept(
                        String.format(SAVED_NOTE, product.name(), ProductTexts.stock(product), countedText()));
            } catch (OperationFailedException e) {
                workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
            }
        } else {
            countFormField.showError(MISSING_COUNT);
        }
    }
}
