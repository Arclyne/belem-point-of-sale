package mx.uv.fei.belempointofsale.dataaccess.schema;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqliteConnectionProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class InitialSchemaTest {

    private static final String DATABASE_FILE_NAME = "test.db";
    private static final String SQL_INSERT_PRODUCT_WITH_BARCODE = """
            INSERT INTO product (name, normalized_name, barcode, sale_unit, sale_price_cents)
            VALUES ('Coca-Cola 600 ml', 'coca-cola 600 ml', '7501055300075', 'PIECE', 1800)
            """;
    private static final String SQL_INSERT_OTHER_PRODUCT_WITH_SAME_BARCODE = """
            INSERT INTO product (name, normalized_name, barcode, sale_unit, sale_price_cents)
            VALUES ('Pepsi 600 ml', 'pepsi 600 ml', '7501055300075', 'PIECE', 1700)
            """;
    private static final String SQL_INSERT_PRODUCT_WITHOUT_BARCODE = """
            INSERT INTO product (name, normalized_name, sale_unit, sale_price_cents)
            VALUES ('Queso Oaxaca', 'queso oaxaca', 'KILOGRAM', 16000)
            """;
    private static final String SQL_INSERT_OTHER_PRODUCT_WITHOUT_BARCODE = """
            INSERT INTO product (name, normalized_name, sale_unit, sale_price_cents)
            VALUES ('Huevo blanco', 'huevo blanco', 'KILOGRAM', 4800)
            """;
    private static final String SQL_INSERT_PRODUCT_WITH_UNKNOWN_UNIT = """
            INSERT INTO product (name, normalized_name, sale_unit, sale_price_cents)
            VALUES ('Frijol bayo', 'frijol bayo', 'LITER', 3600)
            """;
    private static final String SQL_INSERT_PRODUCT_WITH_NEGATIVE_STOCK = """
            INSERT INTO product (name, normalized_name, sale_unit, sale_price_cents, stock_milli)
            VALUES ('Pan blanco', 'pan blanco', 'PIECE', 5200, -2000)
            """;
    private static final String SQL_INSERT_CREDIT_SALE_WITHOUT_CUSTOMER = """
            INSERT INTO sale (sold_at, total_cents, cash_received_cents, change_cents, credit_cents)
            VALUES ('2026-11-17T10:00:00', 5000, 2000, 0, 3000)
            """;
    private static final String SQL_INSERT_SALE_LINE_FOR_MISSING_SALE = """
            INSERT INTO sale_line
                (sale_id, product_id, quantity_milli, unit_price_cents, unit_cost_cents, line_total_cents)
            VALUES (999, 999, 1000, 1800, 1350, 1800)
            """;

    @TempDir
    Path temporaryDirectory;
    private ConnectionProvider connectionProvider;

    @BeforeEach
    void initializeSchema() throws DataAccessException {
        connectionProvider = new SqliteConnectionProvider(temporaryDirectory.resolve(DATABASE_FILE_NAME));
        new SchemaInitializer(connectionProvider).initialize();
    }

    @Test
    void product_SecondProductWithSameBarcode_IsRejected() throws DataAccessException, SQLException {
        execute(SQL_INSERT_PRODUCT_WITH_BARCODE);

        assertThrows(SQLException.class, () -> execute(SQL_INSERT_OTHER_PRODUCT_WITH_SAME_BARCODE));
    }

    @Test
    void product_TwoProductsWithoutBarcode_AreAccepted() throws DataAccessException, SQLException {
        execute(SQL_INSERT_PRODUCT_WITHOUT_BARCODE);

        assertDoesNotThrow(() -> execute(SQL_INSERT_OTHER_PRODUCT_WITHOUT_BARCODE));
    }

    @Test
    void product_UnknownSaleUnit_IsRejected() {
        String insertStatement = SQL_INSERT_PRODUCT_WITH_UNKNOWN_UNIT;

        assertThrows(SQLException.class, () -> execute(insertStatement));
    }

    @Test
    void product_NegativeStock_IsAccepted() {
        String insertStatement = SQL_INSERT_PRODUCT_WITH_NEGATIVE_STOCK;

        assertDoesNotThrow(() -> execute(insertStatement));
    }

    @Test
    void sale_CreditWithoutCustomer_IsRejected() {
        String insertStatement = SQL_INSERT_CREDIT_SALE_WITHOUT_CUSTOMER;

        assertThrows(SQLException.class, () -> execute(insertStatement));
    }

    @Test
    void saleLine_SaleDoesNotExist_IsRejected() {
        String insertStatement = SQL_INSERT_SALE_LINE_FOR_MISSING_SALE;

        assertThrows(SQLException.class, () -> execute(insertStatement));
    }

    private void execute(String sql) throws DataAccessException, SQLException {
        try (Connection connection = connectionProvider.openConnection();
                Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}
