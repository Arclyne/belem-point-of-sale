package mx.uv.fei.belempointofsale.presentation.cash;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_DARK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.NOWRAP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PANEL_NOTE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MARKER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_NUMBER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEPARATED;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T14;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_LARGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_QUIET;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_TEXT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_WARNING;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_INK;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementKind;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.cash.CashStatus;
import mx.uv.fei.belempointofsale.logic.cash.CountedPeriod;
import mx.uv.fei.belempointofsale.logic.report.RangeStep;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ListViews;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.RowState;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.reports.PeriodBar;


public final class CashHistoryDialogController implements OverlayDialog {

    public static final String VIEW = "cash/cash-history-dialog.fxml";
    private static final List<KeyCode> STEP_KEYS = List.of(KeyCode.D, KeyCode.S, KeyCode.M, KeyCode.R);
    private static final List<String> STEP_SHORTCUTS = List.of("Ctrl D", "Ctrl S", "Ctrl M", "Ctrl R");
    private static final String TODAY_SHORTCUT = "Inicio";
    private static final int NEWEST = 0;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final double MARKER_SIZE = 22;
    private static final String COUNT_TITLE = "Conteo de %s a las %s";
    private static final String COUNTED_ROW = "Contaron %s";
    private static final String FIRST_COUNT = "Primer conteo";
    private static final String FIRST_COUNT_NOTE =
            "Fue el primer conteo: desde aquí la app empezó a sumar lo que entra y restar lo que sale.";
    private static final String SINCE_COUNT = "Desde el conteo de %s";
    private static final String BASE = "Había al contar";
    private static final String NOTHING = "";
    private static final String CASH_SALES = "Ventas en efectivo (%d)";
    private static final String PAYMENTS = "Abonos de fiado (%d)";
    private static final String REFUNDS = "Devoluciones (%d)";
    private static final String WITHDRAWALS = "Sacaron dinero (%d)";
    private static final String EXPECTED = "Debía haber";
    private static final String COUNTED = "Contaron";
    private static final String DIFFERENCE = "Diferencia";
    private static final String ADDS = "+ ";
    private static final String TAKES = "− ";
    private static final String NO_MOVEMENTS = "No hubo movimientos entre los dos conteos.";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the cash counts";

    private final Managers managers;
    private final Workspace workspace;

    @FXML
    private PeriodBar periodBar;
    @FXML
    private Label emptyLabel;
    @FXML
    private HBox historyHBox;
    @FXML
    private ListView<CountedPeriod> countsListView;
    @FXML
    private Label detailTitleLabel;
    @FXML
    private Label detailNoteLabel;
    @FXML
    private VBox figuresVBox;
    @FXML
    private VBox movementsColumnVBox;
    @FXML
    private VBox movementsVBox;

