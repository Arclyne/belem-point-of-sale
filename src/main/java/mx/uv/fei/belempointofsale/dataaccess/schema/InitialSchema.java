package mx.uv.fei.belempointofsale.dataaccess.schema;

import java.util.List;


final class InitialSchema {

    private static final int VERSION = 1;
    private static final String SQL_CREATE_CATEGORY_TABLE = """
            CREATE TABLE category (
                category_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                normalized_name TEXT NOT NULL UNIQUE
            )
            """;
    private static final String SQL_CREATE_SUPPLIER_TABLE = """
            CREATE TABLE supplier (
                supplier_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                normalized_name TEXT NOT NULL UNIQUE
            )
            """;
    private static final String SQL_CREATE_PRODUCT_TABLE = """
            CREATE TABLE product (
                product_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                normalized_name TEXT NOT NULL UNIQUE,
                barcode TEXT UNIQUE,
                category_id INTEGER REFERENCES category (category_id),
                supplier_id INTEGER REFERENCES supplier (supplier_id),
                sale_unit TEXT NOT NULL CHECK (sale_unit IN ('PIECE', 'KILOGRAM')),
                sale_price_cents INTEGER NOT NULL CHECK (sale_price_cents > 0),
                cost_cents INTEGER NOT NULL DEFAULT 0 CHECK (cost_cents >= 0),
                stock_milli INTEGER NOT NULL DEFAULT 0,
                minimum_stock_milli INTEGER NOT NULL DEFAULT 0 CHECK (minimum_stock_milli >= 0),
                image_file TEXT,
                is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1))
            )
            """;
    private static final String SQL_CREATE_CUSTOMER_TABLE = """
            CREATE TABLE customer (
                customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                normalized_name TEXT NOT NULL UNIQUE
            )
            """;
    private static final String SQL_CREATE_SALE_TABLE = """
            CREATE TABLE sale (
                sale_id INTEGER PRIMARY KEY AUTOINCREMENT,
                sold_at TEXT NOT NULL,
                total_cents INTEGER NOT NULL CHECK (total_cents >= 0),
                cash_received_cents INTEGER NOT NULL CHECK (cash_received_cents >= 0),
                change_cents INTEGER NOT NULL CHECK (change_cents >= 0),
                credit_cents INTEGER NOT NULL CHECK (credit_cents >= 0),
                customer_id INTEGER REFERENCES customer (customer_id),
                CHECK (credit_cents = 0 OR customer_id IS NOT NULL)
            )
            """;
    private static final String SQL_CREATE_SALE_LINE_TABLE = """
            CREATE TABLE sale_line (
                sale_line_id INTEGER PRIMARY KEY AUTOINCREMENT,
                sale_id INTEGER NOT NULL REFERENCES sale (sale_id),
                product_id INTEGER NOT NULL REFERENCES product (product_id),
                quantity_milli INTEGER NOT NULL CHECK (quantity_milli > 0),
                unit_price_cents INTEGER NOT NULL CHECK (unit_price_cents >= 0),
                unit_cost_cents INTEGER NOT NULL CHECK (unit_cost_cents >= 0),
                line_total_cents INTEGER NOT NULL CHECK (line_total_cents >= 0)
            )
            """;
    private static final String SQL_CREATE_SALE_RETURN_TABLE = """
            CREATE TABLE sale_return (
                sale_return_id INTEGER PRIMARY KEY AUTOINCREMENT,
                sale_id INTEGER NOT NULL REFERENCES sale (sale_id),
                returned_at TEXT NOT NULL,
                credit_reduced_cents INTEGER NOT NULL CHECK (credit_reduced_cents >= 0),
                cash_refunded_cents INTEGER NOT NULL CHECK (cash_refunded_cents >= 0)
            )
            """;
    private static final String SQL_CREATE_SALE_RETURN_LINE_TABLE = """
            CREATE TABLE sale_return_line (
                sale_return_line_id INTEGER PRIMARY KEY AUTOINCREMENT,
                sale_return_id INTEGER NOT NULL REFERENCES sale_return (sale_return_id),
                sale_line_id INTEGER NOT NULL REFERENCES sale_line (sale_line_id),
                quantity_milli INTEGER NOT NULL CHECK (quantity_milli > 0),
                amount_cents INTEGER NOT NULL CHECK (amount_cents >= 0)
            )
            """;
    private static final String SQL_CREATE_CUSTOMER_PAYMENT_TABLE = """
            CREATE TABLE customer_payment (
                customer_payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER NOT NULL REFERENCES customer (customer_id),
                paid_at TEXT NOT NULL,
                amount_cents INTEGER NOT NULL CHECK (amount_cents > 0)
            )
            """;
    private static final String SQL_CREATE_PURCHASE_TABLE = """
            CREATE TABLE purchase (
                purchase_id INTEGER PRIMARY KEY AUTOINCREMENT,
                purchased_at TEXT NOT NULL,
                supplier_id INTEGER REFERENCES supplier (supplier_id)
            )
            """;
    private static final String SQL_CREATE_PURCHASE_LINE_TABLE = """
            CREATE TABLE purchase_line (
                purchase_line_id INTEGER PRIMARY KEY AUTOINCREMENT,
                purchase_id INTEGER NOT NULL REFERENCES purchase (purchase_id),
                product_id INTEGER NOT NULL REFERENCES product (product_id),
                quantity_milli INTEGER NOT NULL CHECK (quantity_milli > 0),
                unit_cost_cents INTEGER NOT NULL CHECK (unit_cost_cents >= 0)
            )
            """;
    private static final String SQL_CREATE_STOCK_ADJUSTMENT_TABLE = """
            CREATE TABLE stock_adjustment (
                stock_adjustment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL REFERENCES product (product_id),
                adjusted_at TEXT NOT NULL,
                quantity_delta_milli INTEGER NOT NULL
            )
            """;
    private static final String SQL_CREATE_CASH_COUNT_TABLE = """
            CREATE TABLE cash_count (
                cash_count_id INTEGER PRIMARY KEY AUTOINCREMENT,
                counted_at TEXT NOT NULL,
                expected_cash_cents INTEGER,
                counted_cash_cents INTEGER NOT NULL CHECK (counted_cash_cents >= 0)
            )
            """;
    private static final String SQL_CREATE_CASH_WITHDRAWAL_TABLE = """
            CREATE TABLE cash_withdrawal (
                cash_withdrawal_id INTEGER PRIMARY KEY AUTOINCREMENT,
                withdrawn_at TEXT NOT NULL,
                amount_cents INTEGER NOT NULL CHECK (amount_cents > 0),
                note TEXT,
                purchase_id INTEGER REFERENCES purchase (purchase_id)
            )
            """;
    private static final String SQL_CREATE_HOUSE_USE_TABLE = """
            CREATE TABLE house_use (
                house_use_id INTEGER PRIMARY KEY AUTOINCREMENT,
                used_at TEXT NOT NULL
            )
            """;
    private static final String SQL_CREATE_HOUSE_USE_LINE_TABLE = """
            CREATE TABLE house_use_line (
                house_use_line_id INTEGER PRIMARY KEY AUTOINCREMENT,
                house_use_id INTEGER NOT NULL REFERENCES house_use (house_use_id),
                product_id INTEGER NOT NULL REFERENCES product (product_id),
                quantity_milli INTEGER NOT NULL CHECK (quantity_milli > 0),
                unit_cost_cents INTEGER NOT NULL CHECK (unit_cost_cents >= 0)
            )
            """;
    private static final String SQL_CREATE_OPEN_SALE_LINE_TABLE = """
            CREATE TABLE open_sale_line (
                open_sale_line_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL REFERENCES product (product_id),
                quantity_milli INTEGER NOT NULL CHECK (quantity_milli > 0),
                fixed_total_cents INTEGER CHECK (fixed_total_cents IS NULL OR fixed_total_cents > 0),
                line_position INTEGER NOT NULL
            )
            """;
    private static final String SQL_CREATE_SETTING_TABLE = """
            CREATE TABLE setting (
                setting_key TEXT PRIMARY KEY,
                setting_value TEXT NOT NULL
            )
            """;
    private static final String SQL_CREATE_SALE_SOLD_AT_INDEX =
            "CREATE INDEX sale_sold_at_index ON sale (sold_at)";
    private static final String SQL_CREATE_SALE_CUSTOMER_INDEX =
            "CREATE INDEX sale_customer_index ON sale (customer_id)";
    private static final String SQL_CREATE_SALE_LINE_SALE_INDEX =
            "CREATE INDEX sale_line_sale_index ON sale_line (sale_id)";
    private static final String SQL_CREATE_SALE_LINE_PRODUCT_INDEX =
            "CREATE INDEX sale_line_product_index ON sale_line (product_id)";
    private static final String SQL_CREATE_SALE_RETURN_SALE_INDEX =
            "CREATE INDEX sale_return_sale_index ON sale_return (sale_id)";
    private static final String SQL_CREATE_SALE_RETURN_LINE_RETURN_INDEX =
            "CREATE INDEX sale_return_line_return_index ON sale_return_line (sale_return_id)";
    private static final String SQL_CREATE_CUSTOMER_PAYMENT_CUSTOMER_INDEX =
            "CREATE INDEX customer_payment_customer_index ON customer_payment (customer_id)";
    private static final String SQL_CREATE_PURCHASE_LINE_PURCHASE_INDEX =
            "CREATE INDEX purchase_line_purchase_index ON purchase_line (purchase_id)";
    private static final String SQL_CREATE_HOUSE_USE_LINE_HOUSE_USE_INDEX =
            "CREATE INDEX house_use_line_house_use_index ON house_use_line (house_use_id)";

