package mx.uv.fei.belempointofsale.dataaccess.cash;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqlDateTime;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementKind;
import mx.uv.fei.belempointofsale.dto.CashWithdrawalDraft;


public final class SqliteCashDAO implements CashDAO {

    private static final String CASH_CENTS_COLUMN = "cash_cents";
    private static final String COUNTED_AT_COLUMN = "counted_at";
    private static final String COUNTED_CASH_CENTS_COLUMN = "counted_cash_cents";
    private static final String CUSTOMER_NAME_COLUMN = "customer_name";
    private static final String EXPECTED_CENTS_COLUMN = "expected_cents";
    private static final String IS_FIRST_COLUMN = "is_first";
    private static final String KIND_COLUMN = "kind";
    private static final String NOTE_COLUMN = "note";
    private static final String OCCURRED_AT_COLUMN = "occurred_at";
    private static final String RELATED_CENTS_COLUMN = "related_cents";
    private static final String SQL_SELECT_RECENT_COUNTS = """
            SELECT counted_at, COALESCE(expected_cash_cents, counted_cash_cents) AS expected_cents,
                   counted_cash_cents, expected_cash_cents IS NULL AS is_first
            FROM cash_count
            ORDER BY cash_count_id DESC
            LIMIT ?
            """;
    private static final String SQL_SELECT_COUNTS_BETWEEN = """
            SELECT counted_at, COALESCE(expected_cash_cents, counted_cash_cents) AS expected_cents,
                   counted_cash_cents, expected_cash_cents IS NULL AS is_first
            FROM cash_count
            WHERE counted_at >= ? AND counted_at < ?
            ORDER BY cash_count_id DESC
            """;
    private static final String SQL_SELECT_COUNT_BEFORE = """
            SELECT counted_at, COALESCE(expected_cash_cents, counted_cash_cents) AS expected_cents,
                   counted_cash_cents, expected_cash_cents IS NULL AS is_first
            FROM cash_count
            WHERE counted_at < ?
            ORDER BY cash_count_id DESC
            LIMIT 1
            """;
    private static final String SQL_INSERT_COUNT =
            "INSERT INTO cash_count (counted_at, expected_cash_cents, counted_cash_cents) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_WITHDRAWAL =
            "INSERT INTO cash_withdrawal (withdrawn_at, amount_cents, note, purchase_id) VALUES (?, ?, ?, ?)";
    private static final String SQL_SELECT_MOVEMENTS = """
            SELECT 'SALE' AS kind, s.sold_at AS occurred_at, s.total_cents - s.credit_cents AS cash_cents,
                   COALESCE(c.name, '') AS customer_name, '' AS note, s.credit_cents AS related_cents,
                   s.sale_id AS sort_id
            FROM sale s
            LEFT JOIN customer c ON c.customer_id = s.customer_id
            WHERE s.sold_at > ? AND s.sold_at <= ?
            UNION ALL
            SELECT 'PAYMENT', p.paid_at, p.amount_cents, c.name, '', 0, p.customer_payment_id
            FROM customer_payment p
            JOIN customer c ON c.customer_id = p.customer_id
            WHERE p.paid_at > ? AND p.paid_at <= ?
            UNION ALL
            SELECT 'RETURN', r.returned_at, r.cash_refunded_cents, COALESCE(c.name, ''), '',
                   r.credit_reduced_cents, r.sale_return_id
            FROM sale_return r
            JOIN sale s ON s.sale_id = r.sale_id
            LEFT JOIN customer c ON c.customer_id = s.customer_id
            WHERE r.returned_at > ? AND r.returned_at <= ?
            UNION ALL
            SELECT 'WITHDRAWAL', w.withdrawn_at, w.amount_cents, '', COALESCE(w.note, ''), 0, w.cash_withdrawal_id
            FROM cash_withdrawal w
            WHERE w.withdrawn_at > ? AND w.withdrawn_at <= ?
            ORDER BY occurred_at DESC, sort_id DESC
            """;
    private static final long NO_PURCHASE = 0;
    private static final LocalDateTime OPEN_END = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
    private static final String READ_COUNTS_FAILED_MESSAGE = "Could not read the cash counts";
    private static final String INSERT_COUNT_FAILED_MESSAGE = "Could not save the cash count";
    private static final String INSERT_WITHDRAWAL_FAILED_MESSAGE = "Could not save the cash withdrawal";
    private static final String READ_MOVEMENTS_FAILED_MESSAGE = "Could not read the cash movements";

