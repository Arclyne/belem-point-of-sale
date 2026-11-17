package mx.uv.fei.belempointofsale.logic.amount;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;


class AmountsTest {

    private static final long PRICE_PER_KILO_CENTS = 16_000;

    @Test
    void forQuantity_QuarterKilo_ReturnsQuarterOfThePrice() {
        long quarterKiloMilli = 250;

        long amountCents = Amounts.forQuantity(PRICE_PER_KILO_CENTS, quarterKiloMilli);

        assertEquals(4000, amountCents);
    }

    @Test
    void forQuantity_AmountWithHalfCent_RoundsUp() {
        long unitCents = 1005;
        long halfUnitMilli = 500;

        long amountCents = Amounts.forQuantity(unitCents, halfUnitMilli);

        assertEquals(503, amountCents);
    }

    @Test
    void quantityFor_TenPesosOfCheese_ReturnsGramsThatMoneyBuys() {
        long tenPesosCents = 1000;

        long quantityMilli = Amounts.quantityFor(tenPesosCents, PRICE_PER_KILO_CENTS);

        assertEquals(63, quantityMilli);
    }

    @Test
    void share_OneOfThreePieces_ReturnsRoundedThird() {
        long totalCents = 1000;

        long shareCents = Amounts.share(totalCents, 1_000, 3_000);

        assertEquals(333, shareCents);
    }

    @Test
    void share_WholeIsZero_ReturnsZero() {
        long shareCents = Amounts.share(1000, 1_000, 0);

        assertEquals(0, shareCents);
    }

    @Test
    void percentOf_ProfitOverCost_ReturnsRoundedPercent() {
        long percent = Amounts.percentOf(450, 1350);

        assertEquals(33, percent);
    }
}
