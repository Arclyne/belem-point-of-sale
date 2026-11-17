package mx.uv.fei.belempointofsale.logic.cash;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementKind;


public record CashStatus(CashCountDTO lastCount, List<CashMovementDTO> movements) {

    public CashStatus {
        movements = List.copyOf(movements);
    }

    public long cashOf(CashMovementKind kind) {
        return movements.stream()
                .filter(movement -> movement.kind() == kind)
                .mapToLong(CashMovementDTO::cashCents)
                .sum();
    }

    public int countOf(CashMovementKind kind) {
        return (int) movements.stream().filter(movement -> movement.kind() == kind).count();
    }

    public long expectedCents() {
        return lastCount.countedCents()
                + cashOf(CashMovementKind.SALE)
                + cashOf(CashMovementKind.PAYMENT)
                - cashOf(CashMovementKind.RETURN)
                - cashOf(CashMovementKind.WITHDRAWAL);
    }
}
