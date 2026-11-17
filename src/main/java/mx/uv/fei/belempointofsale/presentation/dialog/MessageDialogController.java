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
    private boolean shouldCloseOnTyping;

    @FXML
    private DialogFrame dialogFrame;

    public MessageDialogController(Workspace workspace) {
        this.workspace = workspace;
    }

    public void open(MessageRequest request) {
        shouldCloseOnTyping = request.shouldCloseOnTyping();
        dialogFrame.setTitle(request.title());
        dialogFrame.setIcon(request.icon());
        dialogFrame.getContent().setAll(request.body());
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        if (keyCode == KeyCode.ENTER || keyCode == KeyCode.ESCAPE) {
            workspace.closeDialog();
            event.consume();
        } else if (shouldCloseOnTyping && keyCode.isFunctionKey()) {
            workspace.closeDialog();
            workspace.dispatchKey(event);
        } else if (shouldCloseOnTyping && (keyCode.isLetterKey() || keyCode.isDigitKey() || keyCode.isKeypadKey())) {
            workspace.closeDialog();
        } else {
            event.consume();
        }
    }

    @Override
    public boolean shouldKeepBackgroundFocus() {
        return shouldCloseOnTyping;
    }

    @Override
    public boolean canAcceptScans() {
        return shouldCloseOnTyping;
    }

    @Override
    public void handleBarcodeScanned(String barcode) {
        workspace.closeDialog();
        workspace.dispatchScan(barcode);
    }

    @FXML
    private void onCloseAction() {
        workspace.closeDialog();
    }
}
