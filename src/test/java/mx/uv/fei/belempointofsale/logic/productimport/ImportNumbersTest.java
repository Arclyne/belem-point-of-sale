package mx.uv.fei.belempointofsale.logic.productimport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;


class ImportNumbersTest {

    @Test
    void parse_MoneyWithSignAndThousands_ReturnsTheNumber() {
        Optional<BigDecimal> number = ImportNumbers.parse("$ 1,250.50");

        assertEquals(new BigDecimal("1250.50"), number.orElseThrow());
    }

    @Test
    void parse_PlainDecimal_ReturnsTheNumber() {
        Optional<BigDecimal> number = ImportNumbers.parse("26.5");

        assertEquals(new BigDecimal("26.5"), number.orElseThrow());
    }

    @Test
    void parse_TextWithUnit_ReturnsEmpty() {
        Optional<BigDecimal> number = ImportNumbers.parse("37 KILO");

        assertTrue(number.isEmpty());
    }

    @Test
    void parse_DecimalComma_ReturnsEmpty() {
        Optional<BigDecimal> number = ImportNumbers.parse("12,5");

        assertTrue(number.isEmpty());
    }
}
