package mx.uv.fei.belempointofsale.dataaccess.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.OpenSaleLineDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteOpenSaleDAOTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void replaceLines_TwoLines_AreFoundInTheSameOrder() throws DataAccessException {
        StoreFixture store = StoreFixture.in(temporaryDirectory);
        ProductDTO cheese = store.addProduct(StoreFixture.weighedDraft("Queso Oaxaca", 16_000, 12_500));
        ProductDTO bread = store.addProduct(StoreFixture.pieceDraft("Pan blanco", 5200, 4100));
        List<OpenSaleLineDTO> lines =
                List.of(new OpenSaleLineDTO(cheese.id(), 63, 1000), new OpenSaleLineDTO(bread.id(), 1_000, 0));

        store.openSaleDAO().replaceLines(lines);

        assertEquals(lines, store.openSaleDAO().findLines());
    }

    @Test
    void replaceLines_EmptyList_RemovesPreviousLines() throws DataAccessException {
        StoreFixture store = StoreFixture.in(temporaryDirectory);
        ProductDTO bread = store.addProduct(StoreFixture.pieceDraft("Pan blanco", 5200, 4100));
        store.openSaleDAO().replaceLines(List.of(new OpenSaleLineDTO(bread.id(), 1_000, 0)));

        store.openSaleDAO().replaceLines(List.of());

        assertEquals(List.of(), store.openSaleDAO().findLines());
    }
}
