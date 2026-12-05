package mx.uv.fei.belempointofsale.presentation.credit;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.QUICK_BUTTON;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.BiConsumer;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.logic.sale.PaymentSuggestions;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.QuickKeys;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class CustomerPaymentDialogController implements OverlayDialog {

    public static final String VIEW = "credit/customer-payment-dialog.fxml";
    private static final int MAX_MONEY_DIGITS = 6;
    private static final int MONEY_DECIMALS = 2;
    private static final String TITLE = "Abono de %s";
    private static final String ALL = "Todo · %s";
    private static final String UNKNOWN_REMAINDER = "…";
    private static final String MISSING_AMOUNT = "Escribe cuánto abona.";
    private static final String ABOVE_DEBT = "Es más de lo que debe (%s).";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the customer payment";

    private final Managers managers;
    private final Workspace workspace;
    private CustomerDTO customer;
    private List<Long> quickPayments = List.of();
    private BiConsumer<CustomerDTO, Long> paidListener;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private ValueRow debtValueRow;
    @FXML
    private FormField amountFormField;
    @FXML
    private HBox quickHBox;
    @FXML
    private ValueRow remainderValueRow;
    @FXML
    private Label settledLabel;
    @FXML
    private ActionButton payActionButton;

    public CustomerPaymentDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        amountFormField.getTextField().setTextFormatter(TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS));
        amountFormField.getTextField().textProperty().addListener((_, _, _) -> refresh());
    }

    public void open(CustomerDTO payingCustomer, BiConsumer<CustomerDTO, Long> paymentListener) {
        this.customer = payingCustomer;
        this.paidListener = paymentListener;
        dialogFrame.setTitle(String.format(TITLE, payingCustomer.name()));
        debtValueRow.setValue(Formats.money(payingCustomer.debtCents()));
        quickPayments = PaymentSuggestions.forDebt(payingCustomer.debtCents());
        for (int index = 0; index < quickPayments.size(); index++) {
            long quickPayment = quickPayments.get(index);
            String money = Formats.wholeMoney(quickPayment);
            ActionButton quickButton =
                    ActionButton.of(index == 0 ? String.format(ALL, money) : money, QuickKeys.keycap(index));
            quickButton.getStyleClass().add(QUICK_BUTTON);
            quickButton.setOnAction(_ -> amountFormField.setText(DecimalInput.centsToText(quickPayment)));
            quickHBox.getChildren().add(quickButton);
        }
        refresh();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        OptionalInt quickIndex = QuickKeys.indexOf(event);
        boolean isHandled = true;
        if (quickIndex.isPresent() && quickIndex.getAsInt() < quickPayments.size()) {
            amountFormField.setText(DecimalInput.centsToText(quickPayments.get(quickIndex.getAsInt())));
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
        amountFormField.getTextField().requestFocus();
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onPayAction() {
        save();
    }

    private long amountCents() {
        return DecimalInput.toCents(amountFormField.getText());
    }

    private void refresh() {
        long amountCents = amountCents();
        boolean isAboveDebt = amountCents > customer.debtCents();
        boolean isValid = amountCents > 0 && !isAboveDebt;
        if (isAboveDebt) {
            amountFormField.showError(String.format(ABOVE_DEBT, Formats.money(customer.debtCents())));
        } else {
            amountFormField.clearError();
        }
        remainderValueRow.setValue(isValid ? Formats.money(customer.debtCents() - amountCents) : UNKNOWN_REMAINDER);
        Nodes.setShown(settledLabel, isValid && amountCents == customer.debtCents());
        payActionButton.setDisable(!isValid);
    }

    private void save() {
        long amountCents = amountCents();
        if (amountCents == 0) {
            amountFormField.showError(MISSING_AMOUNT);
        } else if (amountCents <= customer.debtCents()) {
            try {
                managers.customers().registerPayment(customer, amountCents);
                workspace.closeDialog();
                paidListener.accept(customer, amountCents);
            } catch (OperationFailedException e) {
                workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
            }
        }
    }
}
