package mx.uv.fei.belempointofsale.presentation.control;

import java.util.List;

import javafx.animation.PauseTransition;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;


public final class ToastStack extends VBox {

    private static final String STYLE_CLASS = "toast-stack";
    private static final String TOAST_STYLE_CLASS = "toast";
    private static final String STICKY_STYLE_CLASS = "sticky";
    private static final Duration LIFETIME = Duration.seconds(4);
    private static final int MAX_TOASTS = 3;
    private static final String CLOSE_LABEL = "Cerrar";
    private static final String CLOSE_SHORTCUT = "Esc";

    public ToastStack() {
        getStyleClass().add(STYLE_CLASS);
        setPickOnBounds(false);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    }

    public void show(BannerKind kind, String title, String text) {
        BannerView toast = createToast(kind, title, text);
        if (kind == BannerKind.DANGER) {
            keepUntilClosed(toast);
        } else {
            PauseTransition lifetime = new PauseTransition(LIFETIME);
            lifetime.setOnFinished(_ -> getChildren().remove(toast));
            lifetime.play();
        }
    }

    public void showSticky(BannerKind kind, String title, String text) {
        keepUntilClosed(createToast(kind, title, text));
    }

    public boolean dismissSticky() {
        List<Node> stickyToasts = getChildren().stream()
                .filter(toast -> toast.getStyleClass().contains(STICKY_STYLE_CLASS))
                .toList();
        getChildren().removeAll(stickyToasts);
        return !stickyToasts.isEmpty();
    }

    private BannerView createToast(BannerKind kind, String title, String text) {
        BannerView toast = new BannerView();
        toast.show(kind, title, text);
        toast.getStyleClass().add(TOAST_STYLE_CLASS);
        getChildren().removeIf(shownToast -> toast.getAccessibleText().equals(shownToast.getAccessibleText()));
        getChildren().add(toast);
        while (getChildren().size() > MAX_TOASTS) {
            getChildren().removeFirst();
        }
        return toast;
    }

    private void keepUntilClosed(BannerView toast) {
        ActionButton closeButton = ActionButton.of(CLOSE_LABEL, CLOSE_SHORTCUT);
        closeButton.setOnAction(_ -> getChildren().remove(toast));
        toast.getStyleClass().add(STICKY_STYLE_CLASS);
        toast.showActions(closeButton);
    }
}
