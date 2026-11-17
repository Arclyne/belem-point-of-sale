package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;


public record CustomerMovementDTO(
        CustomerMovementKind kind,
        LocalDateTime occurredAt,
        long amountCents,
        long saleId,
        long saleTotalCents) {

    public boolean isDebtIncrease() {
        return kind == CustomerMovementKind.CREDIT_SALE;
    }
}
