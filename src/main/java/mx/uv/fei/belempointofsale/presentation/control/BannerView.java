package mx.uv.fei.belempointofsale.presentation.control;

import javafx.collections.ObservableList;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


public final class BannerView extends HBox {

    private static final String STYLE_CLASS = "banner";
    private static final String TITLE_STYLE_CLASS = "banner-title";
    private static final String TEXT_STYLE_CLASS = "banner-text";
    private static final String ACTIONS_STYLE_CLASS = "banner-actions";
    private static final String SENTENCE_SEPARATOR = ". ";
    private static final double ICON_SIZE = 24;

    private final IconView iconView = new IconView();
    private final Label titleLabel = new Label();
    private final Label textLabel = new Label();
    private final HBox actionsBox = new HBox();

    public BannerView() {
        iconView.setSize(ICON_SIZE);
        titleLabel.getStyleClass().add(TITLE_STYLE_CLASS);
        textLabel.getStyleClass().add(TEXT_STYLE_CLASS);
        actionsBox.getStyleClass().add(ACTIONS_STYLE_CLASS);
        for (Label label : new Label[] {titleLabel, textLabel}) {
            label.setWrapText(true);
            label.setMinHeight(Region.USE_PREF_SIZE);
        }
        VBox texts = new VBox(titleLabel, textLabel, actionsBox);
        HBox.setHgrow(texts, Priority.ALWAYS);
        getChildren().addAll(iconView, texts);
        getStyleClass().add(STYLE_CLASS);
        setAccessibleRole(AccessibleRole.TEXT);
        hide();
    }

    public ObservableList<Node> getActions() {
        return actionsBox.getChildren();
    }

    public void show(BannerKind kind, String title, String text) {
        for (BannerKind otherKind : BannerKind.values()) {
            getStyleClass().remove(otherKind.styleClass());
        }
        getStyleClass().add(kind.styleClass());
        iconView.setIcon(kind.icon());
        titleLabel.setText(title);
        textLabel.setText(text);
        setAccessibleText(title + SENTENCE_SEPARATOR + text);
        Nodes.setShown(textLabel, !text.isEmpty());
        Nodes.setShown(actionsBox, false);
        Nodes.setShown(this, true);
    }

    public void showActions(Node... actions) {
        actionsBox.getChildren().setAll(actions);
        Nodes.setShown(actionsBox, true);
    }

    public void hide() {
        Nodes.setShown(this, false);
    }
}
