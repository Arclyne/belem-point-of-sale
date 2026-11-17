package mx.uv.fei.belempointofsale.logic.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Map;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class ReturnManagerTest {

    private static final long PRICE_CENTS = 1800;
    private static final long ONE_PIECE_MILLI = 1_000;
    private static final long NO_DEBT = 0;

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private ProductDTO cola;

    @BeforeEach
    void createStore() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", PRICE_CENTS, 1350));
    }

    @Test
    void quote_CashSale_RefundsEverythingInCash() throws OperationFailedException {
        SaleDTO sale = sellThreeColas(Payment.inCash(5400));

        ReturnQuote quote = ReturnManager.quote(sale, oneColaOf(sale), NO_DEBT);

        assertEquals(new ReturnQuote(PRICE_CENTS, 0, PRICE_CENTS), quote);
    }

    @Test
    void quote_SaleFullyOnCredit_LowersTheDebtWithoutCash() throws OperationFailedException {
        SaleDTO sale = sellThreeColas(new Payment(0, "Juan"));

        ReturnQuote quote = ReturnManager.quote(sale, oneColaOf(sale), sale.creditCents());

        assertEquals(new ReturnQuote(PRICE_CENTS, PRICE_CENTS, 0), quote);
    }

    @Test
    void quote_CreditSmallerThanReturn_RefundsTheRestInCash() throws OperationFailedException {
        SaleDTO sale = sellThreeColas(new Payment(4400, "Juan"));

        ReturnQuote quote = ReturnManager.quote(sale, oneColaOf(sale), sale.creditCents());

        assertEquals(new ReturnQuote(PRICE_CENTS, 1000, 800), quote);
    }

    @Test
    void register_OneCola_MarksItReturnedAndPutsItBackInStock() throws OperationFailedException, DataAccessException {
        SaleDTO sale = sellThreeColas(Payment.inCash(5400));

        store.returnManager().register(sale, oneColaOf(sale), NO_DEBT);

        SaleDTO returnedSale = store.saleManager().findSale(sale.id()).orElseThrow();
        assertEquals(ONE_PIECE_MILLI, returnedSale.lines().getFirst().returnedMilli());
        assertEquals(-2 * ONE_PIECE_MILLI, store.reload(cola).stockMilli());
        assertEquals(PRICE_CENTS, SaleFigures.returnedCents(returnedSale));
    }

    @Test
    void register_MoreThanSold_ThrowsIllegalArgumentException() throws OperationFailedException {
        SaleDTO sale = sellThreeColas(Payment.inCash(5400));
        Map<Long, Long> fourColas = Map.of(sale.lines().getFirst().id(), 4 * ONE_PIECE_MILLI);

        assertThrows(IllegalArgumentException.class, () -> store.returnManager().register(sale, fourColas, NO_DEBT));
    }

    @Test
    void hasSomethingToReturn_EverythingReturned_ReturnsFalse() throws OperationFailedException {
        SaleDTO sale = sellThreeColas(Payment.inCash(5400));
        store.returnManager().register(sale, Map.of(sale.lines().getFirst().id(), 3 * ONE_PIECE_MILLI), NO_DEBT);

        SaleDTO returnedSale = store.saleManager().findSale(sale.id()).orElseThrow();

        assertFalse(SaleFigures.hasSomethingToReturn(returnedSale));
        assertTrue(SaleFigures.hasSomethingToReturn(sale));
    }

    private SaleDTO sellThreeColas(Payment payment) throws OperationFailedException {
        Cart cart = new Cart();
        cart.addPieces(cola, 3);
        SaleReceipt receipt = store.saleManager().charge(cart, payment);
        return store.saleManager().findSale(receipt.saleId()).orElseThrow();
    }

    private Map<Long, Long> oneColaOf(SaleDTO sale) {
        return Map.of(sale.lines().getFirst().id(), ONE_PIECE_MILLI);
    }
}
