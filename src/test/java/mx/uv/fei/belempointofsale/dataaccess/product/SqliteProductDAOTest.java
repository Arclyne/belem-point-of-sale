package mx.uv.fei.belempointofsale.dataaccess.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteProductDAOTest {

    private static final String BARCODE = "7501055300075";
    private static final long PRICE_CENTS = 1800;
    private static final long COST_CENTS = 1350;
    private static final long INITIAL_STOCK_MILLI = 12_000;
    private static final long MINIMUM_STOCK_MILLI = 6_000;
    private static final ProductDraft COLA_DRAFT = new ProductDraft(
            "  Coca-Cola   600 ml ", BARCODE, SaleUnit.PIECE, "Bebidas", "Coca-Cola FEMSA", PRICE_CENTS, COST_CENTS,
            INITIAL_STOCK_MILLI, MINIMUM_STOCK_MILLI, "");

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private ProductDAO productDAO;

    @BeforeEach
    void createProductDAO() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        productDAO = store.productDAO();
    }

    @Test
    void insert_CompleteDraft_StoresCleanNameAndEveryField() throws DataAccessException {
        long productId = productDAO.insert(COLA_DRAFT);

        ProductDTO storedProduct = productDAO.findById(productId).orElseThrow();

        assertEquals("Coca-Cola 600 ml", storedProduct.name());
        assertEquals(BARCODE, storedProduct.barcode());
        assertEquals("Bebidas", storedProduct.categoryName());
        assertEquals("Coca-Cola FEMSA", storedProduct.supplierName());
        assertEquals(INITIAL_STOCK_MILLI, storedProduct.stockMilli());
        assertTrue(storedProduct.isActive());
    }

    @Test
    void insert_DraftWithoutOptionalData_StoresEmptyTexts() throws DataAccessException {
        ProductDTO storedProduct = store.addProduct(StoreFixture.pieceDraft("Pan blanco", PRICE_CENTS, COST_CENTS));

        assertEquals("", storedProduct.barcode());
        assertEquals("", storedProduct.categoryName());
        assertEquals("", storedProduct.supplierName());
    }

    @Test
    void insert_NameAlreadyStoredWithOtherCapitals_ThrowsDataAccessException() throws DataAccessException {
        productDAO.insert(StoreFixture.pieceDraft("Pan blanco", PRICE_CENTS, COST_CENTS));
        ProductDraft sameNameDraft = StoreFixture.pieceDraft("PAN  BLANCO", PRICE_CENTS, COST_CENTS);

        assertThrows(DataAccessException.class, () -> productDAO.insert(sameNameDraft));
    }

    @Test
    void update_ChangedDraft_KeepsStockAndStoresNewData() throws DataAccessException {
        long productId = productDAO.insert(COLA_DRAFT);
        ProductDraft changedDraft = new ProductDraft(
                "Coca-Cola 1 L", "", SaleUnit.PIECE, "Refrescos", "", 2500, 1900, 0, 3_000, "");

        productDAO.update(productId, changedDraft);

        ProductDTO storedProduct = productDAO.findById(productId).orElseThrow();
        assertEquals("Coca-Cola 1 L", storedProduct.name());
        assertEquals("Refrescos", storedProduct.categoryName());
        assertEquals("", storedProduct.supplierName());
        assertEquals(INITIAL_STOCK_MILLI, storedProduct.stockMilli());
    }

    @Test
    void setActive_False_ProductIsStoredAsInactive() throws DataAccessException {
        long productId = productDAO.insert(COLA_DRAFT);

        productDAO.setActive(productId, false);

        assertFalse(productDAO.findById(productId).orElseThrow().isActive());
    }

    @Test
    void recordStockCount_CountBelowStock_StoresCountedStock() throws DataAccessException {
        long productId = productDAO.insert(COLA_DRAFT);
        long countedMilli = 9_000;

        productDAO.recordStockCount(productId, countedMilli, StoreFixture.START);

        assertEquals(countedMilli, productDAO.findById(productId).orElseThrow().stockMilli());
    }

    @Test
    void findAll_SeveralProducts_ReturnsThemByName() throws DataAccessException {
        productDAO.insert(StoreFixture.pieceDraft("Zucaritas", PRICE_CENTS, COST_CENTS));
        productDAO.insert(StoreFixture.pieceDraft("arroz", PRICE_CENTS, COST_CENTS));

        ProductDTO firstProduct = productDAO.findAll().getFirst();

        assertEquals("arroz", firstProduct.name());
    }
}
