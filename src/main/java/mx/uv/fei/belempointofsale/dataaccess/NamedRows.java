package mx.uv.fei.belempointofsale.dataaccess;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.OptionalLong;


public final class NamedRows {

    private static final String SQL_SELECT_CATEGORY_ID = "SELECT category_id FROM category WHERE normalized_name = ?";
    private static final String SQL_INSERT_CATEGORY = "INSERT INTO category (name, normalized_name) VALUES (?, ?)";
    private static final String SQL_SELECT_SUPPLIER_ID = "SELECT supplier_id FROM supplier WHERE normalized_name = ?";
    private static final String SQL_INSERT_SUPPLIER = "INSERT INTO supplier (name, normalized_name) VALUES (?, ?)";
    private static final String SQL_SELECT_CUSTOMER_ID = "SELECT customer_id FROM customer WHERE normalized_name = ?";
    private static final String SQL_INSERT_CUSTOMER = "INSERT INTO customer (name, normalized_name) VALUES (?, ?)";
    private static final NamedTable CATEGORY = new NamedTable(SQL_SELECT_CATEGORY_ID, SQL_INSERT_CATEGORY);
    private static final NamedTable SUPPLIER = new NamedTable(SQL_SELECT_SUPPLIER_ID, SQL_INSERT_SUPPLIER);
    private static final NamedTable CUSTOMER = new NamedTable(SQL_SELECT_CUSTOMER_ID, SQL_INSERT_CUSTOMER);
    private static final int ID_COLUMN = 1;

    private NamedRows() {
    }

    public static OptionalLong findOrCreateCategory(Connection connection, String name) throws SQLException {
        return findOrCreate(connection, CATEGORY, name);
    }

    public static OptionalLong findOrCreateSupplier(Connection connection, String name) throws SQLException {
        return findOrCreate(connection, SUPPLIER, name);
    }

    public static OptionalLong findOrCreateCustomer(Connection connection, String name) throws SQLException {
        return findOrCreate(connection, CUSTOMER, name);
    }

    private static OptionalLong findOrCreate(Connection connection, NamedTable table, String name)
            throws SQLException {
        OptionalLong rowId = OptionalLong.empty();
        String cleanName = NameNormalizer.clean(name);
        if (!cleanName.isEmpty()) {
            String normalizedName = NameNormalizer.normalize(name);
            Optional<Long> existingId = SqlStatement.of(connection, table.selectSql())
                    .with(normalizedName)
                    .first(NamedRows::readId);
            rowId = OptionalLong.of(existingId.isPresent()
                    ? existingId.get()
                    : SqlStatement.of(connection, table.insertSql()).with(cleanName).with(normalizedName).insert());
        }
        return rowId;
    }

    private static long readId(ResultSet resultSet) throws SQLException {
        return resultSet.getLong(ID_COLUMN);
    }

    private record NamedTable(String selectSql, String insertSql) {
    }
}
