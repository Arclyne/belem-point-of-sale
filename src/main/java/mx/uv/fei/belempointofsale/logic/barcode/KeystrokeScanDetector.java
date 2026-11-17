package mx.uv.fei.belempointofsale.logic.barcode;


public final class KeystrokeScanDetector {

    private final ScanTiming timing;
    private final BarcodeScanListener listener;
    private final StringBuilder pendingCharacters = new StringBuilder();
    private long lastKeystrokeMillis;

    public KeystrokeScanDetector(ScanTiming timing, BarcodeScanListener listener) {
        this.timing = timing;
        this.listener = listener;
    }

    public void onCharacter(char character, long timestampMillis) {
        if (!pendingCharacters.isEmpty() && isTooSlow(timestampMillis)) {
            pendingCharacters.setLength(0);
        }
        pendingCharacters.append(character);
        lastKeystrokeMillis = timestampMillis;
    }

    public void onEnter(long timestampMillis) {
        boolean hasArrivedInOneBurst = !pendingCharacters.isEmpty() && !isTooSlow(timestampMillis);
        String candidate = pendingCharacters.toString();
        pendingCharacters.setLength(0);
        if (hasArrivedInOneBurst && candidate.length() >= timing.minLength()) {
            report(candidate);
        }
    }

    private boolean isTooSlow(long timestampMillis) {
        return timestampMillis - lastKeystrokeMillis > timing.maxGapMillis();
    }

    private void report(String candidate) {
        try {
            listener.onBarcodeScanned(Barcode.of(candidate));
        } catch (InvalidBarcodeException e) {
            listener.onScanRejected(candidate, e);
        }
    }
}
