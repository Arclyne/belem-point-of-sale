package mx.uv.fei.belempointofsale.logic.product;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.product.PurchaseDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SupplierDAO;
import mx.uv.fei.belempointofsale.dto.PurchaseDraft;
import mx.uv.fei.belempointofsale.dto.PurchaseLineDraft;
import mx.uv.fei.belempointofsale.dto.SupplierDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;


public final class PurchaseManager {

    private static final String LIST_FAILED_MESSAGE = "Could not list the suppliers";
    private static final String RECEIVE_FAILED_MESSAGE = "Could not save the received purchase";
    private static final String EMPTY_PURCHASE_MESSAGE = "A purchase needs at least one received product";

    private final PurchaseDAO purchaseDAO;
    private final SupplierDAO supplierDAO;
    private final Clock clock;

    public PurchaseManager(PurchaseDAO purchaseDAO, SupplierDAO supplierDAO, Clock clock) {
        this.purchaseDAO = purchaseDAO;
        this.supplierDAO = supplierDAO;
        this.clock = clock;
    }

    public static long totalCents(List<PurchaseLineDraft> lines) {
        return lines.stream().mapToLong(line -> Amounts.forQuantity(line.unitCostCents(), line.quantityMilli())).sum();
    }

    public List<SupplierDTO> listSuppliers() throws OperationFailedException {
        List<SupplierDTO> suppliers;
        try {
            suppliers = supplierDAO.findAll();
        } catch (DataAccessException e) {
            throw new OperationFailedException(LIST_FAILED_MESSAGE, e);
        }
        return suppliers;
    }

    public long receive(String supplierName, List<PurchaseLineDraft> lines) throws OperationFailedException {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException(EMPTY_PURCHASE_MESSAGE);
        }
        long purchaseId;
        try {
            purchaseId = purchaseDAO.insert(new PurchaseDraft(supplierName, LocalDateTime.now(clock), lines));
        } catch (DataAccessException e) {
            throw new OperationFailedException(RECEIVE_FAILED_MESSAGE, e);
        }
        return purchaseId;
    }
}
