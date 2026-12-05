package mx.uv.fei.belempointofsale.presentation.dialog;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;


public final class ConfirmDialogController implements OverlayDialog {

    public static final String VIEW = "dialog/confirm-dialog.fxml";

    private final Workspace workspace;
    private ConfirmRequest request;
    private Runnable confirmListener;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private Label messageLabel;
    @FXML
    private VBox detailsVBox;
    @FXML
    private ActionButton cancelActionButton;
    @FXML
    private ActionButton confirmActionButton;

    public ConfirmDialogController(Workspace workspace) {
        this.workspace = workspace;
    }

    public void open(ConfirmRequest confirmRequest, Runnable confirmationListener) {
        this.request = confirmRequest;
        this.confirmListener = confirmationListener;
        dialogFrame.setTitle(confirmRequest.title());
        dialogFrame.setIcon(confirmRequest.icon());
        messageLabel.setText(confirmRequest.message());
        detailsVBox.getChildren().setAll(confirmRequest.details());
        apply(cancelActionButton, confirmRequest.cancel());
        apply(confirmActionButton, confirmRequest.confirm());
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        handleShortcutKey(event.getCode());
        event.consume();
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        if (request.confirm().keys().contains(keyCode)) {
            onConfirmAction();
        } else if (request.cancel().keys().contains(keyCode) || keyCode == KeyCode.ESCAPE) {
            onCancelAction();
        }
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onConfirmAction() {
        workspace.closeDialog();
        confirmListener.run();
    }

    private void apply(ActionButton button, ConfirmChoice choice) {
        button.setLabel(choice.label());
        button.setShortcut(choice.keycap());
        button.getStyleClass().add(choice.styleClass());
    }
}
