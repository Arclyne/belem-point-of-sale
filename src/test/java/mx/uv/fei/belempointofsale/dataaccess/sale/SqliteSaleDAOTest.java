package mx.uv.fei.belempointofsale.dataaccess.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.OpenSaleLineDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ReturnDraft;
import mx.uv.fei.belempointofsale.dto.ReturnLineDraft;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleDraft;
import mx.uv.fei.belempointofsale.dto.SaleLineDraft;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteSaleDAOTest {

    private static final long PRICE_CENTS = 1800;
    private static final long COST_CENTS = 1350;
    private static final long TWO_PIECES_MILLI = 2_000;
    private static final long ONE_PIECE_MILLI = 1_000;
    private static final long TOTAL_CENTS = 3600;
    private static final long CREDIT_CENTS = 1600;
    private static final String CUSTOMER_NAME = "Doña Mari";
    private static final LocalDateTime DAY_START = StoreFixture.START.toLocalDate().atStartOfDay();

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private ProductDTO cola;

    @BeforeEach
    void createStore() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", PRICE_CENTS, COST_CENTS));
    }

    @Test
    void insert_CashSale_TakesTheSoldQuantityFromStock() throws DataAccessException {
        store.saleDAO().insert(cashSale());

        assertEquals(-TWO_PIECES_MILLI, store.reload(cola).stockMilli());
    }

    @Test
    void insert_AnySale_ClearsTheSaleInProgress() throws DataAccessException {
        store.openSaleDAO().replaceLines(List.of(new OpenSaleLineDTO(cola.id(), TWO_PIECES_MILLI, 0)));

        store.saleDAO().insert(cashSale());

        assertTrue(store.openSaleDAO().findLines().isEmpty());
    }

    @Test
    void insert_SaleOnCreditForUnknownName_CreatesCustomerWithThatDebt() throws DataAccessException {
        store.saleDAO().insert(creditSale());

        CustomerDTO customer = store.customerDAO().findAll().getFirst();

        assertEquals(CUSTOMER_NAME, customer.name());
        assertEquals(CREDIT_CENTS, customer.debtCents());
    }

    @Test
    void findBetween_SaleInsideRange_ReturnsItWithItsLines() throws DataAccessException {
        store.saleDAO().insert(creditSale());

        List<SaleDTO> sales = store.saleDAO().findBetween(DAY_START, DAY_START.plusDays(1));

        assertEquals(1, sales.size());
        assertEquals(CUSTOMER_NAME, sales.getFirst().customerName());
        assertEquals(TWO_PIECES_MILLI, sales.getFirst().lines().getFirst().quantityMilli());
    }

    @Test
    void findBetween_SaleBeforeRange_ReturnsNothing() throws DataAccessException {
        store.saleDAO().insert(cashSale());

        List<SaleDTO> sales = store.saleDAO().findBetween(DAY_START.plusDays(1), DAY_START.plusDays(2));

        assertTrue(sales.isEmpty());
    }

    @Test
    void insertReturn_OnePieceOfCreditSale_PutsStockBackAndLowersDebt() throws DataAccessException {
        long saleId = store.saleDAO().insert(creditSale());
        SaleDTO sale = store.saleDAO().findById(saleId).orElseThrow();
        ReturnLineDraft returnedLine =
                new ReturnLineDraft(sale.lines().getFirst().id(), cola.id(), ONE_PIECE_MILLI, PRICE_CENTS);

        store.saleDAO().insertReturn(
                new ReturnDraft(saleId, StoreFixture.START.plusHours(1), CREDIT_CENTS, 200, List.of(returnedLine)));

        SaleDTO returnedSale = store.saleDAO().findById(saleId).orElseThrow();
        assertEquals(ONE_PIECE_MILLI, returnedSale.lines().getFirst().returnedMilli());
        assertEquals(CREDIT_CENTS, returnedSale.creditReducedCents());
        assertEquals(-ONE_PIECE_MILLI, store.reload(cola).stockMilli());
        assertEquals(0, store.customerDAO().findAll().getFirst().debtCents());
    }

    private SaleDraft cashSale() {
        return new SaleDraft(StoreFixture.START, TOTAL_CENTS, 5000, 1400, 0, "", List.of(colaLine()));
    }

    private SaleDraft creditSale() {
        return new SaleDraft(
                StoreFixture.START, TOTAL_CENTS, 2000, 0, CREDIT_CENTS, CUSTOMER_NAME, List.of(colaLine()));
    }

    private SaleLineDraft colaLine() {
        return new SaleLineDraft(cola.id(), TWO_PIECES_MILLI, PRICE_CENTS, COST_CENTS, TOTAL_CENTS);
    }
}
