package mx.uv.fei.belempointofsale.dataaccess.cash;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementKind;
import mx.uv.fei.belempointofsale.dto.CashWithdrawalDraft;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class SqliteCashDAOTest {

    private static final long COUNTED_CENTS = 50_000;
    private static final int ANY_LIMIT = 3;

    @TempDir
    Path temporaryDirectory;
    private CashDAO cashDAO;

    @BeforeEach
    void createCashDAO() throws DataAccessException {
        cashDAO = StoreFixture.in(temporaryDirectory).cashDAO();
    }

    @Test
    void findRecentCounts_NothingCounted_ReturnsEmptyList() throws DataAccessException {
        List<CashCountDTO> counts = cashDAO.findRecentCounts(ANY_LIMIT);

        assertTrue(counts.isEmpty());
    }

    @Test
    void insertCount_FirstCount_IsStoredAsFirst() throws DataAccessException {
        CashCountDTO firstCount = new CashCountDTO(StoreFixture.START, COUNTED_CENTS, COUNTED_CENTS, true);

        cashDAO.insertCount(firstCount);

        assertEquals(firstCount, cashDAO.findRecentCounts(ANY_LIMIT).getFirst());
    }

    @Test
    void insertCount_LaterCount_KeepsExpectedAmount() throws DataAccessException {
        CashCountDTO laterCount = new CashCountDTO(StoreFixture.START, 50_550, COUNTED_CENTS, false);

        cashDAO.insertCount(laterCount);

        assertEquals(laterCount, cashDAO.findRecentCounts(ANY_LIMIT).getFirst());
    }

    @Test
    void findMovementsAfter_WithdrawalAfterMoment_ReturnsIt() throws DataAccessException {
        cashDAO.insertWithdrawal(new CashWithdrawalDraft(20_000, "Compras", StoreFixture.START.plusMinutes(5), 0));

        CashMovementDTO movement = cashDAO.findMovementsAfter(StoreFixture.START).getFirst();

        assertEquals(CashMovementKind.WITHDRAWAL, movement.kind());
        assertEquals("Compras", movement.note());
        assertEquals(20_000, movement.cashCents());
    }

    @Test
    void findMovementsAfter_WithdrawalBeforeMoment_ReturnsNothing() throws DataAccessException {
        cashDAO.insertWithdrawal(new CashWithdrawalDraft(20_000, "", StoreFixture.START.minusMinutes(5), 0));

        List<CashMovementDTO> movements = cashDAO.findMovementsAfter(StoreFixture.START);

        assertTrue(movements.isEmpty());
    }

    @Test
    void findCountsBetween_CountsInsideAndOutside_ReturnsOnlyTheOnesInsideNewestFirst() throws DataAccessException {
        cashDAO.insertCount(new CashCountDTO(StoreFixture.START.minusDays(1), COUNTED_CENTS, COUNTED_CENTS, true));
        cashDAO.insertCount(new CashCountDTO(StoreFixture.START, 50_550, COUNTED_CENTS, false));
        cashDAO.insertCount(new CashCountDTO(StoreFixture.START.plusHours(1), COUNTED_CENTS, 49_000, false));
        cashDAO.insertCount(new CashCountDTO(StoreFixture.START.plusDays(1), 49_000, 49_000, false));

        List<CashCountDTO> counts = cashDAO.findCountsBetween(StoreFixture.START, StoreFixture.START.plusDays(1));

        assertEquals(2, counts.size());
        assertEquals(StoreFixture.START.plusHours(1), counts.getFirst().countedAt());
    }

    @Test
    void findCountBefore_EarlierCounts_ReturnsTheClosestOne() throws DataAccessException {
        cashDAO.insertCount(new CashCountDTO(StoreFixture.START.minusDays(2), COUNTED_CENTS, COUNTED_CENTS, true));
        cashDAO.insertCount(new CashCountDTO(StoreFixture.START.minusDays(1), COUNTED_CENTS, 49_000, false));

        CashCountDTO count = cashDAO.findCountBefore(StoreFixture.START).orElseThrow();

        assertEquals(StoreFixture.START.minusDays(1), count.countedAt());
    }

    @Test
    void findCountBefore_NoEarlierCount_ReturnsEmpty() throws DataAccessException {
        cashDAO.insertCount(new CashCountDTO(StoreFixture.START, COUNTED_CENTS, COUNTED_CENTS, true));

        assertTrue(cashDAO.findCountBefore(StoreFixture.START).isEmpty());
    }

    @Test
    void findMovementsBetween_WithdrawalsAroundTheEnd_ReturnsOnlyThoseUntilTheEnd() throws DataAccessException {
        cashDAO.insertWithdrawal(new CashWithdrawalDraft(20_000, "Compras", StoreFixture.START.plusMinutes(5), 0));
        cashDAO.insertWithdrawal(new CashWithdrawalDraft(5_000, "", StoreFixture.START.plusMinutes(15), 0));

        List<CashMovementDTO> movements =
                cashDAO.findMovementsBetween(StoreFixture.START, StoreFixture.START.plusMinutes(5));

        assertEquals(1, movements.size());
        assertEquals(20_000, movements.getFirst().cashCents());
    }
}
