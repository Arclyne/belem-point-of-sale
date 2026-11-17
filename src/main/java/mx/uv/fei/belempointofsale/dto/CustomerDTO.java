package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;
import java.util.Optional;


public record CustomerDTO(long id, String name, long debtCents, Optional<LocalDateTime> lastCreditSaleAt) {

    public boolean hasDebt() {
        return debtCents > 0;
    }
}
