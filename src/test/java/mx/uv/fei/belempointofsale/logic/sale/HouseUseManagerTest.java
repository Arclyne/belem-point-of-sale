package mx.uv.fei.belempointofsale.logic.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class HouseUseManagerTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void register_TwoColas_ReturnsTheirCostAndTakesStock() throws DataAccessException, OperationFailedException {
        StoreFixture store = StoreFixture.in(temporaryDirectory);
        ProductDTO cola = store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", 1800, 1350));
        Cart cart = new Cart();
        cart.addPieces(cola, 2);

        long costCents = store.houseUseManager().register(cart);

        assertEquals(2700, costCents);
        assertEquals(-2_000, store.reload(cola).stockMilli());
    }

    @Test
    void register_EmptyCart_ThrowsIllegalArgumentException() throws DataAccessException {
        HouseUseManager houseUseManager = StoreFixture.in(temporaryDirectory).houseUseManager();

        assertThrows(IllegalArgumentException.class, () -> houseUseManager.register(new Cart()));
    }
}
