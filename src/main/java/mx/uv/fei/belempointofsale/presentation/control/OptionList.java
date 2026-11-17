package mx.uv.fei.belempointofsale.presentation.control;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class OptionList extends VBox {

    private static final PseudoClass SELECTED_PSEUDO_CLASS = PseudoClass.getPseudoClass("selected");
    private static final String STYLE_CLASS = "option-list";
    private static final String OPTION_STYLE_CLASS = "option";
    private static final String MARKER_STYLE_CLASS = "option-marker";
    private static final String MARKER_ICON_STYLE_CLASS = "accent-icon";
    private static final double MARKER_SIZE = 20;

    private final List<HBox> optionRows = new ArrayList<>();
    private final List<Node> markers = new ArrayList<>();
    private IntConsumer pickListener = this::select;
    private int selectedIndex;

    public OptionList() {
        getStyleClass().add(STYLE_CLASS);
    }

    public void setOptions(List<? extends Node> optionContents) {
        optionRows.clear();
        markers.clear();
        for (int index = 0; index < optionContents.size(); index++) {
            optionRows.add(createOptionRow(optionContents.get(index), index));
        }
        getChildren().setAll(optionRows);
        select(Math.min(selectedIndex, optionRows.size() - 1));
    }

    public void setOnPick(IntConsumer pickListener) {
        this.pickListener = pickListener;
    }

    public int size() {
        return optionRows.size();
    }

    public int selectedIndex() {
        return selectedIndex;
    }

    public void select(int index) {
        selectedIndex = Math.max(0, Math.min(index, optionRows.size() - 1));
        for (int rowIndex = 0; rowIndex < optionRows.size(); rowIndex++) {
            boolean isSelected = rowIndex == selectedIndex;
            optionRows.get(rowIndex).pseudoClassStateChanged(SELECTED_PSEUDO_CLASS, isSelected);
            markers.get(rowIndex).setVisible(isSelected);
        }
    }

    public void move(int step) {
        select(selectedIndex + step);
    }

    private HBox createOptionRow(Node content, int index) {
        Node marker = Nodes.icon(Icon.ARROW_RIGHT, MARKER_SIZE, MARKER_ICON_STYLE_CLASS);
        StackPane markerHolder = new StackPane(marker);
        markerHolder.getStyleClass().add(MARKER_STYLE_CLASS);
        markers.add(marker);
        HBox optionRow = Nodes.row(OPTION_STYLE_CLASS, markerHolder, Nodes.growing(content));
        optionRow.setOnMouseClicked(_ -> pickListener.accept(index));
        return optionRow;
    }
}
