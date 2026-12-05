package mx.uv.fei.belempointofsale.logic.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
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
    void currentRange_Day_IsTheFixtureDay() {
        ReportRange range = store.reportManager().currentRange(RangeStep.DAY);

        assertEquals(new ReportRange(TODAY, TODAY, RangeStep.DAY), range);
    }

    @Test
    void buildSalesReport_TodayWithTwoSales_AddsSalesProfitAndCredit() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));
        sell(bread, 1, new Payment(0, "Juan"));

        SalesReport report = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY));

        assertEquals(8800, report.soldCents());
        assertEquals(2000, report.profitCents());
        assertEquals(5200, report.creditCents());
        assertEquals(4400, report.averageSaleCents());
    }

    @Test
    void buildSalesReport_SaleFromYesterday_IsNotPartOfToday() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));
        store.clock().moveTo(StoreFixture.START.plusDays(1));

        SalesReport report = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY));

        assertTrue(report.sales().isEmpty());
        assertEquals(0, report.averageSaleCents());
    }

    @Test
    void buckets_SingleDay_HasOneBucketPerHourWithTheSaleInItsHour() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));

        List<SalesBucket> buckets = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY)).buckets();

        SalesBucket nineOClock = buckets.stream()
                .filter(bucket -> bucket.start().getHour() == StoreFixture.START.getHour())
                .findFirst()
                .orElseThrow();
        assertEquals(HOURS_SHOWN_ON_A_QUIET_DAY, buckets.size());
        assertEquals(3600, nineOClock.cents());
    }

    @Test
    void buckets_SevenDayRange_HasOneBucketPerDay() throws OperationFailedException {
        ReportRange lastSevenDays = ReportRange.between(TODAY.minusDays(6), TODAY);

        List<SalesBucket> buckets = store.reportManager().buildSalesReport(lastSevenDays).buckets();

        assertEquals(7, buckets.size());
    }

    @Test
    void buckets_HalfYearRange_HasOneBucketPerMonth() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));
        ReportRange halfYear = ReportRange.between(TODAY.minusMonths(5).withDayOfMonth(1), TODAY);

        SalesReport report = store.reportManager().buildSalesReport(halfYear);

        assertEquals(BucketSize.MONTH, report.bucketSize());
        assertEquals(6, report.buckets().size());
        assertEquals(3600, report.buckets().getLast().cents());
    }

    @Test
    void topProducts_TwoProductsSold_RanksTheOneThatSoldMoreMoneyFirst() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));
        sell(bread, 1, Payment.inCash(5200));
        sell(cola, 1, Payment.inCash(1800));

        List<TopProduct> topProducts = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY)).topProducts();

        assertEquals("Coca-Cola 600 ml", topProducts.getFirst().name());
        assertEquals(3_000, topProducts.getFirst().quantityMilli());
        assertEquals(1350, topProducts.getFirst().profitCents());
    }

    @Test
    void buildSalesReport_ProductWithoutCost_LeavesItOutOfTheProfit() throws OperationFailedException, DataAccessException {
        ProductDTO gum = store.addProduct(StoreFixture.pieceDraft("Chicle", 500, 0));
        sell(cola, 2, Payment.inCash(3600));
        sell(gum, 3, Payment.inCash(1500));

        SalesReport report = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY));

        assertEquals(5100, report.soldCents());
        assertEquals(900, report.profitCents());
        assertEquals(1500, report.uncostedCents());
        assertEquals(3600, report.costedCents());
        assertTrue(report.isProfitPartial());
    }

    @Test
    void buildSalesReport_EveryProductHasCost_ProfitIsNotPartial() throws OperationFailedException {
        sell(cola, 2, Payment.inCash(3600));

        SalesReport report = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY));

        assertFalse(report.isProfitPartial());
    }

    @Test
    void topProducts_ProductWithoutCost_HasNoKnownProfit() throws OperationFailedException, DataAccessException {
        ProductDTO gum = store.addProduct(StoreFixture.pieceDraft("Chicle", 500, 0));
        sell(gum, 3, Payment.inCash(1500));

        List<TopProduct> topProducts = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY)).topProducts();

        assertFalse(topProducts.getFirst().hasKnownProfit());
        assertEquals(0, topProducts.getFirst().profitCents());
    }

    @Test
    void buildSalesReport_CreditSaleReturnedToday_TakesTheReturnOffTheCredit() throws OperationFailedException {
        sell(bread, 2, new Payment(0, "Juan"));
        returnPieces(1);

        SalesReport report = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY));

        assertEquals(5200, report.creditCents());
    }

    @Test
    void buildSalesReport_CreditSaleReturnedTheNextDay_CountsTheReturnOnTheDayItWasReturned()
            throws OperationFailedException {
        sell(bread, 2, new Payment(0, "Juan"));
        ReportRange saleDay = store.reportManager().currentRange(RangeStep.DAY);
        store.clock().moveTo(StoreFixture.START.plusDays(1));
        returnPieces(1);

        SalesReport saleDayReport = store.reportManager().buildSalesReport(saleDay);
        SalesReport returnDayReport = store.reportManager().buildSalesReport(store.reportManager().currentRange(RangeStep.DAY));

        assertEquals(10400, saleDayReport.creditCents());
        assertEquals(-5200, returnDayReport.creditCents());
    }

    private void returnPieces(long pieces) throws OperationFailedException {
        SaleDTO sale = store.reportManager().buildSalesReport(ReportRange.between(TODAY, TODAY)).sales().getFirst();
        long debtCents = store.customerManager().listCustomers().getFirst().debtCents();
        store.returnManager().register(sale, Map.of(sale.lines().getFirst().id(), pieces * 1_000), debtCents);
    }

    private void sell(ProductDTO product, long pieces, Payment payment) throws OperationFailedException {
        Cart cart = new Cart();
        cart.addPieces(product, pieces);
        store.saleManager().charge(cart, payment);
        store.clock().advanceMinutes(1);
    }
}
