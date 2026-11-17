package mx.uv.fei.belempointofsale.logic.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;


class PaymentSuggestionsTest {

    @Test
    void forSale_TotalBelowFiftyPesos_SuggestsExactAndNextBills() {
        List<Long> suggestions = PaymentSuggestions.forSale(3600);

        assertEquals(List.of(3600L, 5_000L, 10_000L, 50_000L), suggestions);
    }

    @Test
    void forSale_TotalThatIsARoundBill_DoesNotRepeatIt() {
        List<Long> suggestions = PaymentSuggestions.forSale(10_000);

        assertEquals(List.of(10_000L, 50_000L, 100_000L), suggestions);
    }

    @Test
    void forDebt_DebtOfOneHundredTwentyPesos_SuggestsAllAndSmallerRoundPayments() {
        List<Long> suggestions = PaymentSuggestions.forDebt(12_000);

        assertEquals(List.of(12_000L, 5_000L, 10_000L), suggestions);
    }
}
