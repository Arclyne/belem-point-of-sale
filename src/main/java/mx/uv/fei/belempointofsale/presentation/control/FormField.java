package mx.uv.fei.belempointofsale.presentation.control;

import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


public final class FormField extends VBox {

    private static final PseudoClass ERROR_PSEUDO_CLASS = PseudoClass.getPseudoClass("error");
    private static final String STYLE_CLASS = "form-field";
    private static final String CAPTION_STYLE_CLASS = "form-caption";
    private static final String CAPTION_ROW_STYLE_CLASS = "form-caption-row";
    private static final String OPTIONAL_STYLE_CLASS = "form-optional";
    private static final String INPUT_STYLE_CLASS = "form-input";
    private static final String PREFIX_STYLE_CLASS = "form-prefix";
    private static final String SUFFIX_STYLE_CLASS = "form-suffix";
    private static final String MESSAGE_STYLE_CLASS = "form-message";
    private static final String MESSAGE_ROW_STYLE_CLASS = "form-message-row";
    private static final String EXTRAS_STYLE_CLASS = "form-extras";
    private static final String OPTIONAL_TEXT = "(opcional)";
    private static final String NO_TEXT = "";
    private static final double ERROR_ICON_SIZE = 18;

    private final Label captionLabel = new Label();
    private final Label optionalLabel = new Label(OPTIONAL_TEXT);
    private final Label prefixLabel = new Label();
    private final Label suffixLabel = new Label();
    private final TextField textField = new TextField();
    private final HBox inputBox = new HBox(prefixLabel, textField, suffixLabel);
    private final IconView errorIconView = new IconView();
    private final Label messageLabel = new Label();
    private final HBox messageRow = new HBox(errorIconView, messageLabel);
    private final FlowPane extrasPane = new FlowPane();
    private String hint = NO_TEXT;

    public FormField() {
        captionLabel.getStyleClass().add(CAPTION_STYLE_CLASS);
        optionalLabel.getStyleClass().add(OPTIONAL_STYLE_CLASS);
        prefixLabel.getStyleClass().add(PREFIX_STYLE_CLASS);
        suffixLabel.getStyleClass().add(SUFFIX_STYLE_CLASS);
        inputBox.getStyleClass().add(INPUT_STYLE_CLASS);
        messageLabel.getStyleClass().add(MESSAGE_STYLE_CLASS);
        messageLabel.setWrapText(true);
        messageLabel.setMinHeight(Region.USE_PREF_SIZE);
        messageRow.getStyleClass().add(MESSAGE_ROW_STYLE_CLASS);
        extrasPane.getStyleClass().add(EXTRAS_STYLE_CLASS);
        errorIconView.setIcon(Icon.WARNING);
        errorIconView.setSize(ERROR_ICON_SIZE);
        HBox.setHgrow(textField, Priority.ALWAYS);
        HBox.setHgrow(messageLabel, Priority.ALWAYS);
        inputBox.setOnMouseClicked(_ -> textField.requestFocus());
        HBox captionRow = new HBox(captionLabel, optionalLabel);
        captionRow.getStyleClass().add(CAPTION_ROW_STYLE_CLASS);
        getChildren().addAll(captionRow, inputBox, messageRow, extrasPane);
        getStyleClass().add(STYLE_CLASS);
        Nodes.setShown(optionalLabel, false);
        Nodes.setShown(prefixLabel, false);
        Nodes.setShown(suffixLabel, false);
        Nodes.setShown(extrasPane, false);
        showMessage(NO_TEXT, false);
    }

    public TextField getTextField() {
        return textField;
    }

    public ObservableList<Node> getExtras() {
        return extrasPane.getChildren();
    }

    public void showExtras(boolean isShown) {
        Nodes.setShown(extrasPane, isShown);
    }

    public String getText() {
        return textField.getText();
    }

    public void setText(String text) {
        textField.setText(text);
        textField.end();
    }

    public String getCaption() {
        return captionLabel.getText();
    }

    public void setCaption(String caption) {
        captionLabel.setText(caption);
        textField.setAccessibleText(caption);
    }

    public boolean isOptional() {
        return optionalLabel.isVisible();
    }

    public void setOptional(boolean isOptional) {
        Nodes.setShown(optionalLabel, isOptional);
    }

    public String getPrefix() {
        return prefixLabel.getText();
    }

    public void setPrefix(String prefix) {
        prefixLabel.setText(prefix);
        Nodes.setShown(prefixLabel, !prefix.isEmpty());
    }

    public String getSuffix() {
        return suffixLabel.getText();
    }

    public void setSuffix(String suffix) {
        suffixLabel.setText(suffix);
        Nodes.setShown(suffixLabel, !suffix.isEmpty());
    }

    public String getPrompt() {
        return textField.getPromptText();
    }

    public void setPrompt(String prompt) {
        textField.setPromptText(prompt);
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
        if (!hasError()) {
            showMessage(hint, false);
        }
    }

    public boolean hasError() {
        return inputBox.getPseudoClassStates().contains(ERROR_PSEUDO_CLASS);
    }

    public void showError(String error) {
        showMessage(error, true);
    }

    public void clearError() {
        showMessage(hint, false);
    }

    private void showMessage(String message, boolean isError) {
        messageLabel.setText(message);
        inputBox.pseudoClassStateChanged(ERROR_PSEUDO_CLASS, isError);
        messageRow.pseudoClassStateChanged(ERROR_PSEUDO_CLASS, isError);
        Nodes.setShown(errorIconView, isError);
        Nodes.setShown(messageRow, !message.isEmpty());
    }
}
