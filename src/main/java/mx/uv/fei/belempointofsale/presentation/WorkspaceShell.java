package mx.uv.fei.belempointofsale.presentation;

import javafx.scene.input.KeyEvent;
import javafx.stage.Window;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;


public interface WorkspaceShell {

    void pushDialog(LoadedView<? extends OverlayDialog> dialog);

    void popDialog();

    void showSection(Section section);

    void showNotice(BannerKind kind, String title, String text);

    void dispatchKey(KeyEvent event);

    void dispatchScan(String barcode);

    Window window();
}
