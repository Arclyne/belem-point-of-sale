package mx.uv.fei.belempointofsale.presentation.format;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;


public final class DateLabels {

    private static final List<String> WEEKDAYS = List.of("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom");
    private static final List<String> MONTHS =
            List.of("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic");
    private static final List<String> MONTH_TITLES = List.of(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre");
    private static final List<String> WEEKDAY_INITIALS = List.of("L", "M", "M", "J", "V", "S", "D");
    private static final String TODAY = "Hoy";
    private static final String YESTERDAY = "Ayer";
    private static final String DAY_PATTERN = "%s %d %s";
    private static final String DAY_WITH_YEAR_PATTERN = "%s %d %s %d";
    private static final String TIME_PATTERN = "%d:%02d";
    private static final String SHORT_DAY_PATTERN = "%d %s";
    private static final String SHORT_DAY_WITH_YEAR_PATTERN = "%d %s %d";
    private static final String SAME_MONTH_RANGE_PATTERN = "%d – %s";
    private static final String RANGE_PATTERN = "%s – %s";
    private static final String MONTH_TITLE_PATTERN = "%s %d";
    private static final String SEPARATOR = " ";
    private static final int ONE_DAY = 1;

    private DateLabels() {
    }

    public static String day(LocalDate date, LocalDate today) {
        String label;
        if (date.equals(today)) {
            label = TODAY;
        } else if (date.equals(today.minusDays(ONE_DAY))) {
            label = YESTERDAY;
        } else {
            label = date(date, today);
        }
        return label;
    }

    public static String date(LocalDate date, LocalDate today) {
        return date.getYear() == today.getYear()
                ? String.format(DAY_PATTERN, weekday(date), date.getDayOfMonth(), month(date))
                : String.format(
                        DAY_WITH_YEAR_PATTERN, weekday(date), date.getDayOfMonth(), month(date), date.getYear());
    }

    public static String time(LocalDateTime moment) {
        return String.format(TIME_PATTERN, moment.getHour(), moment.getMinute());
    }

    public static String dayAndTime(LocalDateTime moment, LocalDate today) {
        return day(moment.toLocalDate(), today) + SEPARATOR + time(moment);
    }

    public static String recent(LocalDateTime moment, LocalDate today) {
        boolean isRecent = !moment.toLocalDate().isBefore(today.minusDays(ONE_DAY));
        return isRecent ? dayAndTime(moment, today) : day(moment.toLocalDate(), today);
    }

    public static String range(LocalDate firstDay, LocalDate lastDay, LocalDate today) {
        String label;
        boolean isSameMonth = YearMonth.from(firstDay).equals(YearMonth.from(lastDay));
        if (firstDay.equals(lastDay)) {
            label = day(firstDay, today);
        } else if (isSameMonth) {
            label = String.format(SAME_MONTH_RANGE_PATTERN, firstDay.getDayOfMonth(), shortDay(lastDay, today));
        } else {
            boolean isSameYear = firstDay.getYear() == lastDay.getYear();
            label = String.format(
                    RANGE_PATTERN,
                    shortDay(firstDay, isSameYear ? today : lastDay),
                    shortDay(lastDay, isSameYear ? today : firstDay));
        }
        return label;
    }

    public static String monthTitle(YearMonth month) {
        return String.format(MONTH_TITLE_PATTERN, MONTH_TITLES.get(month.getMonthValue() - ONE_DAY), month.getYear());
    }

    public static String shortMonth(LocalDate date) {
        return month(date);
    }

    public static List<String> weekdayInitials() {
        return WEEKDAY_INITIALS;
    }

    public static String weekday(LocalDate date) {
        return WEEKDAYS.get(date.getDayOfWeek().getValue() - ONE_DAY);
    }

    private static String shortDay(LocalDate date, LocalDate referenceDay) {
        return date.getYear() == referenceDay.getYear()
                ? String.format(SHORT_DAY_PATTERN, date.getDayOfMonth(), month(date))
                : String.format(SHORT_DAY_WITH_YEAR_PATTERN, date.getDayOfMonth(), month(date), date.getYear());
    }

    private static String month(LocalDate date) {
        return MONTHS.get(date.getMonthValue() - ONE_DAY);
    }
}
