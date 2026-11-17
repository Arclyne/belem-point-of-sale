package mx.uv.fei.belempointofsale.dataaccess.product;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.OptionalLong;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.NamedRows;
import mx.uv.fei.belempointofsale.dataaccess.SqlDateTime;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.PurchaseDraft;
import mx.uv.fei.belempointofsale.dto.PurchaseLineDraft;


public final class SqlitePurchaseDAO implements PurchaseDAO {

    private static final String SQL_INSERT_PURCHASE = "INSERT INTO purchase (purchased_at, supplier_id) VALUES (?, ?)";
    private static final String SQL_INSERT_LINE = """
            INSERT INTO purchase_line (purchase_id, product_id, quantity_milli, unit_cost_cents)
            VALUES (?, ?, ?, ?)
            """;
    private static final String SQL_ADD_STOCK = "UPDATE product SET stock_milli = stock_milli + ? WHERE product_id = ?";
    private static final String SQL_UPDATE_COST = "UPDATE product SET cost_cents = ? WHERE product_id = ?";
    private static final String SQL_ASSIGN_SUPPLIER =
            "UPDATE product SET supplier_id = ? WHERE product_id = ? AND supplier_id IS NULL";
    private static final String INSERT_FAILED_MESSAGE = "Could not save the received purchase";

    private final SqlSession session;

    public SqlitePurchaseDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public long insert(PurchaseDraft draft) throws DataAccessException {
        return session.write(INSERT_FAILED_MESSAGE, connection -> insertPurchase(connection, draft));
    }

    private long insertPurchase(Connection connection, PurchaseDraft draft) throws SQLException {
        OptionalLong supplierId = NamedRows.findOrCreateSupplier(connection, draft.supplierName());
        long purchaseId = SqlStatement.of(connection, SQL_INSERT_PURCHASE)
                .with(SqlDateTime.toText(draft.purchasedAt()))
                .withNullableId(supplierId)
                .insert();
        for (PurchaseLineDraft line : draft.lines()) {
            insertLine(connection, purchaseId, line);
            if (supplierId.isPresent()) {
                SqlStatement.of(connection, SQL_ASSIGN_SUPPLIER)
                        .with(supplierId.getAsLong())
                        .with(line.productId())
                        .update();
            }
        }
        return purchaseId;
    }

    private void insertLine(Connection connection, long purchaseId, PurchaseLineDraft line) throws SQLException {
        SqlStatement.of(connection, SQL_INSERT_LINE)
                .with(purchaseId)
                .with(line.productId())
                .with(line.quantityMilli())
                .with(line.unitCostCents())
                .insert();
        SqlStatement.of(connection, SQL_ADD_STOCK).with(line.quantityMilli()).with(line.productId()).update();
        if (line.unitCostCents() > 0) {
            SqlStatement.of(connection, SQL_UPDATE_COST).with(line.unitCostCents()).with(line.productId()).update();
        }
    }
}
