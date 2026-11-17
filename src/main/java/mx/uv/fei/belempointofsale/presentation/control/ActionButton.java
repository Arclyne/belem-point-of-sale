package mx.uv.fei.belempointofsale.presentation.control;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


public final class ActionButton extends Button {

    private static final String STYLE_CLASS = "action-button";
    private static final String CONTENT_STYLE_CLASS = "action-button-content";
    private static final String LABEL_STYLE_CLASS = "action-button-label";
    private static final String KEYCAP_STYLE_CLASS = "keycap";
    private static final double DEFAULT_ICON_SIZE = 20;

    private final IconView iconView = new IconView();
    private final Label textLabel = new Label();
    private final Label shortcutLabel = new Label();
    private Icon icon;

    public ActionButton() {
        iconView.setSize(DEFAULT_ICON_SIZE);
        textLabel.getStyleClass().add(LABEL_STYLE_CLASS);
        shortcutLabel.getStyleClass().add(KEYCAP_STYLE_CLASS);
        Nodes.setShown(iconView, false);
        Nodes.setShown(textLabel, false);
        Nodes.setShown(shortcutLabel, false);
        HBox content = new HBox(iconView, textLabel, shortcutLabel);
        content.getStyleClass().add(CONTENT_STYLE_CLASS);
        setGraphic(content);
        getStyleClass().add(STYLE_CLASS);
        setMinWidth(Region.USE_PREF_SIZE);
    }

    public static ActionButton of(String label, String shortcut) {
        ActionButton button = new ActionButton();
        button.setLabel(label);
        button.setShortcut(shortcut);
        return button;
    }

    public String getLabel() {
        return textLabel.getText();
    }

    public void setLabel(String label) {
        textLabel.setText(label);
        Nodes.setShown(textLabel, !label.isEmpty());
        if (getAccessibleText() == null) {
            setAccessibleText(label);
        }
    }

    public String getShortcut() {
        return shortcutLabel.getText();
    }

    public void setShortcut(String shortcut) {
        shortcutLabel.setText(shortcut);
        Nodes.setShown(shortcutLabel, !shortcut.isEmpty());
    }

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
        iconView.setIcon(icon);
        Nodes.setShown(iconView, true);
    }

    public double getIconSize() {
        return iconView.getSize();
    }

    public void setIconSize(double iconSize) {
        iconView.setSize(iconSize);
    }
}
