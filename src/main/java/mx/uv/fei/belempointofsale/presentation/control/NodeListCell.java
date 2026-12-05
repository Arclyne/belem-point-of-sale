package mx.uv.fei.belempointofsale.presentation.control;

import java.util.function.BiFunction;

import javafx.scene.Node;
import javafx.scene.control.ListCell;


public final class NodeListCell<T> extends ListCell<T> {

    private static final String STYLE_CLASS = "row-cell";
    private static final double WIDTH_OF_THE_LIST = 0;

    private final BiFunction<T, RowState, Node> rowBuilder;

    public NodeListCell(BiFunction<T, RowState, Node> rowBuilder) {
        this.rowBuilder = rowBuilder;
        getStyleClass().add(STYLE_CLASS);
        setPrefWidth(WIDTH_OF_THE_LIST);
        selectedProperty().addListener((_, _, _) -> render());
    }

    @Override
    protected void updateItem(T item, boolean isEmpty) {
        super.updateItem(item, isEmpty);
        render();
    }

    private void render() {
        setText(null);
        if (isEmpty() || getItem() == null) {
            setGraphic(null);
        } else {
            setGraphic(rowBuilder.apply(getItem(), new RowState(getIndex(), isSelected())));
        }
    }
}
