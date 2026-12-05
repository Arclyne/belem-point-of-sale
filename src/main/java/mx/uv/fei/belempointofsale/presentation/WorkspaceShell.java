package mx.uv.fei.belempointofsale.presentation;

import javafx.stage.Window;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;


public interface WorkspaceShell {

    void pushDialog(LoadedView<? extends OverlayDialog> dialog);

    void popDialog();

    void showSection(Section section);

    void showNotice(BannerKind kind, String title, String text);

    void showStickyNotice(BannerKind kind, String title, String text);

    Window window();
}
