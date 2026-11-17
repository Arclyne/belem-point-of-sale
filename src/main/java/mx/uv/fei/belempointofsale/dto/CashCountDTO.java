package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;


public record CashCountDTO(LocalDateTime countedAt, long expectedCents, long countedCents, boolean isFirst) {

    public long differenceCents() {
        return countedCents - expectedCents;
    }
}
