package mx.uv.fei.belempointofsale.presentation.control;

import java.util.List;
import java.util.function.BiFunction;

import javafx.scene.Node;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ListView;
import javafx.scene.control.skin.VirtualFlow;


public final class ListViews {

    private static final String VIRTUAL_FLOW_SELECTOR = ".virtual-flow";
    private static final int ROWS_KEPT_ABOVE = 1;

    private ListViews() {
    }

    public static <T> void install(ListView<T> listView, BiFunction<T, RowState, Node> rowBuilder) {
        listView.setCellFactory(_ -> new NodeListCell<>(rowBuilder));
        listView.setFocusTraversable(false);
    }

    public static <T> void show(ListView<T> listView, List<T> items, int selectedIndex) {
        listView.getItems().setAll(items);
        select(listView, selectedIndex);
    }

    public static void select(ListView<?> listView, int index) {
        int lastIndex = listView.getItems().size() - 1;
        int boundedIndex = Math.max(0, Math.min(index, lastIndex));
        if (lastIndex < 0) {
            listView.getSelectionModel().clearSelection();
        } else {
            listView.getSelectionModel().select(boundedIndex);
            reveal(listView, boundedIndex);
        }
    }

    public static void move(ListView<?> listView, int step) {
        select(listView, Math.max(0, listView.getSelectionModel().getSelectedIndex()) + step);
    }

    private static void reveal(ListView<?> listView, int index) {
        VirtualFlow<?> flow = (VirtualFlow<?>) listView.lookup(VIRTUAL_FLOW_SELECTOR);
        IndexedCell<?> firstCell = flow == null ? null : flow.getFirstVisibleCell();
        IndexedCell<?> lastCell = flow == null ? null : flow.getLastVisibleCell();
        if (firstCell == null || lastCell == null) {
            listView.scrollTo(index);
        } else if (index <= firstCell.getIndex()) {
            listView.scrollTo(index);
        } else if (index >= lastCell.getIndex()) {
            int visibleRows = lastCell.getIndex() - firstCell.getIndex();
            listView.scrollTo(Math.max(0, index - visibleRows + ROWS_KEPT_ABOVE));
        }
    }
}
