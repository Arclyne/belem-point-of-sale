package mx.uv.fei.belempointofsale.logic.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;


class ReportRangeTest {

    private static final LocalDate TUESDAY = LocalDate.of(2026, 11, 17);
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 16);

    @Test
    void current_Week_StartsOnMondayAndEndsToday() {
        ReportRange thisWeek = ReportRange.current(RangeStep.WEEK, TUESDAY);

        assertEquals(new ReportRange(MONDAY, TUESDAY, RangeStep.WEEK), thisWeek);
    }

    @Test
    void current_Month_StartsOnTheFirstAndEndsToday() {
        ReportRange thisMonth = ReportRange.current(RangeStep.MONTH, TUESDAY);

        assertEquals(new ReportRange(LocalDate.of(2026, 11, 1), TUESDAY, RangeStep.MONTH), thisMonth);
    }

    @Test
    void previous_Today_IsYesterdayAndStillADay() {
        ReportRange previous = ReportRange.current(RangeStep.DAY, TUESDAY).previous();

        assertEquals(new ReportRange(MONDAY, MONDAY, RangeStep.DAY), previous);
    }

    @Test
    void previous_ThisWeek_IsTheWholeWeekBefore() {
        ReportRange previous = ReportRange.current(RangeStep.WEEK, TUESDAY).previous();

        assertEquals(new ReportRange(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15), RangeStep.WEEK), previous);
    }

    @Test
    void previous_ThisMonth_IsTheWholeMonthBefore() {
        ReportRange previous = ReportRange.current(RangeStep.MONTH, TUESDAY).previous();

        assertEquals(new ReportRange(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), RangeStep.MONTH), previous);
    }

    @Test
    void previous_TenDaySpan_IsTheTenDaysBefore() {
        ReportRange span = ReportRange.between(LocalDate.of(2026, 11, 3), LocalDate.of(2026, 11, 12));

        ReportRange previous = span.previous();

        assertEquals(ReportRange.between(LocalDate.of(2026, 10, 24), LocalDate.of(2026, 11, 2)), previous);
    }

    @Test
    void next_LastWeek_IsThisWeekUpToToday() {
        ReportRange lastWeek = ReportRange.current(RangeStep.WEEK, TUESDAY).previous();

        ReportRange next = lastWeek.next(TUESDAY);

        assertEquals(ReportRange.current(RangeStep.WEEK, TUESDAY), next);
    }

    @Test
    void next_EndsToday_StaysTheSame() {
        ReportRange today = ReportRange.current(RangeStep.DAY, TUESDAY);

        ReportRange next = today.next(TUESDAY);

        assertEquals(today, next);
        assertFalse(today.canMoveForward(TUESDAY));
    }

    @Test
    void movedToToday_MonthFromLastYear_IsThisMonth() {
        ReportRange oldMonth = new ReportRange(LocalDate.of(2025, 3, 1), LocalDate.of(2025, 3, 31), RangeStep.MONTH);

        ReportRange moved = oldMonth.movedToToday(TUESDAY);

        assertEquals(ReportRange.current(RangeStep.MONTH, TUESDAY), moved);
    }

    @Test
    void movedToToday_TenDaySpan_KeepsItsLengthAndEndsToday() {
        ReportRange span = ReportRange.between(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 10));

        ReportRange moved = span.movedToToday(TUESDAY);

        assertEquals(ReportRange.between(LocalDate.of(2026, 11, 8), TUESDAY), moved);
    }

    @Test
    void between_DaysInReverseOrder_SortsThem() {
        ReportRange range = ReportRange.between(TUESDAY, MONDAY);

        assertEquals(MONDAY, range.firstDay());
        assertEquals(2, range.dayCount());
    }

    @Test
    void between_SameDay_IsADay() {
        ReportRange range = ReportRange.between(MONDAY, MONDAY);

        assertEquals(RangeStep.DAY, range.step());
    }

    @Test
    void new_FirstDayAfterLastDay_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ReportRange(TUESDAY, MONDAY, RangeStep.SPAN));
    }
}