    private InitialSchema() {
    }

    static SchemaMigration migration() {
        return new SchemaMigration(VERSION, List.of(
                SQL_CREATE_CATEGORY_TABLE,
                SQL_CREATE_SUPPLIER_TABLE,
                SQL_CREATE_PRODUCT_TABLE,
                SQL_CREATE_CUSTOMER_TABLE,
                SQL_CREATE_SALE_TABLE,
                SQL_CREATE_SALE_LINE_TABLE,
                SQL_CREATE_SALE_RETURN_TABLE,
                SQL_CREATE_SALE_RETURN_LINE_TABLE,
                SQL_CREATE_CUSTOMER_PAYMENT_TABLE,
                SQL_CREATE_PURCHASE_TABLE,
                SQL_CREATE_PURCHASE_LINE_TABLE,
                SQL_CREATE_STOCK_ADJUSTMENT_TABLE,
                SQL_CREATE_CASH_COUNT_TABLE,
                SQL_CREATE_CASH_WITHDRAWAL_TABLE,
                SQL_CREATE_HOUSE_USE_TABLE,
                SQL_CREATE_HOUSE_USE_LINE_TABLE,
                SQL_CREATE_OPEN_SALE_LINE_TABLE,
                SQL_CREATE_SETTING_TABLE,
                SQL_CREATE_SALE_SOLD_AT_INDEX,
                SQL_CREATE_SALE_CUSTOMER_INDEX,
                SQL_CREATE_SALE_LINE_SALE_INDEX,
                SQL_CREATE_SALE_LINE_PRODUCT_INDEX,
                SQL_CREATE_SALE_RETURN_SALE_INDEX,
                SQL_CREATE_SALE_RETURN_LINE_RETURN_INDEX,
                SQL_CREATE_CUSTOMER_PAYMENT_CUSTOMER_INDEX,
                SQL_CREATE_PURCHASE_LINE_PURCHASE_INDEX,
                SQL_CREATE_HOUSE_USE_LINE_HOUSE_USE_INDEX));
    }
}
