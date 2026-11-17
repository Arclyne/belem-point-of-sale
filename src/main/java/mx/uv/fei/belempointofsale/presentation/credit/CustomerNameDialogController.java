package mx.uv.fei.belempointofsale.presentation.credit;

import java.util.Optional;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.customer.CustomerRejectedException;
import mx.uv.fei.belempointofsale.logic.customer.CustomerRejection;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;


public final class CustomerNameDialogController implements OverlayDialog {

    public static final String VIEW = "credit/customer-name-dialog.fxml";
    private static final int MAX_NAME_LENGTH = 40;
    private static final String NOTHING = "";
    private static final String NEW_TITLE = "Cliente nuevo";
    private static final String RENAME_TITLE = "Renombrar cliente";
    private static final String NAME_MISSING = "Escribe el nombre.";
    private static final String NAME_TAKEN =
            "Ya hay un cliente «%s». Agrégale algo para distinguirlo, como «%s de la esquina».";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the customer name";

    private final Managers managers;
    private final Workspace workspace;
    private Optional<CustomerDTO> renamedCustomer = Optional.empty();
    private Consumer<CustomerNameOutcome> outcomeListener;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private FormField nameFormField;
    @FXML
    private Label renameNoteLabel;

    public CustomerNameDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        nameFormField.getTextField().setTextFormatter(TextFilters.maxLength(MAX_NAME_LENGTH));
        nameFormField.getTextField().textProperty().addListener((_, _, _) -> nameFormField.clearError());
    }

    public void openForNew(String presetName, Consumer<CustomerNameOutcome> nameOutcomeListener) {
        this.outcomeListener = nameOutcomeListener;
        dialogFrame.setTitle(NEW_TITLE);
        nameFormField.setText(presetName);
        Nodes.setShown(renameNoteLabel, false);
    }

    public void openForRenaming(CustomerDTO customer, Consumer<CustomerNameOutcome> nameOutcomeListener) {
        this.outcomeListener = nameOutcomeListener;
        this.renamedCustomer = Optional.of(customer);
        dialogFrame.setTitle(RENAME_TITLE);
        nameFormField.setText(customer.name());
        Nodes.setShown(renameNoteLabel, true);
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
        nameFormField.getTextField().requestFocus();
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onSaveAction() {
        save();
    }

    private void save() {
        String name = NameNormalizer.clean(nameFormField.getText());
        try {
            long customerId;
            if (renamedCustomer.isPresent()) {
                customerId = renamedCustomer.get().id();
                managers.customers().rename(customerId, name);
            } else {
                customerId = managers.customers().create(name);
            }
            workspace.closeDialog();
            outcomeListener.accept(new CustomerNameOutcome(
                    customerId, name, renamedCustomer.map(CustomerDTO::name).orElse(NOTHING)));
        } catch (CustomerRejectedException e) {
            nameFormField.showError(e.rejection() == CustomerRejection.NAME_MISSING
                    ? NAME_MISSING
                    : String.format(NAME_TAKEN, e.existingName(), name));
        } catch (OperationFailedException e) {
            workspace.reportFailure(SAVE_FAILED_MESSAGE, e);
        }
    }
}
