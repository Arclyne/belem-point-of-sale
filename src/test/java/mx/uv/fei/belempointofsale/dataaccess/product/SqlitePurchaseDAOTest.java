package mx.uv.fei.belempointofsale.dataaccess.product;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.dto.PurchaseDraft;
import mx.uv.fei.belempointofsale.dto.PurchaseLineDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.dto.SupplierDTO;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqlitePurchaseDAOTest {

    private static final long PRICE_CENTS = 2200;
    private static final long OLD_COST_CENTS = 1650;
    private static final long NEW_COST_CENTS = 1700;
    private static final long RECEIVED_MILLI = 6_000;
    private static final String SUPPLIER_NAME = "Marinela";

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private ProductDTO gansito;

    @BeforeEach
    void createStore() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        gansito = store.addProduct(StoreFixture.pieceDraft("Gansito", PRICE_CENTS, OLD_COST_CENTS));
    }

    @Test
    void insert_LineWithNewCost_AddsStockAndUpdatesCost() throws DataAccessException {
        PurchaseDraft draft = purchaseOf(new PurchaseLineDraft(gansito.id(), RECEIVED_MILLI, NEW_COST_CENTS));

        store.purchaseDAO().insert(draft);

        ProductDTO receivedProduct = store.reload(gansito);
        assertEquals(RECEIVED_MILLI, receivedProduct.stockMilli());
        assertEquals(NEW_COST_CENTS, receivedProduct.costCents());
    }

    @Test
    void insert_LineWithoutCost_KeepsPreviousCost() throws DataAccessException {
        PurchaseDraft draft = purchaseOf(new PurchaseLineDraft(gansito.id(), RECEIVED_MILLI, 0));

        store.purchaseDAO().insert(draft);

        assertEquals(OLD_COST_CENTS, store.reload(gansito).costCents());
    }

    @Test
    void insert_ProductWithoutSupplier_AssignsThePurchaseSupplier() throws DataAccessException {
        PurchaseDraft draft = purchaseOf(new PurchaseLineDraft(gansito.id(), RECEIVED_MILLI, NEW_COST_CENTS));

        store.purchaseDAO().insert(draft);

        assertEquals(SUPPLIER_NAME, store.reload(gansito).supplierName());
    }

    @Test
    void insert_ProductOfAnotherSupplier_KeepsItsSupplier() throws DataAccessException {
        ProductDTO chips = store.addProduct(new ProductDraft(
                "Papas", "", SaleUnit.PIECE, "", "Sabritas", PRICE_CENTS, OLD_COST_CENTS, 0, 0, ""));
        PurchaseDraft draft = purchaseOf(new PurchaseLineDraft(chips.id(), RECEIVED_MILLI, NEW_COST_CENTS));

        store.purchaseDAO().insert(draft);

        assertEquals("Sabritas", store.reload(chips).supplierName());
    }

    @Test
    void findAll_SupplierWithInactiveProduct_CountsOnlyActiveProducts() throws DataAccessException {
        store.purchaseDAO().insert(purchaseOf(new PurchaseLineDraft(gansito.id(), RECEIVED_MILLI, NEW_COST_CENTS)));
        store.productDAO().setActive(gansito.id(), false);

        SupplierDTO supplier = store.supplierDAO().findAll().getFirst();

        assertEquals(SUPPLIER_NAME, supplier.name());
        assertEquals(0, supplier.activeProductCount());
    }

    private PurchaseDraft purchaseOf(PurchaseLineDraft line) {
        return new PurchaseDraft(SUPPLIER_NAME, StoreFixture.START, List.of(line));
    }
}
