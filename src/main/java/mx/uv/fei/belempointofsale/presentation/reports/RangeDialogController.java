package mx.uv.fei.belempointofsale.presentation.reports;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.CALENDAR_DAY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CALENDAR_WEEKDAY;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import mx.uv.fei.belempointofsale.logic.report.ReportRange;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class RangeDialogController implements OverlayDialog {

    public static final String VIEW = "reports/range-dialog.fxml";
    private static final PseudoClass TODAY_PSEUDO_CLASS = PseudoClass.getPseudoClass("today");
    private static final PseudoClass IN_RANGE_PSEUDO_CLASS = PseudoClass.getPseudoClass("in-range");
    private static final PseudoClass RANGE_EDGE_PSEUDO_CLASS = PseudoClass.getPseudoClass("range-edge");
    private static final PseudoClass CURSOR_PSEUDO_CLASS = PseudoClass.getPseudoClass("cursor");
    private static final int DAYS_IN_WEEK = 7;
    private static final int WEEKS_SHOWN = 6;
    private static final int WEEKDAY_ROW = 0;
    private static final int FIRST_WEEK_ROW = 1;
    private static final int ONE_DAY = 1;
    private static final int ONE_WEEK = 1;
    private static final int ONE_MONTH = 1;
    private static final int NO_STEP = 0;
    private static final String DAY_SINGULAR = "día";
    private static final String DAY_PLURAL = "días";
    private static final String CHOSEN_RANGE = "%s · %s";
    private static final String PENDING_LAST_DAY =
            "Desde %s. Ahora elige el último día (o el mismo, para un solo día).";

    private final Workspace workspace;
    private LocalDate today;
    private YearMonth shownMonth;
    private LocalDate cursorDay;
    private Optional<LocalDate> pendingFirstDay = Optional.empty();
    private ReportRange chosenRange;
    private boolean isRangeJustCompleted;
    private Consumer<ReportRange> rangeChosenListener;

    @FXML
    private Label monthLabel;
    @FXML
    private ActionButton nextMonthButton;
    @FXML
    private GridPane calendarGridPane;
    @FXML
    private Label selectionLabel;

    public RangeDialogController(Workspace workspace) {
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        List<String> weekdayInitials = DateLabels.weekdayInitials();
        for (int column = 0; column < weekdayInitials.size(); column++) {
            Label weekdayLabel = Nodes.label(weekdayInitials.get(column), CALENDAR_WEEKDAY);
            weekdayLabel.setMaxWidth(Double.MAX_VALUE);
            calendarGridPane.add(weekdayLabel, column, WEEKDAY_ROW);
        }
    }

    public void open(ReportRange currentRange, Consumer<ReportRange> chosenListener) {
        this.today = workspace.today();
        this.chosenRange = currentRange;
        this.rangeChosenListener = chosenListener;
        this.cursorDay = currentRange.lastDay();
        this.shownMonth = YearMonth.from(cursorDay);
        refresh();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isHandled = true;
        long sideStep = event.isShortcutDown() ? NO_STEP : ONE_DAY;
        long monthStep = event.isShortcutDown() ? ONE_MONTH : NO_STEP;
        switch (keyCode) {
            case LEFT -> moveCursor(cursorDay.minusDays(sideStep).minusMonths(monthStep));
            case RIGHT -> moveCursor(cursorDay.plusDays(sideStep).plusMonths(monthStep));
            case UP -> moveCursor(cursorDay.minusWeeks(ONE_WEEK));
            case DOWN -> moveCursor(cursorDay.plusWeeks(ONE_WEEK));
            case PAGE_UP -> moveCursor(cursorDay.minusMonths(ONE_MONTH));
            case PAGE_DOWN -> moveCursor(cursorDay.plusMonths(ONE_MONTH));
            case ENTER -> markOrApply();
            case F12 -> apply();
            case ESCAPE -> workspace.closeDialog();
            default -> isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        if (keyCode == KeyCode.H) {
            moveCursor(today);
        }
    }

    private void markOrApply() {
        if (isRangeJustCompleted) {
            apply();
        } else {
            markDay(cursorDay);
        }
    }

    @FXML
    private void onPreviousMonthAction() {
        moveCursor(cursorDay.minusMonths(ONE_MONTH));
    }

    @FXML
    private void onNextMonthAction() {
        moveCursor(cursorDay.plusMonths(ONE_MONTH));
    }

    @FXML
    private void onCancelAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onApplyAction() {
        apply();
    }

    private void moveCursor(LocalDate requestedDay) {
        cursorDay = requestedDay.isAfter(today) ? today : requestedDay;
        isRangeJustCompleted = false;
        shownMonth = YearMonth.from(cursorDay);
        refresh();
    }

    private void markDay(LocalDate day) {
        cursorDay = day;
        if (pendingFirstDay.isPresent()) {
            chosenRange = ReportRange.between(pendingFirstDay.get(), day);
            pendingFirstDay = Optional.empty();
            isRangeJustCompleted = true;
        } else {
            chosenRange = ReportRange.between(day, day);
            pendingFirstDay = Optional.of(day);
            isRangeJustCompleted = false;
        }
        refresh();
    }

    private void apply() {
        workspace.closeDialog();
        rangeChosenListener.accept(chosenRange);
    }

    private void refresh() {
        monthLabel.setText(DateLabels.monthTitle(shownMonth));
        nextMonthButton.setDisable(!shownMonth.isBefore(YearMonth.from(today)));
        calendarGridPane.getChildren().removeIf(node -> GridPane.getRowIndex(node) >= FIRST_WEEK_ROW);
        LocalDate firstShownDay =
                shownMonth.atDay(ONE_DAY).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        for (int cellIndex = 0; cellIndex < DAYS_IN_WEEK * WEEKS_SHOWN; cellIndex++) {
            LocalDate day = firstShownDay.plusDays(cellIndex);
            int weekRow = FIRST_WEEK_ROW + cellIndex / DAYS_IN_WEEK;
            Node dayCell = YearMonth.from(day).equals(shownMonth) ? createDayButton(day) : new Region();
            calendarGridPane.add(dayCell, cellIndex % DAYS_IN_WEEK, weekRow);
        }
        selectionLabel.setText(pendingFirstDay
                .map(firstDay -> String.format(PENDING_LAST_DAY, DateLabels.day(firstDay, today)))
                .orElseGet(this::chosenRangeText));
    }

    private String chosenRangeText() {
        return String.format(
                CHOSEN_RANGE,
                DateLabels.range(chosenRange.firstDay(), chosenRange.lastDay(), today),
                Formats.count(chosenRange.dayCount(), DAY_SINGULAR, DAY_PLURAL));
    }

    private Button createDayButton(LocalDate day) {
        boolean isEdge = day.equals(chosenRange.firstDay()) || day.equals(chosenRange.lastDay());
        Button dayButton = new Button(String.valueOf(day.getDayOfMonth()));
        dayButton.getStyleClass().setAll(CALENDAR_DAY);
        dayButton.setMaxWidth(Double.MAX_VALUE);
        dayButton.setMinWidth(Region.USE_PREF_SIZE);
        dayButton.setDisable(day.isAfter(today));
        dayButton.setAccessibleText(DateLabels.day(day, today));
        dayButton.pseudoClassStateChanged(TODAY_PSEUDO_CLASS, day.equals(today));
        dayButton.pseudoClassStateChanged(IN_RANGE_PSEUDO_CLASS, chosenRange.contains(day) && !isEdge);
        dayButton.pseudoClassStateChanged(RANGE_EDGE_PSEUDO_CLASS, isEdge);
        dayButton.pseudoClassStateChanged(CURSOR_PSEUDO_CLASS, day.equals(cursorDay));
        dayButton.setOnAction(_ -> markDay(day));
        return dayButton;
    }
}
