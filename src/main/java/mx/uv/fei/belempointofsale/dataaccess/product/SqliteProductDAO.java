package mx.uv.fei.belempointofsale.dataaccess.product;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dataaccess.NamedRows;
import mx.uv.fei.belempointofsale.dataaccess.SqlDateTime;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;


public final class SqliteProductDAO implements ProductDAO {

    private static final String BARCODE_COLUMN = "barcode";
    private static final String CATEGORY_NAME_COLUMN = "category_name";
    private static final String COST_CENTS_COLUMN = "cost_cents";
    private static final String IMAGE_FILE_COLUMN = "image_file";
    private static final String IS_ACTIVE_COLUMN = "is_active";
    private static final String MINIMUM_STOCK_MILLI_COLUMN = "minimum_stock_milli";
    private static final String NAME_COLUMN = "name";
    private static final String PRODUCT_ID_COLUMN = "product_id";
    private static final String SALE_PRICE_CENTS_COLUMN = "sale_price_cents";
    private static final String SALE_UNIT_COLUMN = "sale_unit";
    private static final String SUPPLIER_NAME_COLUMN = "supplier_name";
    private static final String SQL_SELECT_PRODUCTS = """
            SELECT p.product_id, p.name, COALESCE(p.barcode, '') AS barcode, p.sale_unit, p.sale_price_cents,
                   p.cost_cents, p.stock_milli, p.minimum_stock_milli, COALESCE(c.name, '') AS category_name,
                   COALESCE(s.name, '') AS supplier_name, COALESCE(p.image_file, '') AS image_file, p.is_active
            FROM product p
            LEFT JOIN category c ON c.category_id = p.category_id
            LEFT JOIN supplier s ON s.supplier_id = p.supplier_id
            """;
    private static final String SQL_SELECT_ALL = SQL_SELECT_PRODUCTS + " ORDER BY p.normalized_name";
    private static final String SQL_SELECT_BY_ID = SQL_SELECT_PRODUCTS + " WHERE p.product_id = ?";
    private static final String SQL_INSERT = """
            INSERT INTO product (name, normalized_name, barcode, category_id, supplier_id, sale_unit,
                                 sale_price_cents, cost_cents, stock_milli, minimum_stock_milli, image_file)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_UPDATE = """
            UPDATE product
            SET name = ?, normalized_name = ?, barcode = ?, category_id = ?, supplier_id = ?, sale_unit = ?,
                sale_price_cents = ?, cost_cents = ?, minimum_stock_milli = ?, image_file = ?
            WHERE product_id = ?
            """;
    private static final String SQL_UPDATE_ACTIVE = "UPDATE product SET is_active = ? WHERE product_id = ?";
    private static final String SQL_SELECT_STOCK = "SELECT stock_milli FROM product WHERE product_id = ?";
    private static final String SQL_UPDATE_STOCK = "UPDATE product SET stock_milli = ? WHERE product_id = ?";
    private static final String SQL_INSERT_ADJUSTMENT =
            "INSERT INTO stock_adjustment (product_id, adjusted_at, quantity_delta_milli) VALUES (?, ?, ?)";
    private static final String STOCK_COLUMN = "stock_milli";
    private static final int ACTIVE_FLAG = 1;
    private static final int INACTIVE_FLAG = 0;
    private static final String READ_FAILED_MESSAGE = "Could not read the products";
    private static final String INSERT_FAILED_MESSAGE = "Could not save the new product";
    private static final String INSERT_ALL_FAILED_MESSAGE = "Could not save the imported products";
    private static final String UPDATE_FAILED_MESSAGE = "Could not update the product ";
    private static final String STOCK_COUNT_FAILED_MESSAGE = "Could not record the stock count of the product ";

    private final SqlSession session;

    public SqliteProductDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public List<ProductDTO> findAll() throws DataAccessException {
        return session.read(
                READ_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_ALL).list(this::mapProduct));
    }

    @Override
    public Optional<ProductDTO> findById(long productId) throws DataAccessException {
        return session.read(
                READ_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_BY_ID).with(productId).first(this::mapProduct));
    }

    @Override
    public long insert(ProductDraft draft) throws DataAccessException {
        return session.write(INSERT_FAILED_MESSAGE, connection -> insertProduct(connection, draft));
    }

    @Override
    public List<Long> insertAll(List<ProductDraft> drafts) throws DataAccessException {
        return session.write(INSERT_ALL_FAILED_MESSAGE, connection -> insertProducts(connection, drafts));
    }

    @Override
    public void update(long productId, ProductDraft draft) throws DataAccessException {
        session.write(UPDATE_FAILED_MESSAGE + productId, connection -> updateProduct(connection, productId, draft));
    }

    @Override
    public void setActive(long productId, boolean isActive) throws DataAccessException {
        int activeFlag = isActive ? ACTIVE_FLAG : INACTIVE_FLAG;
        session.write(
                UPDATE_FAILED_MESSAGE + productId,
                connection -> SqlStatement.of(connection, SQL_UPDATE_ACTIVE).with(activeFlag).with(productId).update());
    }

    @Override
    public void recordStockCount(long productId, long countedMilli, LocalDateTime countedAt)
            throws DataAccessException {
        StockCount stockCount = new StockCount(productId, countedMilli, countedAt);
        session.write(
                STOCK_COUNT_FAILED_MESSAGE + productId,
                connection -> applyStockCount(connection, stockCount));
    }

    private List<Long> insertProducts(Connection connection, List<ProductDraft> drafts) throws SQLException {
        List<Long> productIds = new ArrayList<>();
        for (ProductDraft draft : drafts) {
            productIds.add(insertProduct(connection, draft));
        }
        return productIds;
    }

    private long insertProduct(Connection connection, ProductDraft draft) throws SQLException {
        OptionalLong categoryId = NamedRows.findOrCreateCategory(connection, draft.categoryName());
        OptionalLong supplierId = NamedRows.findOrCreateSupplier(connection, draft.supplierName());
        return SqlStatement.of(connection, SQL_INSERT)
                .with(NameNormalizer.clean(draft.name()))
                .with(NameNormalizer.normalize(draft.name()))
                .withNullableText(draft.barcode())
                .withNullableId(categoryId)
                .withNullableId(supplierId)
                .with(draft.saleUnit().name())
                .with(draft.salePriceCents())
                .with(draft.costCents())
                .with(draft.initialStockMilli())
                .with(draft.minimumStockMilli())
                .withNullableText(draft.imageFile())
                .insert();
    }

    private int updateProduct(Connection connection, long productId, ProductDraft draft) throws SQLException {
        OptionalLong categoryId = NamedRows.findOrCreateCategory(connection, draft.categoryName());
        OptionalLong supplierId = NamedRows.findOrCreateSupplier(connection, draft.supplierName());
        return SqlStatement.of(connection, SQL_UPDATE)
                .with(NameNormalizer.clean(draft.name()))
                .with(NameNormalizer.normalize(draft.name()))
                .withNullableText(draft.barcode())
                .withNullableId(categoryId)
                .withNullableId(supplierId)
                .with(draft.saleUnit().name())
                .with(draft.salePriceCents())
                .with(draft.costCents())
                .with(draft.minimumStockMilli())
                .withNullableText(draft.imageFile())
                .with(productId)
                .update();
    }

    private int applyStockCount(Connection connection, StockCount stockCount) throws SQLException {
        long currentMilli = SqlStatement.of(connection, SQL_SELECT_STOCK)
                .with(stockCount.productId())
                .list(resultSet -> resultSet.getLong(STOCK_COLUMN))
                .getFirst();
        long deltaMilli = stockCount.countedMilli() - currentMilli;
        if (deltaMilli != 0) {
            SqlStatement.of(connection, SQL_INSERT_ADJUSTMENT)
                    .with(stockCount.productId())
                    .with(SqlDateTime.toText(stockCount.countedAt()))
                    .with(deltaMilli)
                    .insert();
        }
        return SqlStatement.of(connection, SQL_UPDATE_STOCK)
                .with(stockCount.countedMilli())
                .with(stockCount.productId())
                .update();
    }

    private ProductDTO mapProduct(ResultSet resultSet) throws SQLException {
        return new ProductDTO(
                resultSet.getLong(PRODUCT_ID_COLUMN),
                resultSet.getString(NAME_COLUMN),
                resultSet.getString(BARCODE_COLUMN),
                SaleUnit.valueOf(resultSet.getString(SALE_UNIT_COLUMN)),
                resultSet.getLong(SALE_PRICE_CENTS_COLUMN),
                resultSet.getLong(COST_CENTS_COLUMN),
                resultSet.getLong(STOCK_COLUMN),
                resultSet.getLong(MINIMUM_STOCK_MILLI_COLUMN),
                resultSet.getString(CATEGORY_NAME_COLUMN),
                resultSet.getString(SUPPLIER_NAME_COLUMN),
                resultSet.getString(IMAGE_FILE_COLUMN),
                resultSet.getInt(IS_ACTIVE_COLUMN) == ACTIVE_FLAG);
    }

    private record StockCount(long productId, long countedMilli, LocalDateTime countedAt) {
    }
}
