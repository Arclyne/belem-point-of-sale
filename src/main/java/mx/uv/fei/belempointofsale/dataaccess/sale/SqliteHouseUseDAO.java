package mx.uv.fei.belempointofsale.dataaccess.sale;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqlDateTime;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.HouseUseDraft;
import mx.uv.fei.belempointofsale.dto.HouseUseLineDraft;
import mx.uv.fei.belempointofsale.dto.HouseUseSummaryDTO;


public final class SqliteHouseUseDAO implements HouseUseDAO {

    private static final String COST_CENTS_COLUMN = "cost_cents";
    private static final String USE_COUNT_COLUMN = "use_count";
    private static final String SQL_INSERT_HOUSE_USE = "INSERT INTO house_use (used_at) VALUES (?)";
    private static final String SQL_INSERT_LINE = """
            INSERT INTO house_use_line (house_use_id, product_id, quantity_milli, unit_cost_cents)
            VALUES (?, ?, ?, ?)
            """;
    private static final String SQL_TAKE_STOCK = "UPDATE product SET stock_milli = stock_milli - ? WHERE product_id = ?";
    private static final String SQL_CLEAR_OPEN_SALE = "DELETE FROM open_sale_line";
    private static final String SQL_SUMMARIZE = """
            SELECT COUNT(DISTINCT h.house_use_id) AS use_count,
                   COALESCE(SUM((l.quantity_milli * l.unit_cost_cents + 500) / 1000), 0) AS cost_cents
            FROM house_use h
            JOIN house_use_line l ON l.house_use_id = h.house_use_id
            WHERE h.used_at >= ? AND h.used_at < ?
            """;
    private static final String INSERT_FAILED_MESSAGE = "Could not save the products taken for the house";
    private static final String READ_FAILED_MESSAGE = "Could not read the products taken for the house";

    private final SqlSession session;

    public SqliteHouseUseDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public long insert(HouseUseDraft draft) throws DataAccessException {
        return session.write(INSERT_FAILED_MESSAGE, connection -> insertHouseUse(connection, draft));
    }

    @Override
    public HouseUseSummaryDTO summarizeBetween(LocalDateTime fromInclusive, LocalDateTime toExclusive)
            throws DataAccessException {
        String fromText = SqlDateTime.toText(fromInclusive);
        String toText = SqlDateTime.toText(toExclusive);
        return session.read(READ_FAILED_MESSAGE, connection -> summarize(connection, fromText, toText));
    }

    private HouseUseSummaryDTO summarize(Connection connection, String fromText, String toText) throws SQLException {
        return SqlStatement.of(connection, SQL_SUMMARIZE)
                .with(fromText)
                .with(toText)
                .list(this::mapSummary)
                .getFirst();
    }

    private long insertHouseUse(Connection connection, HouseUseDraft draft) throws SQLException {
        long houseUseId = SqlStatement.of(connection, SQL_INSERT_HOUSE_USE)
                .with(SqlDateTime.toText(draft.usedAt()))
                .insert();
        for (HouseUseLineDraft line : draft.lines()) {
            SqlStatement.of(connection, SQL_INSERT_LINE)
                    .with(houseUseId)
                    .with(line.productId())
                    .with(line.quantityMilli())
                    .with(line.unitCostCents())
                    .insert();
            SqlStatement.of(connection, SQL_TAKE_STOCK).with(line.quantityMilli()).with(line.productId()).update();
        }
        SqlStatement.of(connection, SQL_CLEAR_OPEN_SALE).update();
        return houseUseId;
    }

    private HouseUseSummaryDTO mapSummary(ResultSet resultSet) throws SQLException {
        return new HouseUseSummaryDTO(resultSet.getInt(USE_COUNT_COLUMN), resultSet.getLong(COST_CENTS_COLUMN));
    }
}
