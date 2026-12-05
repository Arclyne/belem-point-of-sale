package mx.uv.fei.belempointofsale.presentation.reports;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.logic.report.RangeStep;
import mx.uv.fei.belempointofsale.logic.report.ReportRange;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.ChoiceBar;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class PeriodBar extends HBox {

    private static final List<String> STEP_TITLES = List.of("Día", "Semana", "Mes", "Rango…");
    private static final List<RangeStep> STEPS =
            List.of(RangeStep.DAY, RangeStep.WEEK, RangeStep.MONTH, RangeStep.SPAN);
    private static final int RANGE_CHOICE = STEPS.indexOf(RangeStep.SPAN);
    private static final List<String> STYLE_CLASSES = List.of("toolbar", "flush", "period-bar");
    private static final String RANGE_NAVIGATION_STYLE_CLASS = "range-nav";
    private static final String RANGE_STEP_STYLE_CLASS = "range-step";
    private static final String RANGE_TEXT_STYLE_CLASS = "range-text";
    private static final String RANGE_NAME_STYLE_CLASS = "range-name";
    private static final String RANGE_DETAIL_STYLE_CLASS = "range-detail";
    private static final String SMALL_STYLE_CLASS = "small";
    private static final String PREVIOUS_PERIOD = "Periodo anterior";
    private static final String NEXT_PERIOD = "Periodo siguiente";
    private static final String BACK_TO_TODAY = "Volver a hoy";
    private static final String NO_TEXT = "";

    private final ChoiceBar stepChoiceBar = new ChoiceBar();
    private final ActionButton nextButton = stepButton(Icon.ARROW_RIGHT, NEXT_PERIOD);
    private final Label rangeNameLabel = Nodes.label(NO_TEXT, RANGE_NAME_STYLE_CLASS);
    private final Label rangeDetailLabel = Nodes.label(NO_TEXT, RANGE_DETAIL_STYLE_CLASS);
    private final ActionButton todayButton = ActionButton.of(BACK_TO_TODAY, NO_TEXT);
    private Workspace workspace;
    private RangeStep startingStep = RangeStep.DAY;
    private Optional<ReportRange> shownRange = Optional.empty();
    private Consumer<ReportRange> rangeListener = _ -> refresh();

    public PeriodBar() {
        ActionButton previousButton = stepButton(Icon.ARROW_LEFT, PREVIOUS_PERIOD);
        previousButton.setOnAction(_ -> showPrevious());
        nextButton.setOnAction(_ -> showNext());
        todayButton.getStyleClass().add(SMALL_STYLE_CLASS);
        todayButton.setOnAction(_ -> showToday());
        stepChoiceBar.setOptions(STEP_TITLES);
        stepChoiceBar.setOnChoice(this::chooseStep);
        VBox rangeText = Nodes.column(RANGE_TEXT_STYLE_CLASS, rangeNameLabel, rangeDetailLabel);
        getChildren().addAll(
                stepChoiceBar,
                Nodes.row(RANGE_NAVIGATION_STYLE_CLASS, previousButton, rangeText, nextButton),
                todayButton);
        getStyleClass().addAll(STYLE_CLASSES);
    }

    public void attach(Workspace attachedWorkspace, RangeStep firstStep) {
        this.workspace = attachedWorkspace;
        this.startingStep = firstStep;
    }

    public void setShortcuts(List<String> stepShortcuts, String todayShortcut) {
        stepChoiceBar.setShortcuts(stepShortcuts);
        todayButton.setShortcut(todayShortcut);
    }

    public void setOnRangeChosen(Consumer<ReportRange> chosenListener) {
        this.rangeListener = chosenListener;
    }

    public ReportRange range() {
        return shownRange.orElseGet(() -> ReportRange.current(startingStep, workspace.today()));
    }

    public void showPrevious() {
        show(range().previous());
    }

    public void showNext() {
        show(range().next(workspace.today()));
    }

    public void showToday() {
        show(range().movedToToday(workspace.today()));
    }

    public void chooseStep(int stepIndex) {
        if (stepIndex == RANGE_CHOICE) {
            stepChoiceBar.select(STEPS.indexOf(range().step()));
            Optional<RangeDialogController> rangeDialog = workspace.openDialog(RangeDialogController.VIEW);
            rangeDialog.ifPresent(dialog -> dialog.open(range(), this::show));
        } else {
            show(ReportRange.current(STEPS.get(stepIndex), workspace.today()));
        }
    }

    public void refresh() {
        ReportRange range = range();
        LocalDate today = workspace.today();
        String rangeDetail = RangeTexts.detail(range, today);
        stepChoiceBar.select(STEPS.indexOf(range.step()));
        rangeNameLabel.setText(RangeTexts.name(range, today));
        rangeDetailLabel.setText(rangeDetail);
        Nodes.setShown(rangeDetailLabel, !rangeDetail.isEmpty());
        nextButton.setDisable(!range.canMoveForward(today));
        Nodes.setShown(todayButton, !range.contains(today));
    }

    private void show(ReportRange range) {
        shownRange = Optional.of(range);
        refresh();
        rangeListener.accept(range);
    }

    private static ActionButton stepButton(Icon icon, String accessibleText) {
        ActionButton button = new ActionButton();
        button.setIcon(icon);
        button.setAccessibleText(accessibleText);
        button.getStyleClass().add(RANGE_STEP_STYLE_CLASS);
        return button;
    }
}
