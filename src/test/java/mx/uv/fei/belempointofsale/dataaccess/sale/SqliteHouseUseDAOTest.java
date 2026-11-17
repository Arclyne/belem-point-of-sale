package mx.uv.fei.belempointofsale.dataaccess.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.HouseUseDraft;
import mx.uv.fei.belempointofsale.dto.HouseUseLineDraft;
import mx.uv.fei.belempointofsale.dto.HouseUseSummaryDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteHouseUseDAOTest {

    private static final long COST_CENTS = 12_500;
    private static final long TAKEN_MILLI = 250;
    private static final long EXPECTED_COST_CENTS = 3125;

    @TempDir
    Path temporaryDirectory;

    @Test
    void insert_WeighedProduct_TakesStockAndCountsItsCost() throws DataAccessException {
        StoreFixture store = StoreFixture.in(temporaryDirectory);
        ProductDTO cheese = store.addProduct(StoreFixture.weighedDraft("Queso Oaxaca", 16_000, COST_CENTS));
        LocalDateTime dayStart = StoreFixture.START.toLocalDate().atStartOfDay();

        store.houseUseDAO().insert(new HouseUseDraft(
                StoreFixture.START, List.of(new HouseUseLineDraft(cheese.id(), TAKEN_MILLI, COST_CENTS))));

        HouseUseSummaryDTO summary = store.houseUseDAO().summarizeBetween(dayStart, dayStart.plusDays(1));
        assertEquals(-TAKEN_MILLI, store.reload(cheese).stockMilli());
        assertEquals(1, summary.useCount());
        assertEquals(EXPECTED_COST_CENTS, summary.costCents());
    }

    @Test
    void summarizeBetween_NothingTaken_ReturnsZeros() throws DataAccessException {
        StoreFixture store = StoreFixture.in(temporaryDirectory);
        LocalDateTime dayStart = StoreFixture.START.toLocalDate().atStartOfDay();

        HouseUseSummaryDTO summary = store.houseUseDAO().summarizeBetween(dayStart, dayStart.plusDays(1));

        assertEquals(new HouseUseSummaryDTO(0, 0), summary);
    }
}
