package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;
import java.util.List;


public record SaleDTO(
        long id,
        LocalDateTime soldAt,
        long totalCents,
        long creditCents,
        long creditReducedCents,
        long customerId,
        String customerName,
        List<SaleLineDTO> lines) {

    public SaleDTO {
        lines = List.copyOf(lines);
    }

    public boolean hasCredit() {
        return creditCents > 0;
    }

    public long cashPaidCents() {
        return totalCents - creditCents;
    }
}
