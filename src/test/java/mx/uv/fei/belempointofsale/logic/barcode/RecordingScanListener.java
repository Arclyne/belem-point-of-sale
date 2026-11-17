package mx.uv.fei.belempointofsale.logic.barcode;

import java.util.ArrayList;
import java.util.List;


final class RecordingScanListener implements BarcodeScanListener {

    final List<Barcode> scannedBarcodes = new ArrayList<>();
    final List<String> rejectedRawValues = new ArrayList<>();
    final List<BarcodeRejectionReason> rejectionReasons = new ArrayList<>();

    @Override
    public void onBarcodeScanned(Barcode barcode) {
        scannedBarcodes.add(barcode);
    }

    @Override
    public void onScanRejected(String rawValue, InvalidBarcodeException rejection) {
        rejectedRawValues.add(rawValue);
        rejectionReasons.add(rejection.reason());
    }
}
