package mx.uv.fei.belempointofsale.logic.scale;


public record ScaleReading(ScaleCondition condition, long weightMilli, String rawAnswer) {

    private static final long NO_WEIGHT = 0;
    private static final String NO_ANSWER_TEXT = "";

    public static ScaleReading of(ScaleCondition condition) {
        return new ScaleReading(condition, NO_WEIGHT, NO_ANSWER_TEXT);
    }

    public boolean isReading() {
        return condition == ScaleCondition.STABLE || condition == ScaleCondition.MOVING;
    }

    public boolean isStable() {
        return condition == ScaleCondition.STABLE;
    }

    public boolean hasWeight() {
        return isReading() && weightMilli > NO_WEIGHT;
    }

    public boolean isAnswering() {
        return isReading() || condition == ScaleCondition.NEGATIVE || condition == ScaleCondition.OVERLOAD;
    }
}
