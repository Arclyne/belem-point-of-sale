package mx.uv.fei.belempointofsale.logic.scale;


public final class StabilityTracker {

    public static final long SETTLE_MILLIS = 500;
    private static final long SAME_WEIGHT_TOLERANCE_MILLI = 2;
    private static final long NO_WEIGHT = 0;

    private long lastWeightMilli = Long.MIN_VALUE;
    private long unchangedSinceMillis;

    public ScaleReading update(WeightAnswer answer, String rawAnswer, long nowMillis) {
        boolean isSameWeight = lastWeightMilli != Long.MIN_VALUE
                && Math.abs(answer.weightMilli() - lastWeightMilli) <= SAME_WEIGHT_TOLERANCE_MILLI;
        if (!isSameWeight) {
            lastWeightMilli = answer.weightMilli();
            unchangedSinceMillis = nowMillis;
        }
        ScaleCondition condition;
        if (answer.isOverload()) {
            condition = ScaleCondition.OVERLOAD;
        } else if (answer.weightMilli() < NO_WEIGHT) {
            condition = ScaleCondition.NEGATIVE;
        } else if (answer.stability() == Stability.STABLE) {
            condition = ScaleCondition.STABLE;
        } else if (answer.stability() == Stability.MOVING) {
            condition = ScaleCondition.MOVING;
        } else {
            condition = nowMillis - unchangedSinceMillis >= SETTLE_MILLIS ? ScaleCondition.STABLE : ScaleCondition.MOVING;
        }
        return new ScaleReading(condition, answer.weightMilli(), rawAnswer);
    }

    public void reset() {
        lastWeightMilli = Long.MIN_VALUE;
    }
}
