package mx.uv.fei.belempointofsale.logic.productimport;


public enum ImportIssueKind {
    REQUIRED_MISSING,
    NOT_A_NUMBER,
    NOT_POSITIVE,
    NEGATIVE,
    TOO_LARGE,
    NOT_WHOLE,
    UNKNOWN_UNIT,
    BARCODE_NOT_DIGITS,
    BARCODE_BAD_CHECK_DIGIT,
    BARCODE_TOO_SHORT,
    NAME_EXISTS,
    BARCODE_EXISTS,
    NAME_REPEATED_IN_FILE,
    BARCODE_REPEATED_IN_FILE
}
