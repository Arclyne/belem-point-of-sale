package mx.uv.fei.belempointofsale.presentation;

import java.util.Optional;
import java.util.function.LongSupplier;

import javafx.scene.Node;
import javafx.scene.control.TextInputControl;
import mx.uv.fei.belempointofsale.logic.barcode.Barcode;
import mx.uv.fei.belempointofsale.logic.barcode.BarcodeScanListener;
import mx.uv.fei.belempointofsale.logic.barcode.InvalidBarcodeException;
import mx.uv.fei.belempointofsale.logic.barcode.KeystrokeScanDetector;
import mx.uv.fei.belempointofsale.logic.barcode.ScanTiming;


public final class BarcodeScanAdapter implements BarcodeScanListener {

    private final ScanTiming timing = ScanTiming.defaults();
    private final KeystrokeScanDetector detector = new KeystrokeScanDetector(timing, this);
    private final LongSupplier millisClock;
    private long lastCharacterMillis;
    private TextInputControl burstField;
    private String textBeforeBurst;
    private ScanOutcome lastOutcome;

    public BarcodeScanAdapter(LongSupplier millisClock) {
        this.millisClock = millisClock;
    }

    public void noteCharacter(char character, Node focusOwner) {
        long nowMillis = millisClock.getAsLong();
        if (nowMillis - lastCharacterMillis > timing.maxGapMillis()) {
            burstField = focusOwner instanceof TextInputControl focusedField ? focusedField : null;
            textBeforeBurst = burstField == null ? null : burstField.getText();
        }
        lastCharacterMillis = nowMillis;
        detector.onCharacter(character, nowMillis);
    }

    public Optional<ScanOutcome> completeOnEnter() {
        lastOutcome = null;
        detector.onEnter(millisClock.getAsLong());
        if (lastOutcome != null && burstField != null) {
            burstField.setText(textBeforeBurst);
            burstField.end();
        }
        return Optional.ofNullable(lastOutcome);
    }

    @Override
    public void onBarcodeScanned(Barcode barcode) {
        lastOutcome = new ScanOutcome(barcode.value(), true);
    }

    @Override
    public void onScanRejected(String rawValue, InvalidBarcodeException reason) {
        lastOutcome = new ScanOutcome(rawValue, false);
    }

    public record ScanOutcome(String code, boolean isValid) {
    }
}
