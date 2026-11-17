package mx.uv.fei.belempointofsale.logic.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SaleManagerTest {

    private static final long PRICE_CENTS = 1800;
    private static final long TOTAL_CENTS = 3600;

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private SaleManager saleManager;
    private Cart cart;

    @BeforeEach
    void createCartWithTwoColas() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        saleManager = store.saleManager();
        ProductDTO cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", PRICE_CENTS, 1350));
        cart = new Cart();
        cart.addPieces(cola, 2);
    }

    @Test
    void charge_CashAboveTotal_ReturnsTheChange() throws OperationFailedException {
        SaleReceipt receipt = saleManager.charge(cart, Payment.inCash(5000));

        assertEquals(TOTAL_CENTS, receipt.totalCents());
        assertEquals(1400, receipt.changeCents());
        assertEquals(0, receipt.creditCents());
    }

    @Test
    void charge_PartOnCredit_LeavesTheRestAsCustomerDebt() throws OperationFailedException, DataAccessException {
        SaleReceipt receipt = saleManager.charge(cart, new Payment(2000, "Doña Mari"));

        CustomerDTO customer = store.customerDAO().findAll().getFirst();
        assertEquals(1600, receipt.creditCents());
        assertEquals(0, receipt.changeCents());
        assertEquals(1600, customer.debtCents());
    }

    @Test
    void charge_CashBelowTotalWithoutCustomer_ThrowsIllegalArgumentException() {
        Payment shortPayment = Payment.inCash(2000);

        assertThrows(IllegalArgumentException.class, () -> saleManager.charge(cart, shortPayment));
    }

    @Test
    void charge_EmptyCart_ThrowsIllegalArgumentException() {
        Cart emptyCart = new Cart();

        assertThrows(IllegalArgumentException.class, () -> saleManager.charge(emptyCart, Payment.inCash(5000)));
    }

    @Test
    void recoverOpenSale_SavedCart_ReturnsTheSameLines() throws OperationFailedException, DataAccessException {
        saleManager.saveOpenSale(cart);

        Cart recoveredCart = saleManager.recoverOpenSale(store.productDAO().findAll());

        assertEquals(TOTAL_CENTS, recoveredCart.totalCents());
        assertEquals(2, recoveredCart.lines().getFirst().pieces());
    }

    @Test
    void recoverOpenSale_AfterCharging_ReturnsEmptyCart() throws OperationFailedException, DataAccessException {
        saleManager.saveOpenSale(cart);
        saleManager.charge(cart, Payment.inCash(TOTAL_CENTS));

        Cart recoveredCart = saleManager.recoverOpenSale(store.productDAO().findAll());

        assertTrue(recoveredCart.isEmpty());
    }
}
