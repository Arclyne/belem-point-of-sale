package mx.uv.fei.belempointofsale.logic.customer;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dataaccess.customer.CustomerDAO;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.text.SearchText;


public final class CustomerManager {

    public static final long NEW_CUSTOMER_ID = 0;
    private static final String NO_NAME = "";
    private static final String LIST_FAILED_MESSAGE = "Could not list the customers";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the customer";
    private static final String PAYMENT_FAILED_MESSAGE = "Could not save the payment";
    private static final String MOVEMENTS_FAILED_MESSAGE = "Could not read the movements of the customer";
    private static final String BAD_PAYMENT_MESSAGE = "A payment must be more than zero and at most the debt";

    private final CustomerDAO customerDAO;
    private final Clock clock;

    public CustomerManager(CustomerDAO customerDAO, Clock clock) {
        this.customerDAO = customerDAO;
        this.clock = clock;
    }

    public static List<CustomerDTO> filter(List<CustomerDTO> customers, boolean isLimitedToDebtors, String query) {
        String foldedQuery = SearchText.fold(query);
        return customers.stream()
                .filter(customer -> !isLimitedToDebtors || customer.hasDebt() || !foldedQuery.isEmpty())
                .filter(customer -> SearchText.fold(customer.name()).contains(foldedQuery))
                .sorted(Comparator.comparingLong(CustomerDTO::debtCents).reversed()
                        .thenComparing(CustomerDTO::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public static List<CustomerDTO> debtors(List<CustomerDTO> customers) {
        return filter(customers, true, NO_NAME);
    }

    public static Optional<CustomerDTO> findByName(List<CustomerDTO> customers, String name) {
        String normalizedName = NameNormalizer.normalize(name);
        return customers.stream()
                .filter(customer -> NameNormalizer.normalize(customer.name()).equals(normalizedName))
                .findFirst();
    }

    public static Optional<CustomerDTO> findById(List<CustomerDTO> customers, long customerId) {
        return customers.stream().filter(customer -> customer.id() == customerId).findFirst();
    }

    public List<CustomerDTO> listCustomers() throws OperationFailedException {
        List<CustomerDTO> customers;
        try {
            customers = customerDAO.findAll();
        } catch (DataAccessException e) {
            throw new OperationFailedException(LIST_FAILED_MESSAGE, e);
        }
        return customers;
    }

    public long create(String name) throws CustomerRejectedException, OperationFailedException {
        rejectBadName(name, NEW_CUSTOMER_ID);
        long customerId;
        try {
            customerId = customerDAO.insert(name);
        } catch (DataAccessException e) {
            throw new OperationFailedException(SAVE_FAILED_MESSAGE, e);
        }
        return customerId;
    }

    public void rename(long customerId, String newName) throws CustomerRejectedException, OperationFailedException {
        rejectBadName(newName, customerId);
        try {
            customerDAO.rename(customerId, newName);
        } catch (DataAccessException e) {
            throw new OperationFailedException(SAVE_FAILED_MESSAGE, e);
        }
    }

    public void registerPayment(CustomerDTO customer, long amountCents) throws OperationFailedException {
        if (amountCents <= 0 || amountCents > customer.debtCents()) {
            throw new IllegalArgumentException(BAD_PAYMENT_MESSAGE);
        }
        try {
            customerDAO.insertPayment(customer.id(), amountCents, LocalDateTime.now(clock));
        } catch (DataAccessException e) {
            throw new OperationFailedException(PAYMENT_FAILED_MESSAGE, e);
        }
    }

    public List<CustomerMovementDTO> listMovements(long customerId) throws OperationFailedException {
        List<CustomerMovementDTO> movements;
        try {
            movements = customerDAO.findMovements(customerId);
        } catch (DataAccessException e) {
            throw new OperationFailedException(MOVEMENTS_FAILED_MESSAGE, e);
        }
        return movements;
    }

    private void rejectBadName(String name, long renamedCustomerId)
            throws CustomerRejectedException, OperationFailedException {
        if (NameNormalizer.clean(name).isEmpty()) {
            throw new CustomerRejectedException(CustomerRejection.NAME_MISSING, NO_NAME);
        }
        Optional<CustomerDTO> namesake = findByName(listCustomers(), name)
                .filter(customer -> customer.id() != renamedCustomerId);
        if (namesake.isPresent()) {
            throw new CustomerRejectedException(CustomerRejection.NAME_TAKEN, namesake.get().name());
        }
    }
}
