package mx.uv.fei.belempointofsale.presentation.control;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;


public final class ValueRow extends HBox {

    private static final String STYLE_CLASS = "value-row";
    private static final String LABEL_STYLE_CLASS = "value-row-label";
    private static final String VALUE_STYLE_CLASS = "value-row-value";

    private final Label captionLabel = new Label();
    private final Label valueLabel = new Label();

    public ValueRow() {
        captionLabel.getStyleClass().add(LABEL_STYLE_CLASS);
        valueLabel.getStyleClass().add(VALUE_STYLE_CLASS);
        valueLabel.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        getChildren().addAll(captionLabel, gap, valueLabel);
        getStyleClass().add(STYLE_CLASS);
    }

    public static ValueRow of(String label, String value, String... styleClasses) {
        ValueRow valueRow = new ValueRow();
        valueRow.setLabel(label);
        valueRow.setValue(value);
        valueRow.getStyleClass().addAll(styleClasses);
        return valueRow;
    }

    public String getLabel() {
        return captionLabel.getText();
    }

    public void setLabel(String label) {
        captionLabel.setText(label);
    }

    public String getValue() {
        return valueLabel.getText();
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
