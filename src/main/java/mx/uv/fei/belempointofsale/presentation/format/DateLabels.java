package mx.uv.fei.belempointofsale.presentation.format;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public final class DateLabels {

    private static final List<String> WEEKDAYS = List.of("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom");
    private static final List<String> MONTHS =
            List.of("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic");
    private static final String TODAY = "Hoy";
    private static final String YESTERDAY = "Ayer";
    private static final String DAY_PATTERN = "%s %d %s";
    private static final String DAY_WITH_YEAR_PATTERN = "%s %d %s %d";
    private static final String TIME_PATTERN = "%d:%02d";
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
        } else if (date.getYear() == today.getYear()) {
            label = String.format(DAY_PATTERN, weekday(date), date.getDayOfMonth(), month(date));
        } else {
            label = String.format(
                    DAY_WITH_YEAR_PATTERN, weekday(date), date.getDayOfMonth(), month(date), date.getYear());
        }
        return label;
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

    public static String weekday(LocalDate date) {
        return WEEKDAYS.get(date.getDayOfWeek().getValue() - ONE_DAY);
    }

    private static String month(LocalDate date) {
        return MONTHS.get(date.getMonthValue() - ONE_DAY);
    }
}
