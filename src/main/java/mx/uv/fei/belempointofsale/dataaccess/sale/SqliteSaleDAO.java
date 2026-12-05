package mx.uv.fei.belempointofsale.dataaccess.sale;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.NamedRows;
import mx.uv.fei.belempointofsale.dataaccess.SqlDateTime;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.ReturnDraft;
import mx.uv.fei.belempointofsale.dto.ReturnLineDraft;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleDraft;
import mx.uv.fei.belempointofsale.dto.SaleLineDTO;
import mx.uv.fei.belempointofsale.dto.SaleLineDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;


public final class SqliteSaleDAO implements SaleDAO {

    private static final String CREDIT_CENTS_COLUMN = "credit_cents";
    private static final String CREDIT_REDUCED_CENTS_COLUMN = "credit_reduced_cents";
    private static final String CUSTOMER_ID_COLUMN = "customer_id";
    private static final String CUSTOMER_NAME_COLUMN = "customer_name";
    private static final String IMAGE_FILE_COLUMN = "image_file";
    private static final String LINE_TOTAL_CENTS_COLUMN = "line_total_cents";
    private static final String PRODUCT_ID_COLUMN = "product_id";
    private static final String PRODUCT_NAME_COLUMN = "product_name";
    private static final String QUANTITY_MILLI_COLUMN = "quantity_milli";
    private static final String RETURNED_MILLI_COLUMN = "returned_milli";
    private static final String SALE_LINE_ID_COLUMN = "sale_line_id";
    private static final String SALE_UNIT_COLUMN = "sale_unit";
    private static final String SOLD_AT_COLUMN = "sold_at";
    private static final String TOTAL_CENTS_COLUMN = "total_cents";
    private static final String UNIT_COST_CENTS_COLUMN = "unit_cost_cents";
    private static final String UNIT_PRICE_CENTS_COLUMN = "unit_price_cents";
    private static final String SQL_INSERT_SALE = """
            INSERT INTO sale (sold_at, total_cents, cash_received_cents, change_cents, credit_cents, customer_id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_INSERT_LINE = """
            INSERT INTO sale_line (sale_id, product_id, quantity_milli, unit_price_cents, unit_cost_cents,
                                   line_total_cents)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_TAKE_STOCK = "UPDATE product SET stock_milli = stock_milli - ? WHERE product_id = ?";
    private static final String SQL_ADD_STOCK = "UPDATE product SET stock_milli = stock_milli + ? WHERE product_id = ?";
    private static final String SQL_CLEAR_OPEN_SALE = "DELETE FROM open_sale_line";
    private static final String SQL_SELECT_SALES = """
            SELECT s.sale_id, s.sold_at, s.total_cents, s.credit_cents, COALESCE(s.customer_id, 0) AS customer_id,
                   COALESCE(c.name, '') AS customer_name,
                   COALESCE((SELECT SUM(r.credit_reduced_cents) FROM sale_return r
                             WHERE r.sale_id = s.sale_id), 0) AS credit_reduced_cents
            FROM sale s
            LEFT JOIN customer c ON c.customer_id = s.customer_id
            """;
    private static final String SQL_SELECT_SALES_BETWEEN =
            SQL_SELECT_SALES + " WHERE s.sold_at >= ? AND s.sold_at < ? ORDER BY s.sold_at DESC, s.sale_id DESC";
    private static final String SQL_SELECT_SALE_BY_ID = SQL_SELECT_SALES + " WHERE s.sale_id = ?";
    private static final String SQL_SELECT_LINES = """
            SELECT l.sale_line_id, l.sale_id, l.product_id, p.name AS product_name, p.sale_unit,
                   COALESCE(p.image_file, '') AS image_file, l.quantity_milli, l.unit_price_cents,
                   l.unit_cost_cents, l.line_total_cents,
                   COALESCE((SELECT SUM(rl.quantity_milli) FROM sale_return_line rl
                             WHERE rl.sale_line_id = l.sale_line_id), 0) AS returned_milli
            FROM sale_line l
            JOIN product p ON p.product_id = l.product_id
            JOIN sale s ON s.sale_id = l.sale_id
            """;
    private static final String SQL_SELECT_LINES_BETWEEN =
            SQL_SELECT_LINES + " WHERE s.sold_at >= ? AND s.sold_at < ? ORDER BY l.sale_line_id";
    private static final String SQL_SELECT_LINES_BY_SALE_ID =
            SQL_SELECT_LINES + " WHERE s.sale_id = ? ORDER BY l.sale_line_id";
    private static final String SQL_INSERT_RETURN = """
            INSERT INTO sale_return (sale_id, returned_at, credit_reduced_cents, cash_refunded_cents)
            VALUES (?, ?, ?, ?)
            """;
    private static final String SQL_INSERT_RETURN_LINE = """
            INSERT INTO sale_return_line (sale_return_id, sale_line_id, quantity_milli, amount_cents)
            VALUES (?, ?, ?, ?)
            """;
    private static final String SQL_SUM_CREDIT_RETURNED_BETWEEN = """
            SELECT COALESCE(SUM(credit_reduced_cents), 0) AS credit_reduced_cents
            FROM sale_return
            WHERE returned_at >= ? AND returned_at < ?
            """;
    private static final String SALE_ID_COLUMN = "sale_id";
    private static final long NO_CENTS = 0;
    private static final String INSERT_FAILED_MESSAGE = "Could not save the sale";
    private static final String READ_FAILED_MESSAGE = "Could not read the sales";
    private static final String RETURN_FAILED_MESSAGE = "Could not save the return of the sale ";

