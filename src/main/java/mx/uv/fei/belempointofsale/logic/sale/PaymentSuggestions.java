package mx.uv.fei.belempointofsale.logic.sale;

import java.util.ArrayList;
import java.util.List;


public final class PaymentSuggestions {

    private static final List<Long> BILL_STEPS_CENTS = List.of(5_000L, 10_000L, 50_000L, 100_000L);
    private static final List<Long> ROUND_PAYMENTS_CENTS = List.of(5_000L, 10_000L, 20_000L);
    private static final int MAX_SUGGESTIONS = 4;

    private PaymentSuggestions() {
    }

    public static List<Long> forSale(long totalCents) {
        List<Long> suggestions = new ArrayList<>();
        suggestions.add(totalCents);
        for (long billStep : BILL_STEPS_CENTS) {
            long roundedUp = (totalCents + billStep - 1) / billStep * billStep;
            if (roundedUp > totalCents && !suggestions.contains(roundedUp)) {
                suggestions.add(roundedUp);
            }
        }
        return suggestions.stream().limit(MAX_SUGGESTIONS).toList();
    }

    public static List<Long> forDebt(long debtCents) {
        List<Long> suggestions = new ArrayList<>();
        suggestions.add(debtCents);
        ROUND_PAYMENTS_CENTS.stream().filter(roundPayment -> roundPayment < debtCents).forEach(suggestions::add);
        return suggestions;
    }
}
