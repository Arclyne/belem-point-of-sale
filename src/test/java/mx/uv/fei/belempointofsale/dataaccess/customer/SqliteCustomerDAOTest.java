package mx.uv.fei.belempointofsale.dataaccess.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementKind;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleDraft;
import mx.uv.fei.belempointofsale.dto.SaleLineDraft;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteCustomerDAOTest {

    private static final String CUSTOMER_NAME = "Juan";
    private static final long CREDIT_CENTS = 7000;
    private static final long PAYMENT_CENTS = 2000;

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private CustomerDAO customerDAO;

    @BeforeEach
    void createStore() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        customerDAO = store.customerDAO();
    }

    @Test
    void insert_NewName_CustomerStartsWithoutDebt() throws DataAccessException {
        customerDAO.insert(CUSTOMER_NAME);

        CustomerDTO customer = customerDAO.findAll().getFirst();

        assertEquals(CUSTOMER_NAME, customer.name());
        assertEquals(0, customer.debtCents());
        assertTrue(customer.lastCreditSaleAt().isEmpty());
    }

    @Test
    void findAll_CreditSaleThenPayment_DebtIsTheDifference() throws DataAccessException {
        long customerId = sellOnCredit();

        customerDAO.insertPayment(customerId, PAYMENT_CENTS, StoreFixture.START.plusHours(1));

        CustomerDTO customer = customerDAO.findAll().getFirst();
        assertEquals(CREDIT_CENTS - PAYMENT_CENTS, customer.debtCents());
        assertEquals(StoreFixture.START, customer.lastCreditSaleAt().orElseThrow());
    }

    @Test
    void rename_ExistingCustomer_KeepsDebtUnderNewName() throws DataAccessException {
        long customerId = sellOnCredit();

        customerDAO.rename(customerId, "Juan de la esquina");

        CustomerDTO customer = customerDAO.findAll().getFirst();
        assertEquals("Juan de la esquina", customer.name());
        assertEquals(CREDIT_CENTS, customer.debtCents());
    }

    @Test
    void findMovements_CreditSaleThenPayment_ReturnsNewestFirst() throws DataAccessException {
        long customerId = sellOnCredit();
        customerDAO.insertPayment(customerId, PAYMENT_CENTS, StoreFixture.START.plusHours(1));

        List<CustomerMovementDTO> movements = customerDAO.findMovements(customerId);

        assertEquals(CustomerMovementKind.PAYMENT, movements.getFirst().kind());
        assertEquals(CustomerMovementKind.CREDIT_SALE, movements.getLast().kind());
        assertEquals(CREDIT_CENTS, movements.getLast().amountCents());
    }

    private long sellOnCredit() throws DataAccessException {
        ProductDTO cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", 1800, 1350));
        SaleLineDraft line = new SaleLineDraft(cola.id(), 5_000, 1800, 1350, 9000);
        store.saleDAO().insert(
                new SaleDraft(StoreFixture.START, 9000, 2000, 0, CREDIT_CENTS, CUSTOMER_NAME, List.of(line)));
        return customerDAO.findAll().getFirst().id();
    }
}
