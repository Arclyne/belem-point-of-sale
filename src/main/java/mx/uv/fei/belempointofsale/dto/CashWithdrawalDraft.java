package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;


public record CashWithdrawalDraft(long amountCents, String note, LocalDateTime withdrawnAt, long purchaseId) {
}
