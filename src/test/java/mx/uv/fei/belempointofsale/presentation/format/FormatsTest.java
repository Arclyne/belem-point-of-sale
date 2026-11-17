package mx.uv.fei.belempointofsale.presentation.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import mx.uv.fei.belempointofsale.dto.SaleUnit;
import org.junit.jupiter.api.Test;


class FormatsTest {

    private static final String SINGULAR = "producto";
    private static final String PLURAL = "productos";

    @Test
    void money_ThousandsWithCents_GroupsThousandsAndKeepsTwoDecimals() {
        long cents = 123_450;

        String money = Formats.money(cents);

        assertEquals("$1,234.50", money);
    }

    @Test
    void money_NegativeAmount_PutsTheMinusSignBeforeThePesoSign() {
        long cents = -1_850;

        String money = Formats.money(cents);

        assertEquals("−$18.50", money);
    }

    @Test
    void wholeMoney_AmountWithoutCents_DropsTheDecimals() {
        long cents = 20_000;

        String money = Formats.wholeMoney(cents);

        assertEquals("$200", money);
    }

    @Test
    void wholeMoney_AmountWithCents_KeepsTheDecimals() {
        long cents = 20_050;

        String money = Formats.wholeMoney(cents);

        assertEquals("$200.50", money);
    }

    @Test
    void quantity_WholePieces_ShowsTheNumberAlone() {
        long quantityMilli = 6_000;

        String quantity = Formats.quantity(SaleUnit.PIECE, quantityMilli);

        assertEquals("6", quantity);
    }

    @Test
    void quantity_NoStock_ShowsZero() {
        long quantityMilli = 0;

        String quantity = Formats.quantity(SaleUnit.PIECE, quantityMilli);

        assertEquals("0", quantity);
    }

    @Test
    void quantity_KilogramsWithFraction_AddsTheKiloSuffix() {
        long quantityMilli = 2_500;

        String quantity = Formats.quantity(SaleUnit.KILOGRAM, quantityMilli);

        assertEquals("2.5 kg", quantity);
    }

    @Test
    void quantity_NegativeStock_PutsTheMinusSignFirst() {
        long quantityMilli = -3_000;

        String quantity = Formats.quantity(SaleUnit.PIECE, quantityMilli);

        assertEquals("−3", quantity);
    }

    @Test
    void weight_LessThanOneKilo_ShowsGrams() {
        long weightMilli = 250;

        String weight = Formats.weight(weightMilli);

        assertEquals("250 g", weight);
    }

    @Test
    void weight_OneKiloOrMore_ShowsKilosWithThreeDecimals() {
        long weightMilli = 1_250;

        String weight = Formats.weight(weightMilli);

        assertEquals("1.250 kg", weight);
    }

    @Test
    void soldQuantity_WeighedProduct_ShowsTheWeight() {
        long quantityMilli = 63;

        String quantity = Formats.soldQuantity(SaleUnit.KILOGRAM, quantityMilli);

        assertEquals("63 g", quantity);
    }

    @Test
    void soldQuantity_PieceProduct_ShowsThePieces() {
        long quantityMilli = 2_000;

        String quantity = Formats.soldQuantity(SaleUnit.PIECE, quantityMilli);

        assertEquals("2", quantity);
    }

    @Test
    void count_One_UsesTheSingular() {
        long count = 1;

        String label = Formats.count(count, SINGULAR, PLURAL);

        assertEquals("1 producto", label);
    }

    @Test
    void count_Several_UsesThePlural() {
        long count = 4;

        String label = Formats.count(count, SINGULAR, PLURAL);

        assertEquals("4 productos", label);
    }

    @Test
    void count_Zero_UsesThePlural() {
        long count = 0;

        String label = Formats.count(count, SINGULAR, PLURAL);

        assertEquals("0 productos", label);
    }
}
