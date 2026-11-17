package mx.uv.fei.belempointofsale.logic.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.time.Clock;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.image.FileProductImageStore;
import mx.uv.fei.belempointofsale.dataaccess.product.SqliteProductDAO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.FailingConnectionProvider;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class ProductManagerTest {

    private static final long PRICE_CENTS = 5200;
    private static final long COST_CENTS = 4100;

    @TempDir
    Path temporaryDirectory;
    private ProductManager productManager;

    @BeforeEach
    void createProductManager() throws DataAccessException {
        productManager = StoreFixture.in(temporaryDirectory).productManager();
    }

    @Test
    void create_ValidDraft_ProductAppearsInTheList() throws InvalidProductException, OperationFailedException {
        productManager.create(StoreFixture.pieceDraft("Pan blanco", PRICE_CENTS, COST_CENTS));

        ProductDTO listedProduct = productManager.listProducts().getFirst();

        assertEquals("Pan blanco", listedProduct.name());
    }

    @Test
    void create_NameAlreadyUsed_ThrowsInvalidProductException()
            throws InvalidProductException, OperationFailedException {
        productManager.create(StoreFixture.pieceDraft("Pan blanco", PRICE_CENTS, COST_CENTS));

        InvalidProductException exception = assertThrows(
                InvalidProductException.class,
                () -> productManager.create(StoreFixture.pieceDraft("pan blanco", PRICE_CENTS, COST_CENTS)));

        assertEquals(ProductIssueKind.NAME_TAKEN, exception.issues().getFirst().kind());
    }

    @Test
    void update_NameOfAnotherProduct_ThrowsInvalidProductException()
            throws InvalidProductException, OperationFailedException {
        productManager.create(StoreFixture.pieceDraft("Pan blanco", PRICE_CENTS, COST_CENTS));
        long tortillaId = productManager.create(StoreFixture.pieceDraft("Tortillas", PRICE_CENTS, COST_CENTS));

        assertThrows(
                InvalidProductException.class,
                () -> productManager.update(tortillaId, StoreFixture.pieceDraft("Pan blanco", PRICE_CENTS, COST_CENTS)));
    }

    @Test
    void recordStockCount_CountedPieces_BecomeTheStock() throws InvalidProductException, OperationFailedException {
        long productId = productManager.create(StoreFixture.pieceDraft("Pan blanco", PRICE_CENTS, COST_CENTS));
        long countedMilli = 4_000;

        productManager.recordStockCount(productId, countedMilli);

        assertEquals(countedMilli, productManager.listProducts().getFirst().stockMilli());
    }

    @Test
    void listProducts_DatabaseUnavailable_ThrowsOperationFailedException() {
        ProductManager brokenManager = new ProductManager(
                new SqliteProductDAO(new FailingConnectionProvider()),
                new FileProductImageStore(temporaryDirectory),
                Clock.systemDefaultZone());

        assertThrows(OperationFailedException.class, brokenManager::listProducts);
    }
}
