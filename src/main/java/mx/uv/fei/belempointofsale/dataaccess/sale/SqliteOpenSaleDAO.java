package mx.uv.fei.belempointofsale.dataaccess.sale;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.OpenSaleLineDTO;


public final class SqliteOpenSaleDAO implements OpenSaleDAO {

    private static final String FIXED_TOTAL_CENTS_COLUMN = "fixed_total_cents";
    private static final String PRODUCT_ID_COLUMN = "product_id";
    private static final String QUANTITY_MILLI_COLUMN = "quantity_milli";
    private static final String SQL_SELECT_LINES = """
            SELECT product_id, quantity_milli, COALESCE(fixed_total_cents, 0) AS fixed_total_cents
            FROM open_sale_line
            ORDER BY line_position
            """;
    private static final String SQL_DELETE_LINES = "DELETE FROM open_sale_line";
    private static final String SQL_INSERT_LINE = """
            INSERT INTO open_sale_line (product_id, quantity_milli, fixed_total_cents, line_position)
            VALUES (?, ?, ?, ?)
            """;
    private static final long NOT_FIXED = 0;
    private static final String READ_FAILED_MESSAGE = "Could not read the sale in progress";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the sale in progress";

    private final SqlSession session;

    public SqliteOpenSaleDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public List<OpenSaleLineDTO> findLines() throws DataAccessException {
        return session.read(
                READ_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_LINES).list(this::mapLine));
    }

    @Override
    public void replaceLines(List<OpenSaleLineDTO> lines) throws DataAccessException {
        List<OpenSaleLineDTO> linesToStore = List.copyOf(lines);
        session.write(SAVE_FAILED_MESSAGE, connection -> storeLines(connection, linesToStore));
    }

    private int storeLines(Connection connection, List<OpenSaleLineDTO> lines) throws SQLException {
        SqlStatement.of(connection, SQL_DELETE_LINES).update();
        int linePosition = 0;
        for (OpenSaleLineDTO line : lines) {
            SqlStatement.of(connection, SQL_INSERT_LINE)
                    .with(line.productId())
                    .with(line.quantityMilli())
                    .with(line.fixedTotalCents() == NOT_FIXED ? null : line.fixedTotalCents())
                    .with(linePosition)
                    .insert();
            linePosition++;
        }
        return linePosition;
    }

    private OpenSaleLineDTO mapLine(ResultSet resultSet) throws SQLException {
        return new OpenSaleLineDTO(
                resultSet.getLong(PRODUCT_ID_COLUMN),
                resultSet.getLong(QUANTITY_MILLI_COLUMN),
                resultSet.getLong(FIXED_TOTAL_CENTS_COLUMN));
    }
}
