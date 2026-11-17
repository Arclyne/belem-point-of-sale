package mx.uv.fei.belempointofsale.presentation.control;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;


public final class StatTile extends VBox {

    private static final String STYLE_CLASS = "stat-tile";
    private static final String CAPTION_STYLE_CLASS = "stat-caption";
    private static final String VALUE_STYLE_CLASS = "stat-value";
    private static final String NOTE_STYLE_CLASS = "stat-note";

    private final Label valueLabel;
    private final Label noteLabel;

    public StatTile(String caption, String value, String note) {
        valueLabel = Nodes.label(value, VALUE_STYLE_CLASS);
        noteLabel = Nodes.label(note, NOTE_STYLE_CLASS);
        getChildren().addAll(Nodes.label(caption, CAPTION_STYLE_CLASS), valueLabel, noteLabel);
        getStyleClass().add(STYLE_CLASS);
        Nodes.growing(this);
        setPrefWidth(0);
        setMaxWidth(Double.MAX_VALUE);
    }

    public StatTile withValueStyle(String... styleClasses) {
        valueLabel.getStyleClass().addAll(styleClasses);
        return this;
    }

    public StatTile withNoteStyle(String... styleClasses) {
        noteLabel.getStyleClass().addAll(styleClasses);
        return this;
    }
}
