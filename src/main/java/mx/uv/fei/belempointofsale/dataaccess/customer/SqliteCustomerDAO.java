package mx.uv.fei.belempointofsale.dataaccess.customer;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dataaccess.SqlDateTime;
import mx.uv.fei.belempointofsale.dataaccess.SqlSession;
import mx.uv.fei.belempointofsale.dataaccess.SqlStatement;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementKind;


public final class SqliteCustomerDAO implements CustomerDAO {

    private static final String AMOUNT_CENTS_COLUMN = "amount_cents";
    private static final String CUSTOMER_ID_COLUMN = "customer_id";
    private static final String DEBT_CENTS_COLUMN = "debt_cents";
    private static final String KIND_COLUMN = "kind";
    private static final String LAST_CREDIT_SALE_AT_COLUMN = "last_credit_sale_at";
    private static final String NAME_COLUMN = "name";
    private static final String OCCURRED_AT_COLUMN = "occurred_at";
    private static final String SALE_ID_COLUMN = "sale_id";
    private static final String SALE_TOTAL_CENTS_COLUMN = "sale_total_cents";
    private static final String SQL_SELECT_ALL = """
            SELECT c.customer_id, c.name,
                   COALESCE((SELECT SUM(s.credit_cents) FROM sale s WHERE s.customer_id = c.customer_id), 0)
                   - COALESCE((SELECT SUM(p.amount_cents) FROM customer_payment p
                               WHERE p.customer_id = c.customer_id), 0)
                   - COALESCE((SELECT SUM(r.credit_reduced_cents) FROM sale_return r
                               JOIN sale s ON s.sale_id = r.sale_id
                               WHERE s.customer_id = c.customer_id), 0) AS debt_cents,
                   (SELECT MAX(s.sold_at) FROM sale s
                    WHERE s.customer_id = c.customer_id AND s.credit_cents > 0) AS last_credit_sale_at
            FROM customer c
            ORDER BY c.normalized_name
            """;
    private static final String SQL_INSERT = "INSERT INTO customer (name, normalized_name) VALUES (?, ?)";
    private static final String SQL_RENAME = "UPDATE customer SET name = ?, normalized_name = ? WHERE customer_id = ?";
    private static final String SQL_INSERT_PAYMENT =
            "INSERT INTO customer_payment (customer_id, paid_at, amount_cents) VALUES (?, ?, ?)";
    private static final String SQL_SELECT_MOVEMENTS = """
            SELECT 'CREDIT_SALE' AS kind, s.sold_at AS occurred_at, s.credit_cents AS amount_cents,
                   s.sale_id AS sale_id, s.total_cents AS sale_total_cents, s.sale_id AS sort_id
            FROM sale s
            WHERE s.customer_id = ? AND s.credit_cents > 0
            UNION ALL
            SELECT 'PAYMENT', p.paid_at, p.amount_cents, 0, 0, p.customer_payment_id
            FROM customer_payment p
            WHERE p.customer_id = ?
            UNION ALL
            SELECT 'RETURN', r.returned_at, r.credit_reduced_cents, r.sale_id, 0, r.sale_return_id
            FROM sale_return r
            JOIN sale s ON s.sale_id = r.sale_id
            WHERE s.customer_id = ? AND r.credit_reduced_cents > 0
            ORDER BY occurred_at DESC, sort_id DESC
            """;
    private static final String READ_FAILED_MESSAGE = "Could not read the customers";
    private static final String INSERT_FAILED_MESSAGE = "Could not save the new customer";
    private static final String RENAME_FAILED_MESSAGE = "Could not rename the customer ";
    private static final String PAYMENT_FAILED_MESSAGE = "Could not save the payment of the customer ";
    private static final String MOVEMENTS_FAILED_MESSAGE = "Could not read the movements of the customer ";

    private final SqlSession session;

    public SqliteCustomerDAO(ConnectionProvider connectionProvider) {
        this.session = new SqlSession(connectionProvider);
    }

    @Override
    public List<CustomerDTO> findAll() throws DataAccessException {
        return session.read(
                READ_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_SELECT_ALL).list(this::mapCustomer));
    }

    @Override
    public long insert(String name) throws DataAccessException {
        String cleanName = NameNormalizer.clean(name);
        String normalizedName = NameNormalizer.normalize(name);
        return session.write(
                INSERT_FAILED_MESSAGE,
                connection -> SqlStatement.of(connection, SQL_INSERT).with(cleanName).with(normalizedName).insert());
    }

    @Override
    public void rename(long customerId, String newName) throws DataAccessException {
        session.write(
                RENAME_FAILED_MESSAGE + customerId,
                connection -> renameCustomer(connection, customerId, newName));
    }

    @Override
    public void insertPayment(long customerId, long amountCents, LocalDateTime paidAt) throws DataAccessException {
        CustomerPayment payment = new CustomerPayment(customerId, amountCents, paidAt);
        session.write(PAYMENT_FAILED_MESSAGE + customerId, connection -> insertCustomerPayment(connection, payment));
    }

    @Override
    public List<CustomerMovementDTO> findMovements(long customerId) throws DataAccessException {
        return session.read(
                MOVEMENTS_FAILED_MESSAGE + customerId,
                connection -> selectMovements(connection, customerId));
    }

    private int renameCustomer(Connection connection, long customerId, String newName) throws SQLException {
        return SqlStatement.of(connection, SQL_RENAME)
                .with(NameNormalizer.clean(newName))
                .with(NameNormalizer.normalize(newName))
                .with(customerId)
                .update();
    }

    private long insertCustomerPayment(Connection connection, CustomerPayment payment) throws SQLException {
        return SqlStatement.of(connection, SQL_INSERT_PAYMENT)
                .with(payment.customerId())
                .with(SqlDateTime.toText(payment.paidAt()))
                .with(payment.amountCents())
                .insert();
    }

    private List<CustomerMovementDTO> selectMovements(Connection connection, long customerId) throws SQLException {
        return SqlStatement.of(connection, SQL_SELECT_MOVEMENTS)
                .with(customerId)
                .with(customerId)
                .with(customerId)
                .list(this::mapMovement);
    }

    private CustomerDTO mapCustomer(ResultSet resultSet) throws SQLException {
        String lastCreditSaleAt = resultSet.getString(LAST_CREDIT_SALE_AT_COLUMN);
        return new CustomerDTO(
                resultSet.getLong(CUSTOMER_ID_COLUMN),
                resultSet.getString(NAME_COLUMN),
                resultSet.getLong(DEBT_CENTS_COLUMN),
                Optional.ofNullable(lastCreditSaleAt).map(SqlDateTime::parse));
    }

    private CustomerMovementDTO mapMovement(ResultSet resultSet) throws SQLException {
        return new CustomerMovementDTO(
                CustomerMovementKind.valueOf(resultSet.getString(KIND_COLUMN)),
                SqlDateTime.parse(resultSet.getString(OCCURRED_AT_COLUMN)),
                resultSet.getLong(AMOUNT_CENTS_COLUMN),
                resultSet.getLong(SALE_ID_COLUMN),
                resultSet.getLong(SALE_TOTAL_CENTS_COLUMN));
    }

    private record CustomerPayment(long customerId, long amountCents, LocalDateTime paidAt) {
    }
}
