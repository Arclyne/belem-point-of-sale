package mx.uv.fei.belempointofsale.dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;


class SqlDateTimeTest {

    private static final LocalDateTime MORNING = LocalDateTime.of(2026, 11, 17, 9, 5);
    private static final LocalDateTime EVENING = LocalDateTime.of(2026, 11, 17, 19, 5, 30);

    @Test
    void parse_TextMadeByToText_ReturnsSameMoment() {
        String storedText = SqlDateTime.toText(EVENING);

        LocalDateTime parsedMoment = SqlDateTime.parse(storedText);

        assertEquals(EVENING, parsedMoment);
    }

    @Test
    void toText_EarlierAndLaterMoments_SortAsText() {
        String morningText = SqlDateTime.toText(MORNING);

        String eveningText = SqlDateTime.toText(EVENING);

        assertTrue(morningText.compareTo(eveningText) < 0);
    }
}
