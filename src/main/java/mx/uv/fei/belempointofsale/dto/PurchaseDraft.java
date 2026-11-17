package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;
import java.util.List;


public record PurchaseDraft(String supplierName, LocalDateTime purchasedAt, List<PurchaseLineDraft> lines) {

    public PurchaseDraft {
        lines = List.copyOf(lines);
    }
}
