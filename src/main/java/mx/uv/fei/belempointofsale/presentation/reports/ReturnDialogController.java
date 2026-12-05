package mx.uv.fei.belempointofsale.presentation.reports;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_DARK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOX_NEUTRAL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOX_OK_CENTERED;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CELL_INPUT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CENTERED_LINE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.EXTRABOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.FORM_INPUT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.FORM_SUFFIX;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.RETURN_AMOUNT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.RETURN_QUANTITY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.RETURN_SOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEPARATED;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T28;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T56;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.TABLE_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_LARGE;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleLineDTO;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.sale.ReturnManager;
import mx.uv.fei.belempointofsale.logic.sale.ReturnQuote;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.FieldFocus;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.QuickKeys;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.dialog.MessageDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.MessageRequest;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class ReturnDialogController implements OverlayDialog {

    public static final String VIEW = "reports/return-dialog.fxml";
    private static final PseudoClass SELECTED_PSEUDO_CLASS = PseudoClass.getPseudoClass("selected");
    private static final int MAX_QUANTITY_DIGITS = 4;
    private static final int WEIGHT_DECIMALS = 3;
    private static final int PIECE_DECIMALS = 0;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final double ROW_PHOTO_SIZE = 40;
    private static final long NOTHING_OWED = 0;
    private static final long NO_QUANTITY = 0;
    private static final String NOTHING = "";
    private static final String TITLE = "Devolver de la venta · %s";
    private static final String EACH = "%s c/u";
    private static final String PER_KILO = "%s por kg";
    private static final String ALREADY_RETURNED = " · ya devolvió %s";
    private static final String FULLY_RETURNED = "Ya se devolvió";
    private static final String NO_AMOUNT = "—";
    private static final String QUANTITY_PROMPT = "0";
    private static final String KILO = "kg";
    private static final String RETURNS = "Se devuelve";
    private static final String LOWERS_DEBT = "Baja la deuda de %s";
    private static final String CASH_BACK = "Entregas en efectivo";
    private static final String EXCESS = "De «%s» solo quedan %s por devolver.";
    private static final String NOTHING_RETURNED = "Escribe cuántos devuelve de al menos un artículo.";
    private static final String DONE_TITLE = "Devolución hecha";
    private static final String DONE_CASH = "Entrega en efectivo";
    private static final String DONE_NO_CASH = "No hay que entregar efectivo";
    private static final String DONE_NO_CASH_NOTE = "Todo se descontó de lo que debía";
    private static final String DONE_DEBT_LOWERED = "La deuda de %s bajó";
    private static final String DONE_DEBT_NOW = "Ahora debe %s";
    private static final String DONE_STOCK = "Los productos ya regresaron a las existencias.";
    private static final String DONE_STOCK_AND_CASH =
            "Los productos ya regresaron a las existencias y el efectivo sale de la caja.";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the customer of the returned sale";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the return";

    private final Managers managers;
    private final Workspace workspace;
    private final Map<Long, TextField> quantityFields = new HashMap<>();
    private final Map<Long, Label> amountLabels = new HashMap<>();
    private final Map<Long, HBox> lineRows = new HashMap<>();
    private SaleDTO sale;
    private Runnable returnedListener;
    private Optional<FieldFocus> fieldFocus = Optional.empty();
    private long customerDebtCents;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private VBox lineRowsVBox;
    @FXML
    private BannerView errorBannerView;
    @FXML
    private VBox totalsVBox;
    @FXML
    private ActionButton returnActionButton;

    public ReturnDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    public void open(SaleDTO returnedSale, Runnable saleReturnedListener) {
        this.sale = returnedSale;
        this.returnedListener = saleReturnedListener;
        customerDebtCents = loadCustomerDebt();
        dialogFrame.setTitle(String.format(TITLE, DateLabels.dayAndTime(returnedSale.soldAt(), workspace.today())));
        lineRowsVBox.getChildren().setAll(returnedSale.lines().stream().map(this::buildLine).toList());
        List<TextField> fields = returnedSale.lines().stream()
                .filter(line -> !line.isFullyReturned())
                .map(line -> quantityFields.get(line.id()))
                .toList();
        if (!fields.isEmpty()) {
            fieldFocus = Optional.of(new FieldFocus(fields));
            fieldFocus.get().setOnFocus(_ -> refresh());
        }
        refresh();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isHandled = true;
        if (keyCode == KeyCode.DOWN || keyCode == KeyCode.TAB && !event.isShiftDown()) {
            fieldFocus.ifPresent(focus -> focus.move(NEXT));
        } else if (keyCode == KeyCode.UP || keyCode == KeyCode.TAB) {
            fieldFocus.ifPresent(focus -> focus.move(PREVIOUS));
        } else if (QuickKeys.indexOf(event).equals(OptionalInt.of(0))) {
            onReturnAllAction();
        } else if (keyCode == KeyCode.ESCAPE) {
            workspace.closeDialog();
        } else if (keyCode == KeyCode.ENTER || keyCode == KeyCode.F12) {
            save();
        } else {
            isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @Override
    public void restoreFocus() {
        fieldFocus.ifPresent(FieldFocus::restore);
    }

    @FXML
    private void onReturnAllAction() {
        for (SaleLineDTO line : sale.lines()) {
            if (!line.isFullyReturned()) {
                quantityFields.get(line.id()).setText(DecimalInput.milliToText(line.remainingMilli()));
            }
        }
    }

    @FXML
    private void onBackAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onReturnAction() {
        save();
    }

    private long loadCustomerDebt() {
        long debtCents = 0;
        try {
            debtCents = CustomerManager.findById(managers.customers().listCustomers(), sale.customerId())
                    .map(CustomerDTO::debtCents)
                    .orElse(NOTHING_OWED);
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
        return debtCents;
    }

    private Node buildLine(SaleLineDTO line) {
        boolean isByWeight = line.saleUnit() == SaleUnit.KILOGRAM;
        String unitPrice = String.format(isByWeight ? PER_KILO : EACH, Formats.money(line.unitPriceCents()));
        String alreadyReturned = line.returnedMilli() > 0
                ? String.format(ALREADY_RETURNED, Formats.quantity(line.saleUnit(), line.returnedMilli()))
                : NOTHING;
        TextField quantityField = new TextField();
        quantityField.setPromptText(QUANTITY_PROMPT);
        quantityField.setTextFormatter(
                TextFilters.decimal(MAX_QUANTITY_DIGITS, isByWeight ? WEIGHT_DECIMALS : PIECE_DECIMALS));
        quantityField.textProperty().addListener((_, _, _) -> refresh());
        HBox quantityCell = Nodes.row(FORM_INPUT, Nodes.growing(quantityField));
        if (isByWeight) {
            quantityCell.getChildren().add(Nodes.label(KILO, FORM_SUFFIX));
        }
        quantityCell.getStyleClass().addAll(CELL_INPUT, RETURN_QUANTITY);
        Label amountLabel = Nodes.label(NO_AMOUNT, T17, MONO, BOLD, RETURN_AMOUNT);
        Node returnedCell = line.isFullyReturned()
                ? Nodes.label(FULLY_RETURNED, T15, SEMIBOLD, INK2, RETURN_QUANTITY)
                : quantityCell;
        HBox row = Nodes.row(
                TABLE_ROW,
                PhotoView.of(workspace.photos().find(line.imageFile()), ROW_PHOTO_SIZE),
                Nodes.growing(Nodes.column(
                        ROW_MAIN,
                        Nodes.label(line.productName(), T17, BOLD),
                        Nodes.label(unitPrice + alreadyReturned, T15, MEDIUM, INK2))),
                Nodes.label(Formats.quantity(line.saleUnit(), line.quantityMilli()), T17, MONO, BOLD, RETURN_SOLD),
                returnedCell,
                amountLabel);
        quantityFields.put(line.id(), quantityField);
        amountLabels.put(line.id(), amountLabel);
        lineRows.put(line.id(), row);
        return row;
    }

    private Map<Long, Long> typedQuantities() {
        Map<Long, Long> quantities = new HashMap<>();
        for (SaleLineDTO line : sale.lines()) {
            long returnedMilli = DecimalInput.toMilli(quantityFields.get(line.id()).getText());
            if (returnedMilli > 0 && !line.isFullyReturned()) {
                quantities.put(line.id(), returnedMilli);
            }
        }
        return quantities;
    }

    private void refresh() {
        Map<Long, Long> quantities = typedQuantities();
        ReturnQuote quote = ReturnManager.quote(sale, quantities, customerDebtCents);
        for (SaleLineDTO line : sale.lines()) {
            long returnedMilli = quantities.getOrDefault(line.id(), NO_QUANTITY);
            amountLabels.get(line.id()).setText(returnedMilli > 0
                    ? Formats.money(Amounts.share(line.lineTotalCents(), returnedMilli, line.quantityMilli()))
                    : NO_AMOUNT);
            lineRows.get(line.id()).pseudoClassStateChanged(
                    SELECTED_PSEUDO_CLASS, quantityFields.get(line.id()).isFocused());
        }
        List<Node> totals = new ArrayList<>();
        totals.add(ValueRow.of(RETURNS, Formats.money(quote.amountCents())));
        if (sale.hasCredit()) {
            totals.add(ValueRow.of(
                    String.format(LOWERS_DEBT, sale.customerName()), Formats.money(quote.creditReducedCents())));
        }
        totals.add(ValueRow.of(CASH_BACK, Formats.money(quote.cashCents()), VALUE_ROW_LARGE, SEPARATED));
        totalsVBox.getChildren().setAll(totals);
        errorBannerView.hide();
        returnActionButton.setDisable(quote.amountCents() == 0);
    }

    private void save() {
        Map<Long, Long> quantities = typedQuantities();
        Optional<SaleLineDTO> excessLine = ReturnManager.findExcess(sale, quantities);
        if (excessLine.isPresent()) {
            SaleLineDTO line = excessLine.get();
            errorBannerView.show(
                    BannerKind.DANGER,
                    String.format(EXCESS, line.productName(), Formats.quantity(line.saleUnit(), line.remainingMilli())),
                    NOTHING);
            fieldFocus.ifPresent(focus -> focus.focus(quantityFields.get(line.id())));
        } else if (quantities.isEmpty()) {
            errorBannerView.show(BannerKind.DANGER, NOTHING_RETURNED, NOTHING);
        } else {
            register(quantities);
        }
    }

    private void register(Map<Long, Long> quantities) {
        try {
            ReturnQuote quote = managers.returns().register(sale, quantities, customerDebtCents);
            workspace.closeDialog();
            returnedListener.run();
            MessageRequest doneMessage = new MessageRequest(DONE_TITLE, Icon.CHECK, buildDoneBody(quote));
            Optional<MessageDialogController> doneDialog = workspace.openDialog(MessageDialogController.VIEW);
            doneDialog.ifPresent(dialog -> dialog.open(doneMessage));
        } catch (OperationFailedException e) {
            workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
        }
    }

    private List<Node> buildDoneBody(ReturnQuote quote) {
        List<Node> body = new ArrayList<>();
        if (quote.cashCents() > 0) {
            body.add(Nodes.column(
                    BOX_OK_CENTERED,
                    Nodes.label(DONE_CASH, T18, BOLD, INK2),
                    Nodes.label(Formats.money(quote.cashCents()), T56, MONO, BOLD, ACCENT)));
        } else {
            body.add(Nodes.column(
                    BOX_OK_CENTERED,
                    Nodes.label(DONE_NO_CASH, T28, EXTRABOLD, ACCENT_DARK),
                    Nodes.label(DONE_NO_CASH_NOTE, T16, SEMIBOLD, INK2)));
        }
        if (quote.creditReducedCents() > 0) {
            body.add(Nodes.column(
                    BOX_NEUTRAL,
                    ValueRow.of(
                            String.format(DONE_DEBT_LOWERED, sale.customerName()),
                            Formats.money(quote.creditReducedCents())),
                    Nodes.label(
                            String.format(DONE_DEBT_NOW, Formats.money(customerDebtCents - quote.creditReducedCents())),
                            T16, SEMIBOLD, INK2)));
        }
        body.add(Nodes.column(
                CENTERED_LINE,
                Nodes.wrapping(quote.cashCents() > 0 ? DONE_STOCK_AND_CASH : DONE_STOCK, T16, MEDIUM, INK2)));
        return body;
    }
}
