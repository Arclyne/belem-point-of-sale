package mx.uv.fei.belempointofsale.presentation.control;

import javafx.beans.DefaultProperty;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


@DefaultProperty("content")
public final class DialogFrame extends VBox {

    private static final String STYLE_CLASS = "dialog";
    private static final String HEADER_STYLE_CLASS = "dialog-header";
    private static final String TITLE_STYLE_CLASS = "dialog-title";
    private static final String BODY_STYLE_CLASS = "dialog-body";
    private static final String SCROLL_STYLE_CLASS = "dialog-scroll";
    private static final String FOOTER_STYLE_CLASS = "dialog-footer";
    private static final double HEADER_ICON_SIZE = 28;

    private final IconView iconView = new IconView();
    private final Label titleLabel = new Label();
    private final VBox body = new VBox();
    private final HBox footer = new HBox();
    private final ScrollPane scrollPane = new ContentFittingScrollPane(body);
    private Icon icon;

    public DialogFrame() {
        iconView.setSize(HEADER_ICON_SIZE);
        Nodes.setShown(iconView, false);
        titleLabel.getStyleClass().add(TITLE_STYLE_CLASS);
        titleLabel.setWrapText(true);
        HBox header = new HBox(iconView, titleLabel);
        header.getStyleClass().add(HEADER_STYLE_CLASS);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        body.getStyleClass().add(BODY_STYLE_CLASS);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add(SCROLL_STYLE_CLASS);
        scrollPane.setMinHeight(0);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        footer.getStyleClass().add(FOOTER_STYLE_CLASS);
        getChildren().addAll(header, scrollPane, footer);
        getStyleClass().add(STYLE_CLASS);
        setMaxHeight(Region.USE_PREF_SIZE);
        setMinHeight(0);
    }

    public ObservableList<Node> getContent() {
        return body.getChildren();
    }

    public ObservableList<Node> getFooter() {
        return footer.getChildren();
    }

    public void reveal(Node node) {
        applyCss();
        layout();
        Scrolls.reveal(scrollPane, node);
    }

    public String getTitle() {
        return titleLabel.getText();
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
        setAccessibleText(title);
    }

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
        iconView.setIcon(icon);
        Nodes.setShown(iconView, true);
    }
}
