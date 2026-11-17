package mx.uv.fei.belempointofsale.logic.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.sale.Cart;
import mx.uv.fei.belempointofsale.logic.sale.Payment;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class ReportManagerTest {

    private static final LocalDate TODAY = StoreFixture.START.toLocalDate();
    private static final int HOURS_SHOWN_ON_A_QUIET_DAY = 15;

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private ProductDTO cola;
    private ProductDTO bread;

    @BeforeEach
    void createStore() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", 1800, 1350));
        bread = store.addProduct(StoreFixture.pieceDraft("Pan blanco", 5200, 4100));
    }

    @Test
    void firstDay_ThisMonth_IsTheFirstOfTheMonth() {
        LocalDate firstDay = ReportPeriod.THIS_MONTH.firstDay(TODAY);

        assertEquals(TODAY.withDayOfMonth(1), firstDay);
    }

    @Test
    void lastDay_Yesterday_IsTheDayBeforeToday() {
        LocalDate lastDay = ReportPeriod.YESTERDAY.lastDay(TODAY);

        assertEquals(TODAY.minusDays(1), lastDay);
    }

    @Test
    void buildSalesReport_TodayWithTwoSales_AddsSalesProfitAndCredit() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));
        sell(bread, 1, new Payment(0, "Juan"));

        SalesReport report = store.reportManager().buildSalesReport(ReportPeriod.TODAY);

        assertEquals(8800, report.soldCents());
        assertEquals(2000, report.profitCents());
        assertEquals(5200, report.creditCents());
        assertEquals(4400, report.averageSaleCents());
    }

    @Test
    void buildSalesReport_SaleFromYesterday_IsNotPartOfToday() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));
        store.clock().moveTo(StoreFixture.START.plusDays(1));

        SalesReport report = store.reportManager().buildSalesReport(ReportPeriod.TODAY);

        assertTrue(report.sales().isEmpty());
        assertEquals(0, report.averageSaleCents());
    }

    @Test
    void buckets_SingleDay_HasOneBucketPerHourWithTheSaleInItsHour() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));

        List<SalesBucket> buckets = store.reportManager().buildSalesReport(ReportPeriod.TODAY).buckets();

        SalesBucket nineOClock = buckets.stream()
                .filter(bucket -> bucket.start().getHour() == StoreFixture.START.getHour())
                .findFirst()
                .orElseThrow();
        assertEquals(HOURS_SHOWN_ON_A_QUIET_DAY, buckets.size());
        assertEquals(3600, nineOClock.cents());
    }

    @Test
    void buckets_LastSevenDays_HasOneBucketPerDay() throws OperationFailedException {
        List<SalesBucket> buckets = store.reportManager().buildSalesReport(ReportPeriod.LAST_SEVEN_DAYS).buckets();

        assertEquals(7, buckets.size());
    }

    @Test
    void topProducts_TwoProductsSold_RanksTheOneThatSoldMoreMoneyFirst() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));
        sell(bread, 1, Payment.inCash(5200));
        sell(cola, 1, Payment.inCash(1800));

        List<TopProduct> topProducts = store.reportManager().buildSalesReport(ReportPeriod.TODAY).topProducts();

        assertEquals("Coca-Cola 600 ml", topProducts.getFirst().name());
        assertEquals(3_000, topProducts.getFirst().quantityMilli());
        assertEquals(1350, topProducts.getFirst().profitCents());
    }

    private void sell(ProductDTO product, long pieces, Payment payment) throws OperationFailedException {
        Cart cart = new Cart();
        cart.addPieces(product, pieces);
        store.saleManager().charge(cart, payment);
        store.clock().advanceMinutes(1);
    }
}
