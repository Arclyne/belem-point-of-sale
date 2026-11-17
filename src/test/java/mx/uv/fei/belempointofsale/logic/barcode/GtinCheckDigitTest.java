package mx.uv.fei.belempointofsale.logic.barcode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


class GtinCheckDigitTest {

    private static final String VALID_EAN_13 = "5901234123457";
    private static final String OTHER_VALID_EAN_13 = "4006381333931";
    private static final String OTHER_VALID_EAN_13_PAYLOAD = "400638133393";
    private static final int OTHER_VALID_EAN_13_CHECK_DIGIT = 1;
    private static final String VALID_UPC_A = "036000291452";
    private static final String VALID_EAN_8 = "96385074";
    private static final String EAN_13_WITH_ALTERED_CHECK_DIGIT = "5901234123458";
    private static final String EAN_13_WITH_SWAPPED_DIGITS = "5901234123547";
    private static final String SINGLE_CHARACTER = "7";
    private static final String ZERO_PAYLOAD = "0";
    private static final int ZERO_PAYLOAD_CHECK_DIGIT = 0;

    @Test
    void isValid_KnownEan13Code_ReturnsTrue() {
        String code = VALID_EAN_13;

        boolean isValid = GtinCheckDigit.isValid(code);

        assertTrue(isValid);
    }

    @Test
    void isValid_OtherKnownEan13Code_ReturnsTrue() {
        String code = OTHER_VALID_EAN_13;

        boolean isValid = GtinCheckDigit.isValid(code);

        assertTrue(isValid);
    }

    @Test
    void isValid_KnownUpcACode_ReturnsTrue() {
        String code = VALID_UPC_A;

        boolean isValid = GtinCheckDigit.isValid(code);

        assertTrue(isValid);
    }

    @Test
    void isValid_KnownEan8Code_ReturnsTrue() {
        String code = VALID_EAN_8;

        boolean isValid = GtinCheckDigit.isValid(code);

        assertTrue(isValid);
    }

    @Test
    void isValid_AlteredCheckDigit_ReturnsFalse() {
        String code = EAN_13_WITH_ALTERED_CHECK_DIGIT;

        boolean isValid = GtinCheckDigit.isValid(code);

        assertFalse(isValid);
    }

    @Test
    void isValid_SwappedAdjacentDigits_ReturnsFalse() {
        String code = EAN_13_WITH_SWAPPED_DIGITS;

        boolean isValid = GtinCheckDigit.isValid(code);

        assertFalse(isValid);
    }

    @Test
    void isValid_SingleCharacter_ReturnsFalse() {
        String code = SINGLE_CHARACTER;

        boolean isValid = GtinCheckDigit.isValid(code);

        assertFalse(isValid);
    }

    @Test
    void calculate_Ean13Payload_ReturnsCheckDigit() {
        String payload = OTHER_VALID_EAN_13_PAYLOAD;

        int checkDigit = GtinCheckDigit.calculate(payload);

        assertEquals(OTHER_VALID_EAN_13_CHECK_DIGIT, checkDigit);
    }

    @Test
    void calculate_ZeroPayload_ReturnsZero() {
        String payload = ZERO_PAYLOAD;

        int checkDigit = GtinCheckDigit.calculate(payload);

        assertEquals(ZERO_PAYLOAD_CHECK_DIGIT, checkDigit);
    }
}
