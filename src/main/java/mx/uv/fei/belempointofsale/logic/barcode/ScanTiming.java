package mx.uv.fei.belempointofsale.logic.barcode;


public record ScanTiming(long maxGapMillis, int minLength) {

    private static final long DEFAULT_MAX_GAP_MILLIS = 50;
    private static final int DEFAULT_MIN_LENGTH = 4;
    private static final String NON_POSITIVE_VALUES_MESSAGE = "maxGapMillis and minLength must be positive";

    public ScanTiming {
        if (maxGapMillis <= 0 || minLength <= 0) {
            throw new IllegalArgumentException(NON_POSITIVE_VALUES_MESSAGE);
        }
    }

    public static ScanTiming defaults() {
        return new ScanTiming(DEFAULT_MAX_GAP_MILLIS, DEFAULT_MIN_LENGTH);
    }
}
