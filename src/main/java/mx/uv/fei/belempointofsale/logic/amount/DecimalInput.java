package mx.uv.fei.belempointofsale.logic.amount;

import java.math.BigDecimal;
import java.math.RoundingMode;


public final class DecimalInput {

    private static final int CENT_DECIMALS = 2;
    private static final int MILLI_DECIMALS = 3;
    private static final int NO_DECIMALS = 0;
    private static final String EMPTY_TEXT = "";

    private DecimalInput() {
    }

    public static long toCents(String text) {
        return toScaledNumber(text, CENT_DECIMALS);
    }

    public static long toMilli(String text) {
        return toScaledNumber(text, MILLI_DECIMALS);
    }

    public static String centsToText(long cents) {
        return scaledToText(cents, CENT_DECIMALS);
    }

    public static String milliToText(long milli) {
        return scaledToText(milli, MILLI_DECIMALS);
    }

    private static long toScaledNumber(String text, int decimals) {
        long scaledNumber = 0;
        try {
            BigDecimal value = new BigDecimal(text.trim());
            scaledNumber = Math.max(0, value.movePointRight(decimals).setScale(NO_DECIMALS, RoundingMode.HALF_UP)
                    .longValueExact());
        } catch (NumberFormatException | ArithmeticException _) {
            scaledNumber = 0;
        }
        return scaledNumber;
    }

    private static String scaledToText(long scaledNumber, int decimals) {
        BigDecimal value = BigDecimal.valueOf(scaledNumber, decimals).stripTrailingZeros();
        return scaledNumber == 0 ? EMPTY_TEXT : value.toPlainString();
    }
}
