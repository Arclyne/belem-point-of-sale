package mx.uv.fei.belempointofsale.logic.amount;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;


class DecimalInputTest {

    @Test
    void toCents_PesosWithDecimals_ReturnsCents() {
        long cents = DecimalInput.toCents("12.5");

        assertEquals(1250, cents);
    }

    @Test
    void toCents_EmptyText_ReturnsZero() {
        long cents = DecimalInput.toCents("");

        assertEquals(0, cents);
    }

    @Test
    void toCents_LoneDecimalPoint_ReturnsZero() {
        long cents = DecimalInput.toCents(".");

        assertEquals(0, cents);
    }

    @Test
    void toMilli_QuarterKilo_ReturnsGrams() {
        long milli = DecimalInput.toMilli("0.250");

        assertEquals(250, milli);
    }

    @Test
    void centsToText_WholePesos_DropsTheDecimals() {
        String text = DecimalInput.centsToText(1800);

        assertEquals("18", text);
    }

    @Test
    void centsToText_Zero_ReturnsEmptyText() {
        String text = DecimalInput.centsToText(0);

        assertEquals("", text);
    }

    @Test
    void milliToText_KilosWithGrams_KeepsOnlyNeededDecimals() {
        String text = DecimalInput.milliToText(1_500);

        assertEquals("1.5", text);
    }
}
