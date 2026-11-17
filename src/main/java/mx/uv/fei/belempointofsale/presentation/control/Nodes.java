package mx.uv.fei.belempointofsale.presentation.control;

import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


public final class Nodes {

    private static final String CLASS_SEPARATOR = " ";
    private static final List<String> UNSHRINKABLE_STYLE_CLASSES = List.of("mono", "chip", "nowrap");

    private Nodes() {
    }

    public static Label label(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        if (UNSHRINKABLE_STYLE_CLASSES.stream().anyMatch(List.of(styleClasses)::contains)) {
            label.setMinWidth(Region.USE_PREF_SIZE);
        }
        return label;
    }

    public static Label wrapping(String text, String... styleClasses) {
        Label label = label(text, styleClasses);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    public static HBox row(String styleClass, Node... children) {
        HBox row = new HBox(children);
        row.getStyleClass().addAll(styleClass.split(CLASS_SEPARATOR));
        return row;
    }

    public static VBox column(String styleClass, Node... children) {
        VBox column = new VBox(children);
        column.getStyleClass().addAll(styleClass.split(CLASS_SEPARATOR));
        return column;
    }

    public static <T extends Node> T growing(T node) {
        HBox.setHgrow(node, Priority.ALWAYS);
        VBox.setVgrow(node, Priority.ALWAYS);
        if (node instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        return node;
    }

    public static Region spacer() {
        return growing(new Region());
    }

    public static IconView icon(Icon icon, double size, String... styleClasses) {
        IconView iconView = new IconView();
        iconView.setIcon(icon);
        iconView.setSize(size);
        iconView.getStyleClass().addAll(styleClasses);
        return iconView;
    }

    public static void setShown(Node node, boolean isShown) {
        node.setVisible(isShown);
        node.setManaged(isShown);
    }
}
