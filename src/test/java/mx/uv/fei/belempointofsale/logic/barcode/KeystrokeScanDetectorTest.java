package mx.uv.fei.belempointofsale.logic.barcode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;


class KeystrokeScanDetectorTest {

    private static final String VALID_EAN_13 = "5901234123457";
    private static final String OTHER_VALID_EAN_13 = "4006381333931";
    private static final String EAN_13_WITH_WRONG_CHECK_DIGIT = "5901234123458";
    private static final String CODE_WITH_LAYOUT_ARTIFACT = "7501055'00075";
    private static final String STORE_ASSIGNED_CODE = "PAN-001";
    private static final String CODE_SHORTER_THAN_MINIMUM = "12";
    private static final String STRAY_KEYSTROKES = "ab";
    private static final long PAUSE_BETWEEN_SCANS_MILLIS = 300;
    private static final long PAUSE_AFTER_STRAY_KEYSTROKES_MILLIS = 500;

    private final RecordingScanListener listener = new RecordingScanListener();
    private final SimulatedKeyboard keyboard =
            new SimulatedKeyboard(new KeystrokeScanDetector(ScanTiming.defaults(), listener));

    @Test
    void onEnter_FastBurst_ReportsScannedBarcode() {
        String code = VALID_EAN_13;

        keyboard.scan(code);

        assertEquals(List.of(VALID_EAN_13), scannedValues());
    }

    @Test
    void onEnter_FastBurst_ReportsSymbology() {
        String code = VALID_EAN_13;

        keyboard.scan(code);

        assertEquals(BarcodeSymbology.EAN_13, listener.scannedBarcodes.get(0).symbology());
    }

    @Test
    void onEnter_HumanTyping_ReportsNothing() {
        String text = VALID_EAN_13;

        keyboard.typeLikeHuman(text);

        assertTrue(listener.scannedBarcodes.isEmpty() && listener.rejectedRawValues.isEmpty());
    }

    @Test
    void onEnter_WrongCheckDigit_ReportsRejection() {
        String code = EAN_13_WITH_WRONG_CHECK_DIGIT;

        keyboard.scan(code);

        assertEquals(List.of(BarcodeRejectionReason.BAD_CHECK_DIGIT), listener.rejectionReasons);
    }

    @Test
    void onEnter_WrongCheckDigit_ReportsNoScannedBarcode() {
        String code = EAN_13_WITH_WRONG_CHECK_DIGIT;

        keyboard.scan(code);

        assertTrue(listener.scannedBarcodes.isEmpty());
    }

    @Test
    void onEnter_TwoConsecutiveScans_ReportsBothSeparately() {
        keyboard.scan(VALID_EAN_13);
        keyboard.waitMillis(PAUSE_BETWEEN_SCANS_MILLIS);

        keyboard.scan(OTHER_VALID_EAN_13);

        assertEquals(List.of(VALID_EAN_13, OTHER_VALID_EAN_13), scannedValues());
    }

    @Test
    void onEnter_ScanAfterStrayKeystrokes_ReportsOnlyTheScan() {
        keyboard.typeLikeHumanWithoutEnter(STRAY_KEYSTROKES);
        keyboard.waitMillis(PAUSE_AFTER_STRAY_KEYSTROKES_MILLIS);

        keyboard.scan(VALID_EAN_13);

        assertEquals(List.of(VALID_EAN_13), scannedValues());
    }

    @Test
    void onEnter_BurstShorterThanMinimumLength_ReportsNothing() {
        String code = CODE_SHORTER_THAN_MINIMUM;

        keyboard.scan(code);

        assertTrue(listener.scannedBarcodes.isEmpty() && listener.rejectedRawValues.isEmpty());
    }

    @Test
    void onEnter_StoreAssignedCode_ReportsInternalSymbology() {
        String code = STORE_ASSIGNED_CODE;

        keyboard.scan(code);

        assertEquals(BarcodeSymbology.INTERNAL, listener.scannedBarcodes.get(0).symbology());
    }

    @Test
    void onEnter_NoPrecedingCharacters_ReportsNothing() {
        SimulatedKeyboard idleKeyboard = keyboard;

        idleKeyboard.pressEnterRightAway();

        assertTrue(listener.scannedBarcodes.isEmpty() && listener.rejectedRawValues.isEmpty());
    }

    @Test
    void onEnter_KeyboardLayoutArtifact_ReportsRejection() {
        String code = CODE_WITH_LAYOUT_ARTIFACT;

        keyboard.scan(code);

        assertEquals(List.of(BarcodeRejectionReason.ILLEGAL_CHARACTERS), listener.rejectionReasons);
    }

    private List<String> scannedValues() {
        return listener.scannedBarcodes.stream().map(Barcode::value).toList();
    }
}
