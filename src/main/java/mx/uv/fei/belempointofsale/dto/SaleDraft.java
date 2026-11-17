package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;
import java.util.List;


public record SaleDraft(
        LocalDateTime soldAt,
        long totalCents,
        long cashReceivedCents,
        long changeCents,
        long creditCents,
        String customerName,
        List<SaleLineDraft> lines) {

    public SaleDraft {
        lines = List.copyOf(lines);
    }
}
