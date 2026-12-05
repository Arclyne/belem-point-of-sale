package mx.uv.fei.belempointofsale.presentation.reports;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import mx.uv.fei.belempointofsale.logic.report.RangeStep;
import mx.uv.fei.belempointofsale.logic.report.ReportRange;
import org.junit.jupiter.api.Test;


class RangeTextsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 17);

    @Test
    void name_DayBeforeYesterday_ShowsItsDate() {
        ReportRange dayBeforeYesterday = ReportRange.current(RangeStep.DAY, TODAY).previous().previous();

        String name = RangeTexts.name(dayBeforeYesterday, TODAY);

        assertEquals("Dom 15 nov", name);
    }

    @Test
    void detail_Today_ShowsTheDate() {
        String detail = RangeTexts.detail(ReportRange.current(RangeStep.DAY, TODAY), TODAY);

        assertEquals("Mar 17 nov", detail);
    }

    @Test
    void name_PreviousWeek_IsLastWeek() {
        ReportRange lastWeek = ReportRange.current(RangeStep.WEEK, TODAY).previous();

        String name = RangeTexts.name(lastWeek, TODAY);

        assertEquals("Semana pasada", name);
    }

    @Test
    void detail_ThisWeek_ShowsItsDays() {
        String detail = RangeTexts.detail(ReportRange.current(RangeStep.WEEK, TODAY), TODAY);

        assertEquals("16 – 17 nov", detail);
    }

    @Test
    void name_TwoMonthsAgo_ShowsTheMonth() {
        ReportRange twoMonthsAgo = ReportRange.current(RangeStep.MONTH, TODAY).previous().previous();

        String name = RangeTexts.name(twoMonthsAgo, TODAY);

        assertEquals("Septiembre 2026", name);
    }

    @Test
    void detail_ThreeWeeksAgo_IsEmptyBecauseTheNameHasTheDays() {
        ReportRange threeWeeksAgo = ReportRange.current(RangeStep.WEEK, TODAY).previous().previous().previous();

        String detail = RangeTexts.detail(threeWeeksAgo, TODAY);

        assertEquals("", detail);
    }
}
