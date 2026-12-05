package mx.uv.fei.belempointofsale.presentation.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;


class DateLabelsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 17);

    @Test
    void day_SameDay_ReturnsToday() {
        LocalDate date = TODAY;

        String label = DateLabels.day(date, TODAY);

        assertEquals("Hoy", label);
    }

    @Test
    void day_DayBefore_ReturnsYesterday() {
        LocalDate date = TODAY.minusDays(1);

        String label = DateLabels.day(date, TODAY);

        assertEquals("Ayer", label);
    }

    @Test
    void day_EarlierThisYear_ReturnsWeekdayDayAndMonth() {
        LocalDate date = LocalDate.of(2026, 11, 14);

        String label = DateLabels.day(date, TODAY);

        assertEquals("Sáb 14 nov", label);
    }

    @Test
    void day_AnotherYear_AddsTheYear() {
        LocalDate date = LocalDate.of(2025, 12, 31);

        String label = DateLabels.day(date, TODAY);

        assertEquals("Mié 31 dic 2025", label);
    }

    @Test
    void time_MorningWithSingleDigitMinute_PadsOnlyTheMinutes() {
        LocalDateTime moment = LocalDateTime.of(2026, 11, 17, 9, 5);

        String label = DateLabels.time(moment);

        assertEquals("9:05", label);
    }

    @Test
    void dayAndTime_Today_JoinsDayAndTime() {
        LocalDateTime moment = LocalDateTime.of(2026, 11, 17, 18, 30);

        String label = DateLabels.dayAndTime(moment, TODAY);

        assertEquals("Hoy 18:30", label);
    }

    @Test
    void recent_Yesterday_KeepsTheTime() {
        LocalDateTime moment = LocalDateTime.of(2026, 11, 16, 8, 15);

        String label = DateLabels.recent(moment, TODAY);

        assertEquals("Ayer 8:15", label);
    }

    @Test
    void recent_OlderThanYesterday_ShowsOnlyTheDay() {
        LocalDateTime moment = LocalDateTime.of(2026, 11, 10, 8, 15);

        String label = DateLabels.recent(moment, TODAY);

        assertEquals("Mar 10 nov", label);
    }

    @Test
    void weekday_Sunday_ReturnsTheLastWeekday() {
        LocalDate sunday = LocalDate.of(2026, 11, 15);

        String label = DateLabels.weekday(sunday);

        assertEquals("Dom", label);
    }

    @Test
    void range_SameMonth_ShowsTheMonthOnce() {
        String label = DateLabels.range(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15), TODAY);

        assertEquals("9 – 15 nov", label);
    }

    @Test
    void range_TwoMonths_ShowsBothMonths() {
        String label = DateLabels.range(LocalDate.of(2026, 10, 28), LocalDate.of(2026, 11, 3), TODAY);

        assertEquals("28 oct – 3 nov", label);
    }

    @Test
    void range_TwoYears_AddsBothYears() {
        String label = DateLabels.range(LocalDate.of(2025, 12, 28), LocalDate.of(2026, 1, 3), TODAY);

        assertEquals("28 dic 2025 – 3 ene 2026", label);
    }

    @Test
    void range_SingleDay_ShowsTheDay() {
        String label = DateLabels.range(TODAY, TODAY, TODAY);

        assertEquals("Hoy", label);
    }

    @Test
    void monthTitle_November_ReturnsNameAndYear() {
        String title = DateLabels.monthTitle(YearMonth.of(2026, 11));

        assertEquals("Noviembre 2026", title);
    }
}
