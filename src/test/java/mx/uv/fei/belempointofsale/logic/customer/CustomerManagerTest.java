package mx.uv.fei.belempointofsale.logic.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.sale.Cart;
import mx.uv.fei.belempointofsale.logic.sale.Payment;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class CustomerManagerTest {

    private static final CustomerDTO MARI = new CustomerDTO(1, "Doña Mari", 35_000, Optional.empty());
    private static final CustomerDTO JUAN = new CustomerDTO(2, "Juan", 12_000, Optional.empty());
    private static final CustomerDTO BETO = new CustomerDTO(3, "Don Beto", 0, Optional.empty());
    private static final List<CustomerDTO> CUSTOMERS = List.of(BETO, JUAN, MARI);

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private CustomerManager customerManager;

    @BeforeEach
    void createCustomerManager() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        customerManager = store.customerManager();
    }

    @Test
    void filter_OnlyDebtorsWithoutQuery_ReturnsDebtorsByBiggestDebt() {
        List<CustomerDTO> shownCustomers = CustomerManager.filter(CUSTOMERS, true, "");

        assertEquals(List.of(MARI, JUAN), shownCustomers);
    }

    @Test
    void filter_OnlyDebtorsWithQuery_AlsoFindsCustomersWithoutDebt() {
        List<CustomerDTO> shownCustomers = CustomerManager.filter(CUSTOMERS, true, "beto");

        assertEquals(List.of(BETO), shownCustomers);
    }

    @Test
    void create_NameUsedWithOtherCapitals_ThrowsRejectionNamingTheExistingCustomer()
            throws CustomerRejectedException, OperationFailedException {
        customerManager.create("Doña Mari");

        CustomerRejectedException exception =
                assertThrows(CustomerRejectedException.class, () -> customerManager.create("doña  mari"));

        assertEquals(CustomerRejection.NAME_TAKEN, exception.rejection());
        assertEquals("Doña Mari", exception.existingName());
    }

    @Test
    void create_BlankName_ThrowsNameMissingRejection() {
        CustomerRejectedException exception =
                assertThrows(CustomerRejectedException.class, () -> customerManager.create("   "));

        assertEquals(CustomerRejection.NAME_MISSING, exception.rejection());
    }

    @Test
    void rename_SameCustomerKeepingItsName_IsAccepted() throws CustomerRejectedException, OperationFailedException {
        long customerId = customerManager.create("Juan");

        customerManager.rename(customerId, "JUAN");

        assertEquals("JUAN", customerManager.listCustomers().getFirst().name());
    }

    @Test
    void registerPayment_PartOfTheDebt_LowersTheDebt() throws DataAccessException, OperationFailedException {
        CustomerDTO debtor = customerOwing();

        customerManager.registerPayment(debtor, 1000);

        assertEquals(debtor.debtCents() - 1000, customerManager.listCustomers().getFirst().debtCents());
    }

    @Test
    void registerPayment_MoreThanTheDebt_ThrowsIllegalArgumentException()
            throws DataAccessException, OperationFailedException {
        CustomerDTO debtor = customerOwing();
        long tooMuchCents = debtor.debtCents() + 1;

        assertThrows(IllegalArgumentException.class, () -> customerManager.registerPayment(debtor, tooMuchCents));
    }

    private CustomerDTO customerOwing() throws DataAccessException, OperationFailedException {
        ProductDTO cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", 1800, 1350));
        Cart cart = new Cart();
        cart.addPieces(cola, 2);
        store.saleManager().charge(cart, new Payment(0, "Juan"));
        return customerManager.listCustomers().getFirst();
    }
}
