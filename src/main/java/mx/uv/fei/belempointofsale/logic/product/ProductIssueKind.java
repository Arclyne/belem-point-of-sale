package mx.uv.fei.belempointofsale.logic.product;


public enum ProductIssueKind {
    NAME_MISSING,
    NAME_TAKEN,
    BARCODE_BAD_CHECK_DIGIT,
    BARCODE_TOO_SHORT,
    BARCODE_TAKEN,
    PRICE_MISSING
}