    private final SqlSession session;

    public SqliteCashDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public List<CashCountDTO> findRecentCounts(int limit) throws DataAccessException {
        return session.read(
                READ_COUNTS_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_RECENT_COUNTS).with(limit).list(this::mapCount));
    }

    @Override
    public void insertCount(CashCountDTO count) throws DataAccessException {
        session.write(INSERT_COUNT_FAILED_MESSAGE, connection -> insertCashCount(connection, count));
    }

    @Override
    public void insertWithdrawal(CashWithdrawalDraft draft) throws DataAccessException {
        session.write(INSERT_WITHDRAWAL_FAILED_MESSAGE, connection -> insertCashWithdrawal(connection, draft));
    }

    @Override
    public List<CashMovementDTO> findMovementsAfter(LocalDateTime moment) throws DataAccessException {
        return findMovementsBetween(moment, OPEN_END);
    }

    @Override
    public List<CashCountDTO> findCountsBetween(LocalDateTime startInclusive, LocalDateTime endExclusive)
            throws DataAccessException {
        return session.read(
                READ_COUNTS_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_COUNTS_BETWEEN)
                        .with(SqlDateTime.toText(startInclusive))
                        .with(SqlDateTime.toText(endExclusive))
                        .list(this::mapCount));
    }

    @Override
    public Optional<CashCountDTO> findCountBefore(LocalDateTime moment) throws DataAccessException {
        return session.read(
                READ_COUNTS_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_COUNT_BEFORE)
                        .with(SqlDateTime.toText(moment))
                        .first(this::mapCount));
    }

    @Override
    public List<CashMovementDTO> findMovementsBetween(LocalDateTime afterMoment, LocalDateTime untilMoment)
            throws DataAccessException {
        String afterText = SqlDateTime.toText(afterMoment);
        String untilText = SqlDateTime.toText(untilMoment);
        return session.read(
                READ_MOVEMENTS_FAILED_MESSAGE, connection -> selectMovements(connection, afterText, untilText));
    }

    private long insertCashCount(Connection connection, CashCountDTO count) throws SQLException {
        return SqlStatement.of(connection, SQL_INSERT_COUNT)
                .with(SqlDateTime.toText(count.countedAt()))
                .with(count.isFirst() ? null : count.expectedCents())
                .with(count.countedCents())
                .insert();
    }

    private long insertCashWithdrawal(Connection connection, CashWithdrawalDraft draft) throws SQLException {
        return SqlStatement.of(connection, SQL_INSERT_WITHDRAWAL)
                .with(SqlDateTime.toText(draft.withdrawnAt()))
                .with(draft.amountCents())
                .withNullableText(draft.note())
                .with(draft.purchaseId() == NO_PURCHASE ? null : draft.purchaseId())
                .insert();
    }

    private List<CashMovementDTO> selectMovements(Connection connection, String afterText, String untilText)
            throws SQLException {
        return SqlStatement.of(connection, SQL_SELECT_MOVEMENTS)
                .with(afterText)
                .with(untilText)
                .with(afterText)
                .with(untilText)
                .with(afterText)
                .with(untilText)
                .with(afterText)
                .with(untilText)
                .list(this::mapMovement);
    }

    private CashCountDTO mapCount(ResultSet resultSet) throws SQLException {
        return new CashCountDTO(
                SqlDateTime.parse(resultSet.getString(COUNTED_AT_COLUMN)),
                resultSet.getLong(EXPECTED_CENTS_COLUMN),
                resultSet.getLong(COUNTED_CASH_CENTS_COLUMN),
                resultSet.getBoolean(IS_FIRST_COLUMN));
    }

    private CashMovementDTO mapMovement(ResultSet resultSet) throws SQLException {
        return new CashMovementDTO(
                CashMovementKind.valueOf(resultSet.getString(KIND_COLUMN)),
                SqlDateTime.parse(resultSet.getString(OCCURRED_AT_COLUMN)),
                resultSet.getLong(CASH_CENTS_COLUMN),
                resultSet.getString(CUSTOMER_NAME_COLUMN),
                resultSet.getString(NOTE_COLUMN),
                resultSet.getLong(RELATED_CENTS_COLUMN));
    }
}
