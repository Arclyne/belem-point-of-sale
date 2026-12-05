package mx.uv.fei.belempointofsale.logic.cash;

import java.util.Optional;

import mx.uv.fei.belempointofsale.dto.CashCountDTO;


public record CountedPeriod(CashCountDTO count, Optional<CashStatus> sinceLastCount) {
}
