package mx.uv.fei.belempointofsale.logic.amount;


public final class Amounts {

    private static final long MILLI_PER_UNIT = 1000;
    private static final long PERCENT = 100;
    private static final long HALF_DIVISOR = 2;

    private Amounts() {
    }

    public static long forQuantity(long unitCents, long quantityMilli) {
        return divideRounding(unitCents * quantityMilli, MILLI_PER_UNIT);
    }

    public static long share(long totalCents, long partMilli, long wholeMilli) {
        return wholeMilli == 0 ? 0 : divideRounding(totalCents * partMilli, wholeMilli);
    }

    public static long quantityFor(long amountCents, long unitCents) {
        return unitCents == 0 ? 0 : divideRounding(amountCents * MILLI_PER_UNIT, unitCents);
    }

    public static long percentOf(long partCents, long wholeCents) {
        return wholeCents == 0 ? 0 : divideRounding(partCents * PERCENT, wholeCents);
    }

    private static long divideRounding(long dividend, long divisor) {
        long half = divisor / HALF_DIVISOR;
        return dividend >= 0 ? (dividend + half) / divisor : -((-dividend + half) / divisor);
    }
}
