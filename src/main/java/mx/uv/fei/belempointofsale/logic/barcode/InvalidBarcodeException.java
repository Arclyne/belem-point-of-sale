package mx.uv.fei.belempointofsale.logic.barcode;


public final class InvalidBarcodeException extends Exception {

    private static final long serialVersionUID = 1L;
    private static final String MESSAGE_SEPARATOR = ": ";

    private final BarcodeRejectionReason reason;

    public InvalidBarcodeException(BarcodeRejectionReason reason, String rawValue) {
        super(reason + MESSAGE_SEPARATOR + rawValue);
        this.reason = reason;
    }

    public BarcodeRejectionReason reason() {
        return reason;
    }
}
