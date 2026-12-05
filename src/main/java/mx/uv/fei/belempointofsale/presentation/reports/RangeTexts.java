package mx.uv.fei.belempointofsale.presentation.reports;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

import mx.uv.fei.belempointofsale.logic.report.RangeStep;
import mx.uv.fei.belempointofsale.logic.report.ReportRange;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;


public final class RangeTexts {

    private static final Map<RangeStep, String> CURRENT_NAMES = Map.of(
            RangeStep.WEEK, "Esta semana",
            RangeStep.MONTH, "Este mes");
    private static final Map<RangeStep, String> PREVIOUS_NAMES = Map.of(
            RangeStep.WEEK, "Semana pasada",
            RangeStep.MONTH, "Mes pasado");
    private static final String NO_DETAIL = "";

    private RangeTexts() {
    }

    public static String name(ReportRange range, LocalDate today) {
        String name;
        switch (range.step()) {
            case DAY -> name = DateLabels.day(range.firstDay(), today);
            case WEEK, MONTH -> name = relativeName(range, today);
            default -> name = datesOf(range, today);
        }
        return name;
    }

    public static String detail(ReportRange range, LocalDate today) {
        String detail = range.step() == RangeStep.DAY
                ? DateLabels.date(range.firstDay(), today)
                : datesOf(range, today);
        return detail.equals(name(range, today)) ? NO_DETAIL : detail;
    }

    private static String relativeName(ReportRange range, LocalDate today) {
        String name;
        ReportRange currentRange = ReportRange.current(range.step(), today);
        if (range.equals(currentRange)) {
            name = CURRENT_NAMES.get(range.step());
        } else if (range.equals(currentRange.previous())) {
            name = PREVIOUS_NAMES.get(range.step());
        } else if (range.step() == RangeStep.MONTH) {
            name = DateLabels.monthTitle(YearMonth.from(range.firstDay()));
        } else {
            name = datesOf(range, today);
        }
        return name;
    }

    private static String datesOf(ReportRange range, LocalDate today) {
        return DateLabels.range(range.firstDay(), range.lastDay(), today);
    }
}
