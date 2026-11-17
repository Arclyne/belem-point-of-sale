package mx.uv.fei.belempointofsale.logic.barcode;


final class SimulatedKeyboard {

    private static final long SCANNER_GAP_MILLIS = 5;
    private static final long HUMAN_GAP_MILLIS = 200;

    private final KeystrokeScanDetector detector;
    private long clockMillis;

    SimulatedKeyboard(KeystrokeScanDetector detector) {
        this.detector = detector;
    }

    void scan(String code) {
        typeCharacters(code, SCANNER_GAP_MILLIS);
        pressEnter(SCANNER_GAP_MILLIS);
    }

    void typeLikeHuman(String text) {
        typeCharacters(text, HUMAN_GAP_MILLIS);
        pressEnter(HUMAN_GAP_MILLIS);
    }

    void typeLikeHumanWithoutEnter(String text) {
        typeCharacters(text, HUMAN_GAP_MILLIS);
    }

    void pressEnterRightAway() {
        pressEnter(SCANNER_GAP_MILLIS);
    }

    void waitMillis(long millis) {
        clockMillis += millis;
    }

    private void typeCharacters(String text, long gapMillis) {
        for (char character : text.toCharArray()) {
            clockMillis += gapMillis;
            detector.onCharacter(character, clockMillis);
        }
    }

    private void pressEnter(long gapMillis) {
        clockMillis += gapMillis;
        detector.onEnter(clockMillis);
    }
}
