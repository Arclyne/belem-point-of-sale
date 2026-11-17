package mx.uv.fei.belempointofsale.dataaccess;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public final class SqlDateTime {

    private static final DateTimeFormatter STORED_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    private SqlDateTime() {
    }

    public static String toText(LocalDateTime dateTime) {
        return STORED_FORMAT.format(dateTime);
    }

    public static LocalDateTime parse(String storedText) {
        return LocalDateTime.parse(storedText, STORED_FORMAT);
    }
}
