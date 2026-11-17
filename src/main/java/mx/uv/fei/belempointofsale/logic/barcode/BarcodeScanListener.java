package mx.uv.fei.belempointofsale.logic.barcode;


public interface BarcodeScanListener {

    void onBarcodeScanned(Barcode barcode);

    void onScanRejected(String rawValue, InvalidBarcodeException rejection);
}
