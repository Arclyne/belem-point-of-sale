package mx.uv.fei.belempointofsale.logic.barcode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


class BarcodeTest {

    private static final String VALID_EAN_13 = "5901234123457";
    private static final String EAN_13_WITH_WRONG_CHECK_DIGIT = "5901234123458";
    private static final String VALID_UPC_A = "036000291452";
    private static final String VALID_EAN_8 = "96385074";
    private static final String STORE_ASSIGNED_CODE = "PAN-001";
    private static final String TEN_DIGIT_CODE = "1234567890";
    private static final String CODE_WITH_LAYOUT_ARTIFACT = "7501055'00075";
    private static final String BLANK_VALUE = "   ";
    private static final int LENGTH_OVER_LIMIT = 49;

    @Test
    void of_ThirteenDigitCode_ReturnsEan13Symbology() throws InvalidBarcodeException {
        Barcode barcode = Barcode.of(VALID_EAN_13);

        BarcodeSymbology symbology = barcode.symbology();

        assertEquals(BarcodeSymbology.EAN_13, symbology);
    }

    @Test
    void of_TwelveDigitCode_ReturnsUpcASymbology() throws InvalidBarcodeException {
        Barcode barcode = Barcode.of(VALID_UPC_A);

        BarcodeSymbology symbology = barcode.symbology();

        assertEquals(BarcodeSymbology.UPC_A, symbology);
    }

    @Test
    void of_EightDigitCode_ReturnsEan8Symbology() throws InvalidBarcodeException {
        Barcode barcode = Barcode.of(VALID_EAN_8);

        BarcodeSymbology symbology = barcode.symbology();

        assertEquals(BarcodeSymbology.EAN_8, symbology);
    }

    @Test
    void of_StoreAssignedCode_ReturnsInternalSymbology() throws InvalidBarcodeException {
        Barcode barcode = Barcode.of(STORE_ASSIGNED_CODE);

        BarcodeSymbology symbology = barcode.symbology();

        assertEquals(BarcodeSymbology.INTERNAL, symbology);
    }

    @Test
    void of_StoreAssignedCode_KeepsValue() throws InvalidBarcodeException {
        Barcode barcode = Barcode.of(STORE_ASSIGNED_CODE);

        String value = barcode.value();

        assertEquals(STORE_ASSIGNED_CODE, value);
    }

    @Test
    void of_NumericCodeOfOtherLength_ReturnsInternalSymbology() throws InvalidBarcodeException {
        Barcode barcode = Barcode.of(TEN_DIGIT_CODE);

        BarcodeSymbology symbology = barcode.symbology();

        assertEquals(BarcodeSymbology.INTERNAL, symbology);
    }

    @Test
    void of_ValueWithSurroundingWhitespace_TrimsValue() throws InvalidBarcodeException {
        String rawValue = "  " + VALID_EAN_13 + "\n";

        Barcode barcode = Barcode.of(rawValue);

        assertEquals(VALID_EAN_13, barcode.value());
    }

    @Test
    void of_WrongCheckDigit_ThrowsInvalidBarcodeException() {
        String rawValue = EAN_13_WITH_WRONG_CHECK_DIGIT;

        InvalidBarcodeException rejection = assertThrows(InvalidBarcodeException.class, () -> Barcode.of(rawValue));

        assertEquals(BarcodeRejectionReason.BAD_CHECK_DIGIT, rejection.reason());
    }

    @Test
    void of_BlankValue_ThrowsInvalidBarcodeException() {
        String rawValue = BLANK_VALUE;

        InvalidBarcodeException rejection = assertThrows(InvalidBarcodeException.class, () -> Barcode.of(rawValue));

        assertEquals(BarcodeRejectionReason.EMPTY, rejection.reason());
    }

    @Test
    void of_NullValue_ThrowsInvalidBarcodeException() {
        String rawValue = null;

        InvalidBarcodeException rejection = assertThrows(InvalidBarcodeException.class, () -> Barcode.of(rawValue));

        assertEquals(BarcodeRejectionReason.EMPTY, rejection.reason());
    }

    @Test
    void of_KeyboardLayoutArtifact_ThrowsInvalidBarcodeException() {
        String rawValue = CODE_WITH_LAYOUT_ARTIFACT;

        InvalidBarcodeException rejection = assertThrows(InvalidBarcodeException.class, () -> Barcode.of(rawValue));

        assertEquals(BarcodeRejectionReason.ILLEGAL_CHARACTERS, rejection.reason());
    }

    @Test
    void of_ValueOverMaximumLength_ThrowsInvalidBarcodeException() {
        String rawValue = "A".repeat(LENGTH_OVER_LIMIT);

        InvalidBarcodeException rejection = assertThrows(InvalidBarcodeException.class, () -> Barcode.of(rawValue));

        assertEquals(BarcodeRejectionReason.TOO_LONG, rejection.reason());
    }

    @Test
    void equals_SameValueWithDifferentWhitespace_ReturnsTrue() throws InvalidBarcodeException {
        Barcode barcode = Barcode.of(VALID_EAN_13);
        Barcode sameBarcodeWithWhitespace = Barcode.of(" " + VALID_EAN_13 + " ");

        boolean isEqual = barcode.equals(sameBarcodeWithWhitespace);

        assertTrue(isEqual);
    }
}
