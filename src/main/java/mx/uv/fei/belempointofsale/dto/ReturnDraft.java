package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;
import java.util.List;


public record ReturnDraft(
        long saleId,
        LocalDateTime returnedAt,
        long creditReducedCents,
        long cashRefundedCents,
        List<ReturnLineDraft> lines) {

    public ReturnDraft {
        lines = List.copyOf(lines);
    }
}
