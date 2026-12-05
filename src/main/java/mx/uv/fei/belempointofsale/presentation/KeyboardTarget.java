package mx.uv.fei.belempointofsale.presentation;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public interface KeyboardTarget {

    void handleKeyPressed(KeyEvent event);

    default void handleShortcutKey(KeyCode keyCode) {
    }

    default void restoreFocus() {
    }

    default boolean canAcceptScans() {
        return false;
    }

    default void handleBarcodeScanned(String barcode) {
    }

    default void handleScanRejected() {
    }
}
