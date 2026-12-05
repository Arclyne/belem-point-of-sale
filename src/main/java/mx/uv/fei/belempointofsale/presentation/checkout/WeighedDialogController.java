package mx.uv.fei.belempointofsale.presentation.checkout;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.logic.sale.CartLine;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.ChoiceBar;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.QuickKeys;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class WeighedDialogController implements OverlayDialog {

    public static final String VIEW = "checkout/weighed-dialog.fxml";
    private static final List<String> MODE_TITLES = List.of("Por dinero", "Por kilos");
    private static final int BY_MONEY = 0;
    private static final int BY_WEIGHT = 1;
    private static final List<String> MONEY_QUICK_LABELS = List.of("$10", "$20", "$50", "$100");
    private static final List<String> MONEY_QUICK_VALUES = List.of("10", "20", "50", "100");
    private static final List<String> WEIGHT_QUICK_LABELS = List.of("¼ kg", "½ kg", "¾ kg", "1 kg");
    private static final List<String> WEIGHT_QUICK_VALUES = List.of("0.250", "0.500", "0.750", "1");
    private static final int MAX_MONEY_DIGITS = 5;
    private static final int MONEY_DECIMALS = 2;
    private static final int MAX_WEIGHT_DIGITS = 3;
    private static final int WEIGHT_DECIMALS = 3;
    private static final int NEXT = 1;
    private static final String NOTHING = "";
    private static final String PRICE = "%s por kg";
    private static final String MONEY_CAPTION = "¿Cuánto dinero quiere?";
    private static final String WEIGHT_CAPTION = "¿Cuántos kilos?";
    private static final String MONEY_HINT = "Lo que pide el cliente: «10 pesos de queso»";
    private static final String WEIGHT_HINT = "Con punto: 0.250 son 250 gramos";
    private static final String MONEY_ERROR = "Escribe cuánto dinero, por ejemplo 10";
    private static final String WEIGHT_ERROR = "Escribe cuántos kilos, por ejemplo 0.500";
    private static final String MONEY_PROMPT = "0.00";
    private static final String WEIGHT_PROMPT = "0.000";
    private static final String CURRENCY = "$";
    private static final String KILO = "kg";
    private static final String WEIGHS = "Pesa en la báscula";
    private static final String AMOUNT = "Importe";
    private static final String NO_RESULT = "—";
    private static final String ADD = "Agregar";
    private static final String CHANGE = "Cambiar";
    private static final String QUICK_STYLE_CLASS = "quick-button";

    private final Workspace workspace;
    private ProductDTO product;
    private Consumer<CartLine> lineListener;

    @FXML
    private Label nameLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private ChoiceBar modeChoiceBar;
    @FXML
    private FormField amountFormField;
    @FXML
    private HBox quickHBox;
    @FXML
    private ValueRow resultValueRow;
    @FXML
    private ActionButton confirmActionButton;

    public WeighedDialogController(Workspace workspace) {
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        modeChoiceBar.setOptions(MODE_TITLES);
        modeChoiceBar.setOnChoice(_ -> onModeChanged(NOTHING));
        amountFormField.getTextField().textProperty().addListener((_, _, _) -> refreshResult());
    }

    public void open(ProductDTO weighedProduct, Optional<CartLine> editedLine, Consumer<CartLine> cartLineListener) {
        this.product = weighedProduct;
        this.lineListener = cartLineListener;
        nameLabel.setText(weighedProduct.name());
        priceLabel.setText(String.format(PRICE, Formats.money(weighedProduct.salePriceCents())));
        confirmActionButton.setLabel(editedLine.isPresent() ? CHANGE : ADD);
        boolean isEditingWeight = editedLine.isPresent() && !editedLine.get().hasFixedTotal();
        modeChoiceBar.select(isEditingWeight ? BY_WEIGHT : BY_MONEY);
        String initialText = NOTHING;
        if (isEditingWeight) {
            initialText = DecimalInput.milliToText(editedLine.get().quantityMilli());
        } else if (editedLine.isPresent()) {
            initialText = DecimalInput.centsToText(editedLine.get().fixedTotalCents());
        }
        onModeChanged(initialText);
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        OptionalInt quickIndex = QuickKeys.indexOf(event);
        boolean isHandled = true;
        if (keyCode == KeyCode.TAB) {
            modeChoiceBar.chooseNext(NEXT);
        } else if (quickIndex.isPresent() && quickIndex.getAsInt() < quickValues().size()) {
            amountFormField.setText(quickValues().get(quickIndex.getAsInt()));
        } else if (keyCode == KeyCode.ESCAPE) {
            workspace.closeDialog();
        } else if (keyCode == KeyCode.ENTER) {
            confirm();
        } else {
            isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        if (keyCode == KeyCode.K) {
            modeChoiceBar.chooseNext(NEXT);
        }
    }

    @Override
    public void restoreFocus() {
        amountFormField.getTextField().requestFocus();
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onConfirmAction() {
        confirm();
    }

    private boolean isByMoney() {
        return modeChoiceBar.selectedIndex() == BY_MONEY;
    }

    private List<String> quickValues() {
        return isByMoney() ? MONEY_QUICK_VALUES : WEIGHT_QUICK_VALUES;
    }

    private void onModeChanged(String initialText) {
        boolean isByMoney = isByMoney();
        amountFormField.getTextField().setTextFormatter(null);
        amountFormField.setText(initialText);
        amountFormField.getTextField().setTextFormatter(isByMoney
                ? TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS)
                : TextFilters.decimal(MAX_WEIGHT_DIGITS, WEIGHT_DECIMALS));
        amountFormField.setCaption(isByMoney ? MONEY_CAPTION : WEIGHT_CAPTION);
        amountFormField.setPrefix(isByMoney ? CURRENCY : NOTHING);
        amountFormField.setSuffix(isByMoney ? NOTHING : KILO);
        amountFormField.setPrompt(isByMoney ? MONEY_PROMPT : WEIGHT_PROMPT);
        amountFormField.setHint(isByMoney ? MONEY_HINT : WEIGHT_HINT);
        List<String> quickLabels = isByMoney ? MONEY_QUICK_LABELS : WEIGHT_QUICK_LABELS;
        quickHBox.getChildren().clear();
        for (int index = 0; index < quickLabels.size(); index++) {
            String quickValue = quickValues().get(index);
            ActionButton quickButton = ActionButton.of(quickLabels.get(index), QuickKeys.keycap(index));
            quickButton.getStyleClass().add(QUICK_STYLE_CLASS);
            quickButton.setOnAction(_ -> amountFormField.setText(quickValue));
            quickHBox.getChildren().add(quickButton);
        }
        refreshResult();
    }

    private CartLine typedLine() {
        return isByMoney()
                ? CartLine.ofMoney(product, DecimalInput.toCents(amountFormField.getText()))
                : CartLine.ofWeight(product, DecimalInput.toMilli(amountFormField.getText()));
    }

    private void refreshResult() {
        CartLine line = typedLine();
        boolean hasQuantity = line.quantityMilli() > 0;
        amountFormField.clearError();
        resultValueRow.setLabel(isByMoney() ? WEIGHS : AMOUNT);
        if (isByMoney()) {
            resultValueRow.setValue(hasQuantity ? Formats.weight(line.quantityMilli()) : NO_RESULT);
        } else {
            resultValueRow.setValue(Formats.money(line.totalCents()));
        }
        confirmActionButton.setDisable(!hasQuantity);
    }

    private void confirm() {
        CartLine line = typedLine();
        if (line.quantityMilli() > 0) {
            workspace.closeDialog();
            lineListener.accept(line);
        } else {
            amountFormField.showError(isByMoney() ? MONEY_ERROR : WEIGHT_ERROR);
        }
    }
}
