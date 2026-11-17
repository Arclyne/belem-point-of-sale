package mx.uv.fei.belempointofsale.presentation.format;

import java.util.Locale;

import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;


public final class Formats {

    private static final long CENTS_PER_PESO = 100;
    private static final long MILLI_PER_UNIT = 1000;
    private static final String MONEY_PATTERN = "%s$%,d.%02d";
    private static final String MINUS_SIGN = "−";
    private static final String NO_SIGN = "";
    private static final String ZERO = "0";
    private static final String KILO_SUFFIX = " kg";
    private static final String GRAM_SUFFIX = " g";
    private static final String KILO_WEIGHT_PATTERN = "%.3f kg";
    private static final String COUNT_PATTERN = "%d %s";
    private static final String WHOLE_PESOS_ENDING = ".00";

    private Formats() {
    }

    public static String money(long cents) {
        long absoluteCents = Math.abs(cents);
        return String.format(
                Locale.US,
                MONEY_PATTERN,
                cents < 0 ? MINUS_SIGN : NO_SIGN,
                absoluteCents / CENTS_PER_PESO,
                absoluteCents % CENTS_PER_PESO);
    }

    public static String wholeMoney(long cents) {
        String money = money(cents);
        return money.endsWith(WHOLE_PESOS_ENDING)
                ? money.substring(0, money.length() - WHOLE_PESOS_ENDING.length())
                : money;
    }

    public static String quantity(SaleUnit saleUnit, long quantityMilli) {
        String number = quantityMilli == 0 ? ZERO : DecimalInput.milliToText(Math.abs(quantityMilli));
        String sign = quantityMilli < 0 ? MINUS_SIGN : NO_SIGN;
        return sign + number + (saleUnit == SaleUnit.KILOGRAM ? KILO_SUFFIX : NO_SIGN);
    }

    public static String weight(long weightMilli) {
        return weightMilli < MILLI_PER_UNIT
                ? weightMilli + GRAM_SUFFIX
                : String.format(Locale.US, KILO_WEIGHT_PATTERN, (double) weightMilli / MILLI_PER_UNIT);
    }

    public static String soldQuantity(SaleUnit saleUnit, long quantityMilli) {
        return saleUnit == SaleUnit.KILOGRAM ? weight(quantityMilli) : quantity(saleUnit, quantityMilli);
    }

    public static String count(long count, String singular, String plural) {
        return String.format(COUNT_PATTERN, count, count == 1 ? singular : plural);
    }

    public static String perUnit(SaleUnit saleUnit, String perPiece, String perKilo) {
        return saleUnit == SaleUnit.KILOGRAM ? perKilo : perPiece;
    }
}