    public CashHistoryDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        periodBar.attach(workspace, RangeStep.MONTH);
        periodBar.setShortcuts(STEP_SHORTCUTS, TODAY_SHORTCUT);
        periodBar.setOnRangeChosen(_ -> showCounts());
        ListViews.install(countsListView, this::buildCountRow);
        countsListView.getSelectionModel().selectedItemProperty().addListener((_, _, period) -> showDetail(period));
    }

    public void open() {
        periodBar.refresh();
        showCounts();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        if (event.isShortcutDown() && STEP_KEYS.contains(keyCode)) {
            periodBar.chooseStep(STEP_KEYS.indexOf(keyCode));
        } else {
            handlePlainKey(keyCode);
        }
        event.consume();
    }

    @FXML
    private void onCloseAction() {
        workspace.closeDialog();
    }

    private void handlePlainKey(KeyCode keyCode) {
        switch (keyCode) {
            case UP -> ListViews.move(countsListView, PREVIOUS);
            case DOWN -> ListViews.move(countsListView, NEXT);
            case LEFT -> periodBar.showPrevious();
            case RIGHT -> periodBar.showNext();
            case HOME -> periodBar.showToday();
            case ENTER, ESCAPE -> workspace.closeDialog();
            default -> restoreFocus();
        }
    }

    private void showCounts() {
        try {
            List<CountedPeriod> periods = managers.cash().listCountedPeriods(periodBar.range());
            Nodes.setShown(emptyLabel, periods.isEmpty());
            Nodes.setShown(historyHBox, !periods.isEmpty());
            ListViews.show(countsListView, periods, NEWEST);
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
    }

    private Node buildCountRow(CountedPeriod period, RowState state) {
        CashCountDTO count = period.count();
        boolean isEven = count.differenceCents() == 0;
        Node marker = state.isSelected()
                ? Nodes.icon(Icon.ARROW_RIGHT, MARKER_SIZE, ACCENT_ICON)
                : Nodes.label(String.valueOf(state.number()), ROW_NUMBER);
        return Nodes.row(
                LIST_ROW,
                Nodes.row(ROW_MARKER, marker),
                Nodes.growing(Nodes.column(
                        ROW_MAIN,
                        Nodes.label(DateLabels.dayAndTime(count.countedAt(), workspace.today()), T17, BOLD),
                        Nodes.label(
                                String.format(COUNTED_ROW, Formats.money(count.countedCents())),
                                T14, SEMIBOLD, INK2))),
                Nodes.label(
                        count.isFirst() ? FIRST_COUNT : CashTexts.difference(count.differenceCents()),
                        T15, BOLD, NOWRAP, isEven ? ACCENT_DARK : WARNING_INK));
    }

    private void showDetail(CountedPeriod period) {
        if (period != null) {
            LocalDate today = workspace.today();
            CashCountDTO count = period.count();
            detailTitleLabel.setText(
                    String.format(COUNT_TITLE, lowerDay(count, today), DateLabels.time(count.countedAt())));
            detailNoteLabel.setText(period.sinceLastCount().map(this::sinceText).orElse(NOTHING));
            Nodes.setShown(detailNoteLabel, period.sinceLastCount().isPresent());
            Nodes.setShown(movementsColumnVBox, period.sinceLastCount().isPresent());
            figuresVBox.getChildren().setAll(period.sinceLastCount()
                    .map(status -> buildFigures(count, status))
                    .orElseGet(() -> buildFirstFigures(count)));
            movementsVBox.getChildren().setAll(period.sinceLastCount().map(this::buildMovements).orElseGet(List::of));
        }
    }

    private List<Node> buildFirstFigures(CashCountDTO count) {
        return List.of(
                ValueRow.of(COUNTED, Formats.money(count.countedCents()), VALUE_ROW_LARGE),
                Nodes.wrapping(FIRST_COUNT_NOTE, T15, MEDIUM, INK2));
    }

    private List<Node> buildFigures(CashCountDTO count, CashStatus status) {
        List<Node> figures = new ArrayList<>();
        figures.add(ValueRow.of(BASE, Formats.money(status.lastCount().countedCents()), VALUE_ROW_QUIET));
        figures.add(movementFigure(status, CashMovementKind.SALE, CASH_SALES));
        figures.add(movementFigure(status, CashMovementKind.PAYMENT, PAYMENTS));
        figures.add(movementFigure(status, CashMovementKind.RETURN, REFUNDS));
        figures.add(movementFigure(status, CashMovementKind.WITHDRAWAL, WITHDRAWALS));
        figures.add(ValueRow.of(EXPECTED, Formats.money(count.expectedCents()), SEPARATED));
        figures.add(ValueRow.of(COUNTED, Formats.money(count.countedCents()), VALUE_ROW_LARGE));
        figures.add(ValueRow.of(
                DIFFERENCE,
                CashTexts.difference(count.differenceCents()),
                count.differenceCents() == 0 ? VALUE_ROW_TEXT : VALUE_ROW_WARNING));
        return figures;
    }

    private ValueRow movementFigure(CashStatus status, CashMovementKind kind, String label) {
        boolean isCashOut = kind == CashMovementKind.RETURN || kind == CashMovementKind.WITHDRAWAL;
        return ValueRow.of(
                String.format(label, status.countOf(kind)),
                (isCashOut ? TAKES : ADDS) + Formats.money(status.cashOf(kind)),
                VALUE_ROW_QUIET);
    }

    private List<Node> buildMovements(CashStatus status) {
        return status.movements().isEmpty()
                ? List.of(Nodes.wrapping(NO_MOVEMENTS, T16, SEMIBOLD, INK2, PANEL_NOTE))
                : CashRows.movements(
                        status.movements(), moment -> DateLabels.dayAndTime(moment, workspace.today()));
    }

    private String sinceText(CashStatus status) {
        return String.format(
                SINCE_COUNT,
                DateLabels.dayAndTime(status.lastCount().countedAt(), workspace.today()).toLowerCase(Locale.ROOT));
    }

    private static String lowerDay(CashCountDTO count, LocalDate today) {
        return DateLabels.day(count.countedAt().toLocalDate(), today).toLowerCase(Locale.ROOT);
    }
}
