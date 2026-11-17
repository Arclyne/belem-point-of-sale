package mx.uv.fei.belempointofsale.presentation.products;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CELL_INPUT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP_NEUTRAL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.FORM_INPUT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.FORM_PREFIX;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.FORM_SUFFIX;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PURCHASE_AMOUNT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PURCHASE_COST;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PURCHASE_NAME;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PURCHASE_QUANTITY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MARKER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_NUMBER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.TABLE_ROW;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.PurchaseLineDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


final class PurchaseLineRow extends HBox {

    private static final PseudoClass SELECTED_PSEUDO_CLASS = PseudoClass.getPseudoClass("selected");
    private static final int MAX_QUANTITY_DIGITS = 5;
    private static final int WEIGHT_DECIMALS = 3;
    private static final int PIECE_DECIMALS = 0;
    private static final int MAX_MONEY_DIGITS = 5;
    private static final int MONEY_DECIMALS = 2;
    private static final double MARKER_SIZE = 20;
    private static final long MILLI_PER_PIECE = 1000;
    private static final long ONE_MORE = 1;
    private static final String NOTHING = "";
    private static final String STOCK = "Hay %s";
    private static final String STOCK_AFTER = "Hay %s → %s";
    private static final String NO_AMOUNT = "—";
    private static final String QUANTITY_PROMPT = "—";
    private static final String COST_PROMPT = "0.00";
    private static final String CURRENCY = "$";
    private static final String KILO = "kg";

    private final ProductDTO product;
    private final TextField quantityTextField = new TextField();
    private final TextField costTextField = new TextField();
    private final StackPane markerHolder = new StackPane();
    private final Label stockLabel = Nodes.label(NOTHING, T15, MEDIUM, INK2);
    private final Label amountLabel = Nodes.label(NO_AMOUNT, T17, MONO, BOLD, PURCHASE_AMOUNT);

    PurchaseLineRow(ProductDTO product, PhotoView photoView, String chipText) {
        this.product = product;
        quantityTextField.setTextFormatter(TextFilters.decimal(
                MAX_QUANTITY_DIGITS, product.isSoldByWeight() ? WEIGHT_DECIMALS : PIECE_DECIMALS));
        costTextField.setTextFormatter(TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS));
        quantityTextField.setPromptText(QUANTITY_PROMPT);
        costTextField.setPromptText(COST_PROMPT);
        costTextField.setText(DecimalInput.centsToText(product.costCents()));
        HBox nameRow = Nodes.row(PURCHASE_NAME, Nodes.label(product.name(), T17, BOLD));
        if (!chipText.isEmpty()) {
            nameRow.getChildren().add(Nodes.label(chipText, CHIP, CHIP_NEUTRAL));
        }
        VBox names = Nodes.column(ROW_MAIN, nameRow, stockLabel);
        HBox quantityCell = Nodes.row(FORM_INPUT, Nodes.growing(quantityTextField));
        if (product.saleUnit() == SaleUnit.KILOGRAM) {
            quantityCell.getChildren().add(Nodes.label(KILO, FORM_SUFFIX));
        }
        quantityCell.getStyleClass().addAll(CELL_INPUT, PURCHASE_QUANTITY);
        HBox costCell = Nodes.row(FORM_INPUT, Nodes.label(CURRENCY, FORM_PREFIX), Nodes.growing(costTextField));
        costCell.getStyleClass().addAll(CELL_INPUT, PURCHASE_COST);
        markerHolder.getStyleClass().add(ROW_MARKER);
        getChildren().addAll(markerHolder, photoView, Nodes.growing(names), quantityCell, costCell, amountLabel);
        getStyleClass().add(TABLE_ROW);
    }

    ProductDTO product() {
        return product;
    }

    TextField quantityTextField() {
        return quantityTextField;
    }

    TextField costTextField() {
        return costTextField;
    }

    long quantityMilli() {
        return DecimalInput.toMilli(quantityTextField.getText());
    }

    boolean isReceived() {
        return quantityMilli() > 0;
    }

    boolean hasFocus() {
        return quantityTextField.isFocused() || costTextField.isFocused();
    }

    long amountCents() {
        return Amounts.forQuantity(DecimalInput.toCents(costTextField.getText()), quantityMilli());
    }

    PurchaseLineDraft toDraft() {
        return new PurchaseLineDraft(product.id(), quantityMilli(), DecimalInput.toCents(costTextField.getText()));
    }

    void addOnePiece() {
        quantityTextField.setText(String.valueOf(DecimalInput.toMilli(quantityTextField.getText()) / MILLI_PER_PIECE + ONE_MORE));
    }

    void refresh(int number, boolean isCurrent) {
        Node marker = Nodes.label(String.valueOf(number), ROW_NUMBER);
        if (isReceived()) {
            marker = Nodes.icon(Icon.CHECK, MARKER_SIZE, ACCENT_ICON);
        } else if (isCurrent) {
            marker = Nodes.icon(Icon.ARROW_RIGHT, MARKER_SIZE, ACCENT_ICON);
        }
        markerHolder.getChildren().setAll(marker);
        pseudoClassStateChanged(SELECTED_PSEUDO_CLASS, isCurrent);
        String stockNow = Formats.quantity(product.saleUnit(), product.stockMilli());
        String stockAfter = Formats.quantity(product.saleUnit(), product.stockMilli() + quantityMilli());
        stockLabel.setText(isReceived() ? String.format(STOCK_AFTER, stockNow, stockAfter) : String.format(STOCK, stockNow));
        amountLabel.setText(isReceived() ? Formats.money(amountCents()) : NO_AMOUNT);
    }
}
