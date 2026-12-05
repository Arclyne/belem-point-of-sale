package mx.uv.fei.belempointofsale.logic.report;

import java.time.Clock;
import java.time.LocalDate;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.sale.HouseUseDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SaleDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class ReportManager {

    private static final String REPORT_FAILED_MESSAGE = "Could not build the sales report";

    private final SaleDAO saleDAO;
    private final HouseUseDAO houseUseDAO;
    private final Clock clock;

    public ReportManager(SaleDAO saleDAO, HouseUseDAO houseUseDAO, Clock clock) {
        this.saleDAO = saleDAO;
        this.houseUseDAO = houseUseDAO;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public ReportRange currentRange(RangeStep step) {
        return ReportRange.current(step, today());
    }

    public SalesReport buildSalesReport(ReportRange range) throws OperationFailedException {
        SalesReport report;
        try {
            report = new SalesReport(
                    range,
                    saleDAO.findBetween(range.startInclusive(), range.endExclusive()),
                    houseUseDAO.summarizeBetween(range.startInclusive(), range.endExclusive()),
                    saleDAO.sumCreditReturnedBetween(range.startInclusive(), range.endExclusive()));
        } catch (DataAccessException e) {
            throw new OperationFailedException(REPORT_FAILED_MESSAGE, e);
        }
        return report;
    }
}
