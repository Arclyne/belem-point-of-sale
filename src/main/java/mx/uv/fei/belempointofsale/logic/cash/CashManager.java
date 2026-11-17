package mx.uv.fei.belempointofsale.logic.cash;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.cash.CashDAO;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashWithdrawalDraft;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class CashManager {

    public static final long NO_PURCHASE = 0;
    private static final int LAST_COUNT_ONLY = 1;
    private static final String STATUS_FAILED_MESSAGE = "Could not read the cash status";
    private static final String COUNT_FAILED_MESSAGE = "Could not save the cash count";
    private static final String WITHDRAWAL_FAILED_MESSAGE = "Could not save the cash withdrawal";
    private static final String COUNTS_FAILED_MESSAGE = "Could not read the cash counts";
    private static final String BAD_WITHDRAWAL_MESSAGE = "A withdrawal must be more than zero";

    private final CashDAO cashDAO;
    private final Clock clock;

    public CashManager(CashDAO cashDAO, Clock clock) {
        this.cashDAO = cashDAO;
        this.clock = clock;
    }

    public Optional<CashStatus> findStatus() throws OperationFailedException {
        Optional<CashStatus> status = Optional.empty();
        try {
            Optional<CashCountDTO> lastCount = cashDAO.findRecentCounts(LAST_COUNT_ONLY).stream().findFirst();
            if (lastCount.isPresent()) {
                status = Optional.of(new CashStatus(
                        lastCount.get(),
                        cashDAO.findMovementsAfter(lastCount.get().countedAt())));
            }
        } catch (DataAccessException e) {
            throw new OperationFailedException(STATUS_FAILED_MESSAGE, e);
        }
        return status;
    }

    public CashCountDTO count(long countedCents) throws OperationFailedException {
        Optional<CashStatus> status = findStatus();
        CashCountDTO count = new CashCountDTO(
                LocalDateTime.now(clock),
                status.map(CashStatus::expectedCents).orElse(countedCents),
                countedCents,
                status.isEmpty());
        try {
            cashDAO.insertCount(count);
        } catch (DataAccessException e) {
            throw new OperationFailedException(COUNT_FAILED_MESSAGE, e);
        }
        return count;
    }

    public void withdraw(long amountCents, String note, long purchaseId) throws OperationFailedException {
        if (amountCents <= 0) {
            throw new IllegalArgumentException(BAD_WITHDRAWAL_MESSAGE);
        }
        try {
            cashDAO.insertWithdrawal(
                    new CashWithdrawalDraft(amountCents, note.trim(), LocalDateTime.now(clock), purchaseId));
        } catch (DataAccessException e) {
            throw new OperationFailedException(WITHDRAWAL_FAILED_MESSAGE, e);
        }
    }

    public List<CashCountDTO> listRecentCounts(int limit) throws OperationFailedException {
        List<CashCountDTO> counts;
        try {
            counts = cashDAO.findRecentCounts(limit);
        } catch (DataAccessException e) {
            throw new OperationFailedException(COUNTS_FAILED_MESSAGE, e);
        }
        return counts;
    }
}
