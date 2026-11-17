package mx.uv.fei.belempointofsale.logic.report;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.sale.HouseUseDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SaleDAO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class ReportManager {

    private static final int ONE_DAY = 1;
    private static final String REPORT_FAILED_MESSAGE = "Could not build the sales report";

    private final SaleDAO saleDAO;
    private final HouseUseDAO houseUseDAO;
    private final Clock clock;

    public ReportManager(SaleDAO saleDAO, HouseUseDAO houseUseDAO, Clock clock) {
        this.saleDAO = saleDAO;
        this.houseUseDAO = houseUseDAO;
        this.clock = clock;
    }

    public SalesReport buildSalesReport(ReportPeriod period) throws OperationFailedException {
        LocalDate today = LocalDate.now(clock);
        LocalDateTime fromInclusive = period.firstDay(today).atStartOfDay();
        LocalDateTime toExclusive = period.lastDay(today).plusDays(ONE_DAY).atStartOfDay();
        SalesReport report;
        try {
            report = new SalesReport(
                    period,
                    today,
                    saleDAO.findBetween(fromInclusive, toExclusive),
                    houseUseDAO.summarizeBetween(fromInclusive, toExclusive));
        } catch (DataAccessException e) {
            throw new OperationFailedException(REPORT_FAILED_MESSAGE, e);
        }
        return report;
    }
}
