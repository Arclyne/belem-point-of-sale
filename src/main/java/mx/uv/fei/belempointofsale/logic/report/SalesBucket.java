package mx.uv.fei.belempointofsale.logic.report;

import java.time.LocalDateTime;


public record SalesBucket(LocalDateTime start, long cents) {
}
