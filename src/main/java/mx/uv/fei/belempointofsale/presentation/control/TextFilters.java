package mx.uv.fei.belempointofsale.presentation.control;

import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextFormatter.Change;


public final class TextFilters {

    private static final String DIGITS_PATTERN = "\\d{0,%d}";
    private static final String DECIMAL_PATTERN = "\\d{0,%d}(\\.\\d{0,%d})?";
    private static final String BARCODE_PATTERN = "[A-Za-z0-9._-]{0,%d}";
    private static final char COMMA = ',';
    private static final char POINT = '.';

    private TextFilters() {
    }

    public static TextFormatter<String> decimal(int maxIntegerDigits, int maxDecimals) {
        String pattern = maxDecimals == 0
                ? String.format(DIGITS_PATTERN, maxIntegerDigits)
                : String.format(DECIMAL_PATTERN, maxIntegerDigits, maxDecimals);
        return new TextFormatter<>(acceptingWithPoint(Pattern.compile(pattern)));
    }

    public static TextFormatter<String> barcode(int maxLength) {
        return new TextFormatter<>(accepting(Pattern.compile(String.format(BARCODE_PATTERN, maxLength))));
    }

    public static TextFormatter<String> digits(int maxLength) {
        return new TextFormatter<>(accepting(Pattern.compile(String.format(DIGITS_PATTERN, maxLength))));
    }

    public static TextFormatter<String> maxLength(int maxLength) {
        return new TextFormatter<>(change -> change.getControlNewText().length() <= maxLength ? change : null);
    }

    private static UnaryOperator<Change> acceptingWithPoint(Pattern pattern) {
        return change -> pattern.matcher(withPoint(change).getControlNewText()).matches() ? change : null;
    }

    private static Change withPoint(Change change) {
        change.setText(change.getText().replace(COMMA, POINT));
        return change;
    }

    private static UnaryOperator<Change> accepting(Pattern pattern) {
        return change -> pattern.matcher(change.getControlNewText()).matches() ? change : null;
    }
}
