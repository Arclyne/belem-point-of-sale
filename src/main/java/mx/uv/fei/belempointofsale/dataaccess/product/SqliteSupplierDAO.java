package mx.uv.fei.belempointofsale.dataaccess.product;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.SupplierDTO;


public final class SqliteSupplierDAO implements SupplierDAO {

    private static final String ACTIVE_PRODUCT_COUNT_COLUMN = "active_product_count";
    private static final String NAME_COLUMN = "name";
    private static final String SUPPLIER_ID_COLUMN = "supplier_id";
    private static final String SQL_SELECT_ALL = """
            SELECT s.supplier_id, s.name,
                   (SELECT COUNT(*) FROM product p WHERE p.supplier_id = s.supplier_id AND p.is_active = 1)
                       AS active_product_count
            FROM supplier s
            ORDER BY s.normalized_name
            """;
    private static final String READ_FAILED_MESSAGE = "Could not read the suppliers";

    private final SqlSession session;

    public SqliteSupplierDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public List<SupplierDTO> findAll() throws DataAccessException {
        return session.read(
                READ_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_ALL).list(this::mapSupplier));
    }

    private SupplierDTO mapSupplier(ResultSet resultSet) throws SQLException {
        return new SupplierDTO(
                resultSet.getLong(SUPPLIER_ID_COLUMN),
                resultSet.getString(NAME_COLUMN),
                resultSet.getInt(ACTIVE_PRODUCT_COUNT_COLUMN));
    }
}
