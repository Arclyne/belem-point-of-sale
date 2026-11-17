package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;


public record CashMovementDTO(
        CashMovementKind kind,
        LocalDateTime occurredAt,
        long cashCents,
        String customerName,
        String note,
        long relatedCents) {

    public boolean isCashOut() {
        return kind == CashMovementKind.RETURN || kind == CashMovementKind.WITHDRAWAL;
    }
}
