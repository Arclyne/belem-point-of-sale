package mx.uv.fei.belempointofsale.logic.report;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;


public record ReportRange(LocalDate firstDay, LocalDate lastDay, RangeStep step) {

    private static final int ONE_DAY = 1;
    private static final int ONE_WEEK = 1;
    private static final int ONE_MONTH = 1;
    private static final int DAYS_IN_WEEK = 7;
    private static final int FIRST_DAY_OF_MONTH = 1;
    private static final String INVERTED_RANGE_MESSAGE = "The first day of a range cannot be after its last day";

    public ReportRange {
        if (firstDay.isAfter(lastDay)) {
            throw new IllegalArgumentException(INVERTED_RANGE_MESSAGE);
        }
    }

    public static ReportRange current(RangeStep step, LocalDate today) {
        ReportRange currentRange;
        switch (step) {
            case WEEK -> currentRange = wholeWeekStarting(
                    today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))).endingNoLaterThan(today);
            case MONTH -> currentRange = wholeMonth(YearMonth.from(today)).endingNoLaterThan(today);
            default -> currentRange = new ReportRange(today, today, RangeStep.DAY);
        }
        return currentRange;
    }

    public static ReportRange between(LocalDate oneDay, LocalDate otherDay) {
        LocalDate firstDay = oneDay.isAfter(otherDay) ? otherDay : oneDay;
        LocalDate lastDay = oneDay.isAfter(otherDay) ? oneDay : otherDay;
        RangeStep step = firstDay.equals(lastDay) ? RangeStep.DAY : RangeStep.SPAN;
        return new ReportRange(firstDay, lastDay, step);
    }

    public long dayCount() {
        return ChronoUnit.DAYS.between(firstDay, lastDay) + ONE_DAY;
    }

    public boolean isSingleDay() {
        return firstDay.equals(lastDay);
    }

    public boolean contains(LocalDate day) {
        return !day.isBefore(firstDay) && !day.isAfter(lastDay);
    }

    public LocalDateTime startInclusive() {
        return firstDay.atStartOfDay();
    }

    public LocalDateTime endExclusive() {
        return lastDay.plusDays(ONE_DAY).atStartOfDay();
    }

    public boolean canMoveForward(LocalDate today) {
        return lastDay.isBefore(today);
    }

    public ReportRange movedToToday(LocalDate today) {
        ReportRange rangeWithToday;
        if (step == RangeStep.SPAN) {
            rangeWithToday = new ReportRange(today.minusDays(dayCount() - ONE_DAY), today, step);
        } else {
            rangeWithToday = current(step, today);
        }
        return rangeWithToday;
    }

    public ReportRange previous() {
        ReportRange previousRange;
        switch (step) {
            case DAY -> previousRange = shiftedByDays(-ONE_DAY);
            case WEEK -> previousRange = wholeWeekStarting(firstDay.minusWeeks(ONE_WEEK));
            case MONTH -> previousRange = wholeMonth(YearMonth.from(firstDay).minusMonths(ONE_MONTH));
            default -> previousRange = shiftedByDays(-dayCount());
        }
        return previousRange;
    }

    public ReportRange next(LocalDate today) {
        ReportRange nextRange = this;
        if (canMoveForward(today)) {
            switch (step) {
                case DAY -> nextRange = shiftedByDays(ONE_DAY);
                case WEEK -> nextRange = wholeWeekStarting(firstDay.plusWeeks(ONE_WEEK)).endingNoLaterThan(today);
                case MONTH -> nextRange = wholeMonth(YearMonth.from(firstDay).plusMonths(ONE_MONTH))
                        .endingNoLaterThan(today);
                default -> nextRange = shiftedByDays(dayCount()).endingNoLaterThan(today);
            }
        }
        return nextRange;
    }

    private static ReportRange wholeWeekStarting(LocalDate monday) {
        return new ReportRange(monday, monday.plusDays(DAYS_IN_WEEK - ONE_DAY), RangeStep.WEEK);
    }

    private static ReportRange wholeMonth(YearMonth month) {
        return new ReportRange(month.atDay(FIRST_DAY_OF_MONTH), month.atEndOfMonth(), RangeStep.MONTH);
    }

    private ReportRange endingNoLaterThan(LocalDate today) {
        return lastDay.isAfter(today) ? new ReportRange(firstDay, today, step) : this;
    }

    private ReportRange shiftedByDays(long days) {
        return new ReportRange(firstDay.plusDays(days), lastDay.plusDays(days), step);
    }
}
