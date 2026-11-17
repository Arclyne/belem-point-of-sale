package mx.uv.fei.belempointofsale.logic.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.PurchaseLineDraft;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class PurchaseManagerTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void totalCents_PiecesAndKilos_AddsEachLineAtItsCost() {
        List<PurchaseLineDraft> lines =
                List.of(new PurchaseLineDraft(1, 6_000, 1650), new PurchaseLineDraft(2, 2_500, 12_000));

        long totalCents = PurchaseManager.totalCents(lines);

        assertEquals(39_900, totalCents);
    }

    @Test
    void receive_NewSupplierName_SupplierIsListedWithItsProduct() throws DataAccessException, OperationFailedException {
        StoreFixture store = StoreFixture.in(temporaryDirectory);
        ProductDTO gansito = store.addProduct(StoreFixture.pieceDraft("Gansito", 2200, 1650));
        PurchaseManager purchaseManager = store.purchaseManager();

        purchaseManager.receive("Marinela", List.of(new PurchaseLineDraft(gansito.id(), 6_000, 1650)));

        assertEquals(1, purchaseManager.listSuppliers().getFirst().activeProductCount());
    }

    @Test
    void receive_NoLines_ThrowsIllegalArgumentException() throws DataAccessException {
        PurchaseManager purchaseManager = StoreFixture.in(temporaryDirectory).purchaseManager();

        assertThrows(IllegalArgumentException.class, () -> purchaseManager.receive("Marinela", List.of()));
    }
}