    private final SqlSession session;

    public SqliteSaleDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public long insert(SaleDraft draft) throws DataAccessException {
        return session.write(INSERT_FAILED_MESSAGE, connection -> insertSale(connection, draft));
    }

    @Override
    public Optional<SaleDTO> findById(long saleId) throws DataAccessException {
        List<SaleDTO> sales = session.read(READ_FAILED_MESSAGE, connection -> readSaleById(connection, saleId));
        return sales.stream().findFirst();
    }

    @Override
    public List<SaleDTO> findBetween(LocalDateTime fromInclusive, LocalDateTime toExclusive)
            throws DataAccessException {
        String fromText = SqlDateTime.toText(fromInclusive);
        String toText = SqlDateTime.toText(toExclusive);
        return session.read(READ_FAILED_MESSAGE, connection -> readSalesBetween(connection, fromText, toText));
    }

    @Override
    public void insertReturn(ReturnDraft draft) throws DataAccessException {
        session.write(RETURN_FAILED_MESSAGE + draft.saleId(), connection -> insertSaleReturn(connection, draft));
    }

    @Override
    public long sumCreditReturnedBetween(LocalDateTime fromInclusive, LocalDateTime toExclusive)
            throws DataAccessException {
        String fromText = SqlDateTime.toText(fromInclusive);
        String toText = SqlDateTime.toText(toExclusive);
        return session.read(READ_FAILED_MESSAGE, connection -> readCreditReturned(connection, fromText, toText));
    }

    private long readCreditReturned(Connection connection, String fromText, String toText) throws SQLException {
        return SqlStatement.of(connection, SQL_SUM_CREDIT_RETURNED_BETWEEN)
                .with(fromText)
                .with(toText)
                .first(resultSet -> resultSet.getLong(CREDIT_REDUCED_CENTS_COLUMN))
                .orElse(NO_CENTS);
    }

    private long insertSale(Connection connection, SaleDraft draft) throws SQLException {
        OptionalLong customerId = NamedRows.findOrCreateCustomer(connection, draft.customerName());
        long saleId = SqlStatement.of(connection, SQL_INSERT_SALE)
                .with(SqlDateTime.toText(draft.soldAt()))
                .with(draft.totalCents())
                .with(draft.cashReceivedCents())
                .with(draft.changeCents())
                .with(draft.creditCents())
                .withNullableId(customerId)
                .insert();
        for (SaleLineDraft line : draft.lines()) {
            SqlStatement.of(connection, SQL_INSERT_LINE)
                    .with(saleId)
                    .with(line.productId())
                    .with(line.quantityMilli())
                    .with(line.unitPriceCents())
                    .with(line.unitCostCents())
                    .with(line.lineTotalCents())
                    .insert();
            SqlStatement.of(connection, SQL_TAKE_STOCK).with(line.quantityMilli()).with(line.productId()).update();
        }
        SqlStatement.of(connection, SQL_CLEAR_OPEN_SALE).update();
        return saleId;
    }

