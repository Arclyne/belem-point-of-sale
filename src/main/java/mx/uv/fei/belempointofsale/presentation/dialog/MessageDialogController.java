package mx.uv.fei.belempointofsale.presentation.dialog;

import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;


public final class MessageDialogController implements OverlayDialog {

    public static final String VIEW = "dialog/message-dialog.fxml";

    private final Workspace workspace;

    @FXML
    private DialogFrame dialogFrame;

    public MessageDialogController(Workspace workspace) {
        this.workspace = workspace;
    }

    public void open(MessageRequest request) {
        dialogFrame.setTitle(request.title());
        dialogFrame.setIcon(request.icon());
        dialogFrame.getContent().setAll(request.body());
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        if (keyCode == KeyCode.ENTER || keyCode == KeyCode.ESCAPE) {
            workspace.closeDialog();
        }
        event.consume();
    }

    @FXML
    private void onCloseAction() {
        workspace.closeDialog();
    }
}
