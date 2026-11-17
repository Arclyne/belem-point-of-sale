package mx.uv.fei.belempointofsale.logic.barcode;

import java.util.regex.Pattern;


public enum BarcodeSymbology {
    EAN_13(13),
    UPC_A(12),
    EAN_8(8),
    INTERNAL(0);

    private static final Pattern ONLY_DIGITS = Pattern.compile("[0-9]+");

    private final int digitCount;

    BarcodeSymbology(int digitCount) {
        this.digitCount = digitCount;
    }

    static BarcodeSymbology ofValue(String value) {
        BarcodeSymbology matchingSymbology = INTERNAL;
        if (ONLY_DIGITS.matcher(value).matches()) {
            for (BarcodeSymbology candidate : values()) {
                if (candidate.digitCount == value.length()) {
                    matchingSymbology = candidate;
                }
            }
        }
        return matchingSymbology;
    }

    public boolean hasCheckDigit() {
        return this != INTERNAL;
    }
}
