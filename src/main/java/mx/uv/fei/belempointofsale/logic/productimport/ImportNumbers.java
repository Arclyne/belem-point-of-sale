package mx.uv.fei.belempointofsale.logic.productimport;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Pattern;


public final class ImportNumbers {

    private static final Pattern PLAIN_NUMBER = Pattern.compile("-?(\\d+(\\.\\d*)?|\\.\\d+)");
    private static final Pattern GROUPED_NUMBER = Pattern.compile("-?\\d{1,3}(,\\d{3})+(\\.\\d*)?");
    private static final Pattern IGNORED_CHARACTERS = Pattern.compile("[$\\s\\u00A0]");
    private static final String GROUP_SEPARATOR = ",";
    private static final String NOTHING = "";

    private ImportNumbers() {
    }

    public static Optional<BigDecimal> parse(String text) {
        String compactText = IGNORED_CHARACTERS.matcher(text).replaceAll(NOTHING);
        Optional<BigDecimal> number = Optional.empty();
        if (PLAIN_NUMBER.matcher(compactText).matches()) {
            number = Optional.of(new BigDecimal(compactText));
        } else if (GROUPED_NUMBER.matcher(compactText).matches()) {
            number = Optional.of(new BigDecimal(compactText.replace(GROUP_SEPARATOR, NOTHING)));
        }
        return number;
    }
}
