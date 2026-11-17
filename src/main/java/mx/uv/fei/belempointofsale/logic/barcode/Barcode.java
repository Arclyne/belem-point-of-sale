package mx.uv.fei.belempointofsale.logic.barcode;

import java.util.regex.Pattern;


public final class Barcode {

    private static final int MAX_LENGTH = 48;
    private static final Pattern ALLOWED_CHARACTERS = Pattern.compile("[A-Za-z0-9._-]+");
    private static final String EMPTY_VALUE = "";

    private final String value;
    private final BarcodeSymbology symbology;

    private Barcode(String value, BarcodeSymbology symbology) {
        this.value = value;
        this.symbology = symbology;
    }

    public static Barcode of(String rawValue) throws InvalidBarcodeException {
        String trimmedValue = rawValue == null ? EMPTY_VALUE : rawValue.trim();
        rejectMalformedValue(trimmedValue, rawValue);
        BarcodeSymbology symbology = BarcodeSymbology.ofValue(trimmedValue);
        if (symbology.hasCheckDigit() && !GtinCheckDigit.isValid(trimmedValue)) {
            throw new InvalidBarcodeException(BarcodeRejectionReason.BAD_CHECK_DIGIT, rawValue);
        }
        return new Barcode(trimmedValue, symbology);
    }

    private static void rejectMalformedValue(String trimmedValue, String rawValue) throws InvalidBarcodeException {
        if (trimmedValue.isEmpty()) {
            throw new InvalidBarcodeException(BarcodeRejectionReason.EMPTY, rawValue);
        }
        if (trimmedValue.length() > MAX_LENGTH) {
            throw new InvalidBarcodeException(BarcodeRejectionReason.TOO_LONG, rawValue);
        }
        if (!ALLOWED_CHARACTERS.matcher(trimmedValue).matches()) {
            throw new InvalidBarcodeException(BarcodeRejectionReason.ILLEGAL_CHARACTERS, rawValue);
        }
    }

    public String value() {
        return value;
    }

    public BarcodeSymbology symbology() {
        return symbology;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Barcode otherBarcode && value.equals(otherBarcode.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
