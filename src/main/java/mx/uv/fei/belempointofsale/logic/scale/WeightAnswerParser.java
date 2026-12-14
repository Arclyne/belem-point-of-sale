package mx.uv.fei.belempointofsale.logic.scale;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public final class WeightAnswerParser {

    private static final Pattern NUMBER = Pattern.compile("([+-])?\\s*(\\d+(?:[.,]\\d+)?)\\s*(KG|LB|OZ|G)?(?![A-Z])");
    private static final Pattern OVERLOAD = Pattern.compile("(?<![A-Z])(OL|FU|OVER|OVERLOAD|O-L|HHHHH+)(?![A-Z])");
    private static final Pattern STABLE = Pattern.compile("(?<![A-Z])(ST|STA|STABLE)(?![A-Z])");
    private static final Pattern MOVING = Pattern.compile("(?<![A-Z])(US|MO|UNSTABLE|MOTION)(?![A-Z])|\\?");
    private static final int SIGN_GROUP = 1;
    private static final int VALUE_GROUP = 2;
    private static final int UNIT_GROUP = 3;
    private static final String MINUS = "-";
    private static final String GRAMS = "G";
    private static final String POUNDS = "LB";
    private static final String OUNCES = "OZ";
    private static final BigDecimal MILLI_PER_KILOGRAM = BigDecimal.valueOf(1000);
    private static final BigDecimal MILLI_PER_POUND = new BigDecimal("453.59237");
    private static final BigDecimal MILLI_PER_OUNCE = new BigDecimal("28.349523125");
    private static final String DECIMAL_COMMA = ",";
    private static final String DECIMAL_POINT = ".";
    private static final long NO_WEIGHT = 0;

    private WeightAnswerParser() {
    }

    public static Optional<WeightAnswer> parse(String answer) {
        String text = answer.toUpperCase(Locale.ROOT).trim();
        boolean isOverload = OVERLOAD.matcher(text).find();
        Optional<NumberMatch> weight = findWeight(text);
        Optional<WeightAnswer> parsed = Optional.empty();
        if (weight.isPresent()) {
            parsed = Optional.of(new WeightAnswer(toMilli(weight.get()), stabilityOf(text), isOverload));
        } else if (isOverload) {
            parsed = Optional.of(new WeightAnswer(NO_WEIGHT, Stability.UNKNOWN, true));
        }
        return parsed;
    }

    private static Optional<NumberMatch> findWeight(String text) {
        Matcher matcher = NUMBER.matcher(text);
        Optional<NumberMatch> withUnit = Optional.empty();
        Optional<NumberMatch> withDecimals = Optional.empty();
        Optional<NumberMatch> last = Optional.empty();
        while (matcher.find()) {
            NumberMatch found = new NumberMatch(
                    matcher.group(SIGN_GROUP), matcher.group(VALUE_GROUP), matcher.group(UNIT_GROUP));
            if (withUnit.isEmpty() && found.unit() != null) {
                withUnit = Optional.of(found);
            }
            if (withDecimals.isEmpty() && hasDecimals(found.value())) {
                withDecimals = Optional.of(found);
            }
            last = Optional.of(found);
        }
        Optional<NumberMatch> decimalsOrLast = withDecimals.isPresent() ? withDecimals : last;
        return withUnit.isPresent() ? withUnit : decimalsOrLast;
    }

    private static boolean hasDecimals(String value) {
        return value.contains(DECIMAL_POINT) || value.contains(DECIMAL_COMMA);
    }

    private static long toMilli(NumberMatch weight) {
        String value = weight.value().replace(DECIMAL_COMMA, DECIMAL_POINT);
        String unit = weight.unit();
        BigDecimal amount = new BigDecimal(value);
        BigDecimal milli;
        if (unit == null) {
            milli = hasDecimals(value) ? amount.multiply(MILLI_PER_KILOGRAM) : amount;
        } else if (unit.equals(GRAMS)) {
            milli = amount;
        } else if (unit.equals(POUNDS)) {
            milli = amount.multiply(MILLI_PER_POUND);
        } else if (unit.equals(OUNCES)) {
            milli = amount.multiply(MILLI_PER_OUNCE);
        } else {
            milli = amount.multiply(MILLI_PER_KILOGRAM);
        }
        long rounded = milli.setScale(0, RoundingMode.HALF_UP).longValueExact();
        return MINUS.equals(weight.sign()) ? -rounded : rounded;
    }

    private static Stability stabilityOf(String text) {
        String flags = NUMBER.matcher(text).replaceAll(" ");
        Stability stability = Stability.UNKNOWN;
        if (MOVING.matcher(flags).find()) {
            stability = Stability.MOVING;
        } else if (STABLE.matcher(flags).find()) {
            stability = Stability.STABLE;
        }
        return stability;
    }

    private record NumberMatch(String sign, String value, String unit) {
    }
}
