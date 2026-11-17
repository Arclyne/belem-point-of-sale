package mx.uv.fei.belempointofsale.logic.report;

import java.time.LocalDate;


public enum ReportPeriod {
    TODAY,
    YESTERDAY,
    LAST_SEVEN_DAYS,
    THIS_MONTH;

    private static final int ONE_DAY = 1;
    private static final int SIX_DAYS = 6;
    private static final int FIRST_DAY_OF_MONTH = 1;

    public LocalDate firstDay(LocalDate today) {
        LocalDate firstDay;
        switch (this) {
            case YESTERDAY -> firstDay = today.minusDays(ONE_DAY);
            case LAST_SEVEN_DAYS -> firstDay = today.minusDays(SIX_DAYS);
            case THIS_MONTH -> firstDay = today.withDayOfMonth(FIRST_DAY_OF_MONTH);
            default -> firstDay = today;
        }
        return firstDay;
    }

    public LocalDate lastDay(LocalDate today) {
        return this == YESTERDAY ? today.minusDays(ONE_DAY) : today;
    }

    public boolean isSingleDay() {
        return this == TODAY || this == YESTERDAY;
    }
}
