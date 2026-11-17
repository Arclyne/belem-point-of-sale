package mx.uv.fei.belempointofsale.presentation.cash;

import java.util.Optional;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.logic.cash.CashStatus;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class CashCountDialogController implements OverlayDialog {

    public static final String VIEW = "cash/cash-count-dialog.fxml";
    private static final int MAX_MONEY_DIGITS = 7;
    private static final int MONEY_DECIMALS = 2;
    private static final String NOTHING = "";
    private static final String FIRST_TITLE = "¿Cuánto hay en la caja?";
    private static final String LATER_TITLE = "Contar la caja";
    private static final String MISSING_COUNT = "Escribe cuánto contaste.";
    private static final String SHORTAGE_REASON = "Puede ser dinero que sacaron sin anotar o un cambio mal dado.";
    private static final String SURPLUS_REASON = "Puede ser dinero que metieron sin anotar o un cambio mal dado.";
    private static final String ADJUSTS = " Al guardar, la app se ajusta a lo que contaste.";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the cash count";

    private final Managers managers;
    private final Workspace workspace;
    private Optional<CashStatus> status = Optional.empty();
    private Consumer<CashCountDTO> countedListener;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private Label firstCountLabel;
    @FXML
    private ValueRow expectedValueRow;
    @FXML
    private FormField countedFormField;
    @FXML
    private BannerView differenceBannerView;

    public CashCountDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        countedFormField.getTextField().setTextFormatter(TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS));
        countedFormField.getTextField().textProperty().addListener((_, _, _) -> refreshDifference());
    }

    public void open(Optional<CashStatus> cashStatus, Consumer<CashCountDTO> cashCountedListener) {
        this.status = cashStatus;
        this.countedListener = cashCountedListener;
        dialogFrame.setTitle(cashStatus.isPresent() ? LATER_TITLE : FIRST_TITLE);
        Nodes.setShown(firstCountLabel, cashStatus.isEmpty());
        Nodes.setShown(expectedValueRow, cashStatus.isPresent());
        cashStatus.ifPresent(current -> expectedValueRow.setValue(Formats.money(current.expectedCents())));
        refreshDifference();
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
        countedFormField.getTextField().requestFocus();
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
        return !countedFormField.getText().isEmpty();
    }

    private void refreshDifference() {
        countedFormField.clearError();
        differenceBannerView.hide();
        if (status.isPresent() && hasCount()) {
            long differenceCents = DecimalInput.toCents(countedFormField.getText()) - status.get().expectedCents();
            String reason = NOTHING;
            if (differenceCents != 0) {
                reason = (differenceCents < 0 ? SHORTAGE_REASON : SURPLUS_REASON) + ADJUSTS;
            }
            differenceBannerView.show(
                    differenceCents == 0 ? BannerKind.OK : BannerKind.WARNING,
                    CashTexts.difference(differenceCents),
                    reason);
        }
    }

    private void save() {
        if (hasCount()) {
            try {
                CashCountDTO count = managers.cash().count(DecimalInput.toCents(countedFormField.getText()));
                workspace.closeDialog();
                countedListener.accept(count);
            } catch (OperationFailedException e) {
                workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
            }
        } else {
            countedFormField.showError(MISSING_COUNT);
        }
    }
}
