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


public final class BarcodeScanAdapter {

    private final Burst strictBurst = new Burst(ScanTiming.defaults());
    private final Burst lenientBurst = new Burst(ScanTiming.lenient());
    private final LongSupplier millisClock;

    public BarcodeScanAdapter(LongSupplier millisClock) {
        this.millisClock = millisClock;
    }

    public void noteCharacter(char character, Node focusOwner) {
        long nowMillis = millisClock.getAsLong();
        strictBurst.note(character, focusOwner, nowMillis);
        lenientBurst.note(character, focusOwner, nowMillis);
    }

    public Optional<ScanOutcome> completeOnEnter(boolean canTargetAcceptScans) {
        long nowMillis = millisClock.getAsLong();
        Optional<ScanOutcome> strictOutcome = strictBurst.complete(nowMillis);
        Optional<ScanOutcome> lenientOutcome = lenientBurst.complete(nowMillis);
        Optional<ScanOutcome> outcome = strictOutcome;
        if (strictOutcome.isPresent()) {
            strictBurst.restoreField();
        } else if (!canTargetAcceptScans && lenientOutcome.isPresent()) {
            lenientBurst.restoreField();
            outcome = lenientOutcome;
        }
        return outcome;
    }

    public record ScanOutcome(String code, boolean isValid) {
    }

    private static final class Burst implements BarcodeScanListener {

        private final ScanTiming timing;
        private final KeystrokeScanDetector detector;
        private long lastCharacterMillis;
        private TextInputControl field;
        private String textBefore;
        private ScanOutcome outcome;

        private Burst(ScanTiming timing) {
            this.timing = timing;
            this.detector = new KeystrokeScanDetector(timing, this);
        }

        private void note(char character, Node focusOwner, long nowMillis) {
            if (nowMillis - lastCharacterMillis > timing.maxGapMillis()) {
                field = focusOwner instanceof TextInputControl focusedField ? focusedField : null;
                textBefore = field == null ? null : field.getText();
            }
            lastCharacterMillis = nowMillis;
            detector.onCharacter(character, nowMillis);
        }

        private Optional<ScanOutcome> complete(long nowMillis) {
            outcome = null;
            detector.onEnter(nowMillis);
            return Optional.ofNullable(outcome);
        }

        private void restoreField() {
            if (field != null) {
                field.setText(textBefore);
                field.end();
            }
        }

        @Override
        public void onBarcodeScanned(Barcode barcode) {
            outcome = new ScanOutcome(barcode.value(), true);
        }

        @Override
        public void onScanRejected(String rawValue, InvalidBarcodeException reason) {
            outcome = new ScanOutcome(rawValue, false);
        }
    }
}
