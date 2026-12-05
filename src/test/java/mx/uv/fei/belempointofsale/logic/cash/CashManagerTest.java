package mx.uv.fei.belempointofsale.logic.cash;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementKind;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.report.RangeStep;
import mx.uv.fei.belempointofsale.logic.report.ReportRange;
import mx.uv.fei.belempointofsale.logic.sale.Cart;
import mx.uv.fei.belempointofsale.logic.sale.Payment;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class CashManagerTest {

    private static final long STARTING_CASH_CENTS = 50_000;
    private static final long ONE_MINUTE = 1;
    private static final ReportRange START_DAY =
            ReportRange.current(RangeStep.DAY, StoreFixture.START.toLocalDate());

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private CashManager cashManager;

    @BeforeEach
    void createCashManager() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        cashManager = store.cashManager();
    }

    @Test
    void findStatus_NeverCounted_ReturnsEmpty() throws OperationFailedException {
        assertTrue(cashManager.findStatus().isEmpty());
    }

    @Test
    void count_FirstTime_IsMarkedAsFirstAndBecomesTheExpectedCash() throws OperationFailedException {
        CashCountDTO firstCount = cashManager.count(STARTING_CASH_CENTS);

        assertTrue(firstCount.isFirst());
        assertEquals(STARTING_CASH_CENTS, cashManager.findStatus().orElseThrow().expectedCents());
    }

    @Test
    void findStatus_CashSaleCreditSaleAndWithdrawal_ExpectsOnlyTheCashThatMoved()
            throws OperationFailedException, DataAccessException {
        cashManager.count(STARTING_CASH_CENTS);
        store.clock().advanceMinutes(ONE_MINUTE);
        sellTwoColas(Payment.inCash(5000));
        sellTwoColas(new Payment(1000, "Juan"));
        cashManager.withdraw(20_000, " Compras ", CashManager.NO_PURCHASE);

        CashStatus status = cashManager.findStatus().orElseThrow();

        assertEquals(4600, status.cashOf(CashMovementKind.SALE));
        assertEquals(2, status.countOf(CashMovementKind.SALE));
        assertEquals(20_000, status.cashOf(CashMovementKind.WITHDRAWAL));
        assertEquals(34_600, status.expectedCents());
    }

    @Test
    void count_SecondTimeWithLessCash_RecordsTheShortageAndStartsOver()
            throws OperationFailedException, DataAccessException {
        cashManager.count(STARTING_CASH_CENTS);
        store.clock().advanceMinutes(ONE_MINUTE);
        sellTwoColas(Payment.inCash(3600));
        store.clock().advanceMinutes(ONE_MINUTE);

        CashCountDTO secondCount = cashManager.count(53_000);

        assertFalse(secondCount.isFirst());
        assertEquals(-600, secondCount.differenceCents());
        assertEquals(53_000, cashManager.findStatus().orElseThrow().expectedCents());
    }

    @Test
    void listCountedPeriods_NothingCountedInTheRange_ReturnsEmptyList() throws OperationFailedException {
        cashManager.count(STARTING_CASH_CENTS);

        List<CountedPeriod> periods = cashManager.listCountedPeriods(START_DAY.previous());

        assertTrue(periods.isEmpty());
    }

    @Test
    void listCountedPeriods_FirstCount_HasNoEarlierPeriod() throws OperationFailedException {
        cashManager.count(STARTING_CASH_CENTS);

        List<CountedPeriod> periods = cashManager.listCountedPeriods(START_DAY);

        assertEquals(1, periods.size());
        assertTrue(periods.getFirst().sinceLastCount().isEmpty());
    }

    @Test
    void listCountedPeriods_TwoCountsWithSalesBetweenAndAfter_KeepsEachSaleInItsOwnPeriod()
            throws OperationFailedException, DataAccessException {
        cashManager.count(STARTING_CASH_CENTS);
        store.clock().advanceMinutes(ONE_MINUTE);
        sellTwoColas(Payment.inCash(3600));
        store.clock().advanceMinutes(ONE_MINUTE);
        cashManager.count(53_000);
        store.clock().advanceMinutes(ONE_MINUTE);
        sellTwoColas(Payment.inCash(3600));
        cashManager.withdraw(10_000, "Compras", CashManager.NO_PURCHASE);
        store.clock().advanceMinutes(ONE_MINUTE);
        cashManager.count(46_600);

        List<CountedPeriod> periods = cashManager.listCountedPeriods(START_DAY);

        CashStatus latestPeriod = periods.getFirst().sinceLastCount().orElseThrow();
        CashStatus middlePeriod = periods.get(1).sinceLastCount().orElseThrow();
        assertEquals(3, periods.size());
        assertEquals(2, latestPeriod.movements().size());
        assertEquals(periods.getFirst().count().expectedCents(), latestPeriod.expectedCents());
        assertEquals(1, middlePeriod.movements().size());
        assertEquals(-600, periods.get(1).count().differenceCents());
        assertEquals(periods.get(1).count().expectedCents(), middlePeriod.expectedCents());
    }

    @Test
    void listCountedPeriods_EarlierCountOutsideTheRange_StillStartsThePeriodFromIt()
            throws OperationFailedException, DataAccessException {
        cashManager.count(STARTING_CASH_CENTS);
        store.clock().advanceMinutes(ONE_MINUTE);
        sellTwoColas(Payment.inCash(3600));
        store.clock().moveTo(StoreFixture.START.plusDays(1));
        cashManager.count(53_600);

        LocalDate nextDay = StoreFixture.START.toLocalDate().plusDays(1);

        List<CountedPeriod> periods = cashManager.listCountedPeriods(START_DAY.next(nextDay));

        CashStatus period = periods.getFirst().sinceLastCount().orElseThrow();
        assertEquals(1, periods.size());
        assertEquals(STARTING_CASH_CENTS, period.lastCount().countedCents());
        assertEquals(3600, period.cashOf(CashMovementKind.SALE));
    }

    @Test
    void withdraw_ZeroAmount_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> cashManager.withdraw(0, "", CashManager.NO_PURCHASE));
    }

    private void sellTwoColas(Payment payment) throws OperationFailedException, DataAccessException {
        ProductDTO cola = store.productDAO().findAll().stream().findFirst().orElse(null);
        if (cola == null) {
            cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", 1800, 1350));
        }
        Cart cart = new Cart();
        cart.addPieces(cola, 2);
        store.saleManager().charge(cart, payment);
    }
}