    private long insertSaleReturn(Connection connection, ReturnDraft draft) throws SQLException {
        long saleReturnId = SqlStatement.of(connection, SQL_INSERT_RETURN)
                .with(draft.saleId())
                .with(SqlDateTime.toText(draft.returnedAt()))
                .with(draft.creditReducedCents())
                .with(draft.cashRefundedCents())
                .insert();
        for (ReturnLineDraft line : draft.lines()) {
            SqlStatement.of(connection, SQL_INSERT_RETURN_LINE)
                    .with(saleReturnId)
                    .with(line.saleLineId())
                    .with(line.quantityMilli())
                    .with(line.amountCents())
                    .insert();
            SqlStatement.of(connection, SQL_ADD_STOCK).with(line.quantityMilli()).with(line.productId()).update();
        }
        return saleReturnId;
    }

    private List<SaleDTO> readSaleById(Connection connection, long saleId) throws SQLException {
        return readSales(
                SqlStatement.of(connection, SQL_SELECT_SALE_BY_ID).with(saleId),
                SqlStatement.of(connection, SQL_SELECT_LINES_BY_SALE_ID).with(saleId));
    }

    private List<SaleDTO> readSalesBetween(Connection connection, String fromText, String toText)
            throws SQLException {
        return readSales(
                SqlStatement.of(connection, SQL_SELECT_SALES_BETWEEN).with(fromText).with(toText),
                SqlStatement.of(connection, SQL_SELECT_LINES_BETWEEN).with(fromText).with(toText));
    }

    private List<SaleDTO> readSales(SqlStatement salesStatement, SqlStatement linesStatement) throws SQLException {
        Map<Long, List<SaleLineDTO>> linesBySaleId = new HashMap<>();
        for (StoredSaleLine storedLine : linesStatement.list(this::mapStoredLine)) {
            linesBySaleId.computeIfAbsent(storedLine.saleId(), _ -> new ArrayList<>()).add(storedLine.line());
        }
        return salesStatement.list(resultSet -> mapSale(resultSet, linesBySaleId));
    }

    private StoredSaleLine mapStoredLine(ResultSet resultSet) throws SQLException {
        return new StoredSaleLine(resultSet.getLong(SALE_ID_COLUMN), mapLine(resultSet));
    }

    private SaleDTO mapSale(ResultSet resultSet, Map<Long, List<SaleLineDTO>> linesBySaleId) throws SQLException {
        long saleId = resultSet.getLong(SALE_ID_COLUMN);
        return new SaleDTO(
                saleId,
                SqlDateTime.parse(resultSet.getString(SOLD_AT_COLUMN)),
                resultSet.getLong(TOTAL_CENTS_COLUMN),
                resultSet.getLong(CREDIT_CENTS_COLUMN),
                resultSet.getLong(CREDIT_REDUCED_CENTS_COLUMN),
                resultSet.getLong(CUSTOMER_ID_COLUMN),
                resultSet.getString(CUSTOMER_NAME_COLUMN),
                linesBySaleId.getOrDefault(saleId, List.of()));
    }

    private SaleLineDTO mapLine(ResultSet resultSet) throws SQLException {
        return new SaleLineDTO(
                resultSet.getLong(SALE_LINE_ID_COLUMN),
                resultSet.getLong(PRODUCT_ID_COLUMN),
                resultSet.getString(PRODUCT_NAME_COLUMN),
                SaleUnit.valueOf(resultSet.getString(SALE_UNIT_COLUMN)),
                resultSet.getString(IMAGE_FILE_COLUMN),
                resultSet.getLong(QUANTITY_MILLI_COLUMN),
                resultSet.getLong(UNIT_PRICE_CENTS_COLUMN),
                resultSet.getLong(UNIT_COST_CENTS_COLUMN),
                resultSet.getLong(LINE_TOTAL_CENTS_COLUMN),
                resultSet.getLong(RETURNED_MILLI_COLUMN));
    }

    private record StoredSaleLine(long saleId, SaleLineDTO line) {
    }
}
