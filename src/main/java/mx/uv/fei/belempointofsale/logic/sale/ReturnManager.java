package mx.uv.fei.belempointofsale.logic.sale;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.sale.SaleDAO;
import mx.uv.fei.belempointofsale.dto.ReturnDraft;
import mx.uv.fei.belempointofsale.dto.ReturnLineDraft;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleLineDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;


public final class ReturnManager {

    private static final long NOTHING = 0L;
    private static final String REGISTER_FAILED_MESSAGE = "Could not save the return of the sale ";
    private static final String NOTHING_RETURNED_MESSAGE = "A return needs at least one returned product";
    private static final String EXCESS_MESSAGE = "More was returned than what is left of a sale line";

    private final SaleDAO saleDAO;
    private final Clock clock;

    public ReturnManager(SaleDAO saleDAO, Clock clock) {
        this.saleDAO = saleDAO;
        this.clock = clock;
    }

    public static ReturnQuote quote(SaleDTO sale, Map<Long, Long> returnedMilliByLineId, long customerDebtCents) {
        long amountCents = sale.lines().stream()
                .mapToLong(line -> returnedAmountCents(line, returnedMilliByLineId.getOrDefault(line.id(), NOTHING)))
                .sum();
        long creditLeftCents = Math.max(NOTHING, sale.creditCents() - sale.creditReducedCents());
        long creditReducedCents =
                Math.min(amountCents, Math.min(creditLeftCents, Math.max(NOTHING, customerDebtCents)));
        return new ReturnQuote(amountCents, creditReducedCents, amountCents - creditReducedCents);
    }

    public static Optional<SaleLineDTO> findExcess(SaleDTO sale, Map<Long, Long> returnedMilliByLineId) {
        return sale.lines().stream()
                .filter(line -> returnedMilliByLineId.getOrDefault(line.id(), NOTHING) > line.remainingMilli())
                .findFirst();
    }

    public ReturnQuote register(SaleDTO sale, Map<Long, Long> returnedMilliByLineId, long customerDebtCents)
            throws OperationFailedException {
        ReturnQuote quote = quote(sale, returnedMilliByLineId, customerDebtCents);
        List<ReturnLineDraft> returnedLines = sale.lines().stream()
                .filter(line -> returnedMilliByLineId.getOrDefault(line.id(), NOTHING) > NOTHING)
                .map(line -> toLineDraft(line, returnedMilliByLineId.get(line.id())))
                .toList();
        rejectUnreturnable(sale, returnedMilliByLineId, returnedLines);
        try {
            saleDAO.insertReturn(new ReturnDraft(
                    sale.id(),
                    LocalDateTime.now(clock),
                    quote.creditReducedCents(),
                    quote.cashCents(),
                    returnedLines));
        } catch (DataAccessException e) {
            throw new OperationFailedException(REGISTER_FAILED_MESSAGE + sale.id(), e);
        }
        return quote;
    }

    private void rejectUnreturnable(
            SaleDTO sale, Map<Long, Long> returnedMilliByLineId, List<ReturnLineDraft> returnedLines) {
        if (returnedLines.isEmpty()) {
            throw new IllegalArgumentException(NOTHING_RETURNED_MESSAGE);
        }
        if (findExcess(sale, returnedMilliByLineId).isPresent()) {
            throw new IllegalArgumentException(EXCESS_MESSAGE);
        }
    }

    private static long returnedAmountCents(SaleLineDTO line, long returnedMilli) {
        return Amounts.share(line.lineTotalCents(), returnedMilli, line.quantityMilli());
    }

    private ReturnLineDraft toLineDraft(SaleLineDTO line, long returnedMilli) {
        return new ReturnLineDraft(line.id(), line.productId(), returnedMilli, returnedAmountCents(line, returnedMilli));
    }
}
