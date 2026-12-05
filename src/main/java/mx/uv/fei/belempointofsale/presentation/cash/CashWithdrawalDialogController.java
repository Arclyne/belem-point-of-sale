package mx.uv.fei.belempointofsale.presentation.cash;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.KEYCAP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SUGGESTION_CHIP;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.BiConsumer;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.logic.cash.CashManager;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.FieldFocus;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.QuickKeys;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class CashWithdrawalDialogController implements OverlayDialog {

    public static final String VIEW = "cash/cash-withdrawal-dialog.fxml";
    private static final List<String> REASONS = List.of("Compras", "Pago a proveedor", "Gasto de la casa");
    private static final int MAX_MONEY_DIGITS = 7;
    private static final int MONEY_DECIMALS = 2;
    private static final int MAX_NOTE_LENGTH = 40;
    private static final int NEXT = 1;
    private static final String NOTHING = "";
    private static final String MISSING_AMOUNT = "Escribe cuánto sacas.";
    private static final String ABOVE_EXPECTED = "Es más de lo que debería haber (%s). Se anota igual.";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the cash withdrawal";

    private final Managers managers;
    private final Workspace workspace;
    private FieldFocus fieldFocus;
    private BiConsumer<Long, String> withdrawnListener;
    private long expectedCents;

    @FXML
    private FormField amountFormField;
    @FXML
    private FormField noteFormField;
    @FXML
    private VBox remainderVBox;
    @FXML
    private ValueRow remainderValueRow;

    public CashWithdrawalDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        amountFormField.getTextField().setTextFormatter(TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS));
        noteFormField.getTextField().setTextFormatter(TextFilters.maxLength(MAX_NOTE_LENGTH));
        amountFormField.getTextField().textProperty().addListener((_, _, _) -> refreshRemainder());
        fieldFocus = new FieldFocus(List.of(amountFormField.getTextField(), noteFormField.getTextField()));
        for (int index = 0; index < REASONS.size(); index++) {
            String reason = REASONS.get(index);
            Label chip = Nodes.label(reason, SUGGESTION_CHIP);
            chip.setGraphic(Nodes.label(QuickKeys.keycap(index), KEYCAP));
            chip.setOnMouseClicked(_ -> noteFormField.setText(reason));
            noteFormField.getExtras().add(chip);
        }
        noteFormField.showExtras(true);
    }

    public void open(long expectedCashCents, BiConsumer<Long, String> cashWithdrawnListener) {
        this.expectedCents = expectedCashCents;
        this.withdrawnListener = cashWithdrawnListener;
        refreshRemainder();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isOnAmount = fieldFocus.current() == amountFormField.getTextField();
        OptionalInt reasonIndex = QuickKeys.indexOf(event);
        boolean isHandled = true;
        if (keyCode == KeyCode.TAB || keyCode == KeyCode.DOWN || keyCode == KeyCode.UP) {
            fieldFocus.focus(isOnAmount ? noteFormField.getTextField() : amountFormField.getTextField());
        } else if (reasonIndex.isPresent() && reasonIndex.getAsInt() < REASONS.size()) {
            noteFormField.setText(REASONS.get(reasonIndex.getAsInt()));
        } else if (keyCode == KeyCode.ESCAPE) {
            workspace.closeDialog();
        } else if (keyCode == KeyCode.ENTER && isOnAmount && noteFormField.getText().isEmpty() && amountCents() > 0) {
            fieldFocus.move(NEXT);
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
        fieldFocus.restore();
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onWithdrawAction() {
        save();
    }

    private long amountCents() {
        return DecimalInput.toCents(amountFormField.getText());
    }

    private void refreshRemainder() {
        long amountCents = amountCents();
        amountFormField.clearError();
        amountFormField.setHint(amountCents > expectedCents
                ? String.format(ABOVE_EXPECTED, Formats.money(expectedCents))
                : NOTHING);
        Nodes.setShown(remainderVBox, amountCents > 0);
        remainderValueRow.setValue(Formats.money(expectedCents - amountCents));
    }

    private void save() {
        long amountCents = amountCents();
        String note = noteFormField.getText().trim();
        if (amountCents == 0) {
            amountFormField.showError(MISSING_AMOUNT);
            fieldFocus.focus(amountFormField.getTextField());
        } else {
            try {
                managers.cash().withdraw(amountCents, note, CashManager.NO_PURCHASE);
                workspace.closeDialog();
                withdrawnListener.accept(amountCents, note);
            } catch (OperationFailedException e) {
                workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
            }
        }
    }
}
