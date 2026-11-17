package mx.uv.fei.belempointofsale.presentation.control;

import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;


public final class Scrolls {

    private static final double MARGIN = 12;

    private Scrolls() {
    }

    public static void reveal(ScrollPane scrollPane, Node node) {
        Node content = scrollPane.getContent();
        double contentHeight = content.getBoundsInLocal().getHeight();
        double viewportHeight = scrollPane.getViewportBounds().getHeight();
        double scrollableHeight = contentHeight - viewportHeight;
        if (scrollableHeight > 0 && node.getScene() != null) {
            Bounds nodeBounds = content.sceneToLocal(node.localToScene(node.getBoundsInLocal()));
            double currentOffset = scrollPane.getVvalue() * scrollableHeight;
            double newOffset = currentOffset;
            if (nodeBounds.getMinY() - MARGIN < currentOffset) {
                newOffset = nodeBounds.getMinY() - MARGIN;
            } else if (nodeBounds.getMaxY() + MARGIN > currentOffset + viewportHeight) {
                newOffset = nodeBounds.getMaxY() + MARGIN - viewportHeight;
            }
            scrollPane.setVvalue(Math.max(0, Math.min(1, newOffset / scrollableHeight)));
        }
    }
}
