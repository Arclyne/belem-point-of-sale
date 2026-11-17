package mx.uv.fei.belempointofsale.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;


public final class SqlStatement {

    private static final String SQL_SELECT_LAST_INSERT_ID = "SELECT last_insert_rowid()";
    private static final int FIRST_PARAMETER = 1;
    private static final int FIRST_COLUMN = 1;

    private final Connection connection;
    private final String sql;
    private final List<Object> parameters = new ArrayList<>();

    private SqlStatement(Connection connection, String sql) {
        this.connection = connection;
        this.sql = sql;
    }

    public static SqlStatement of(Connection connection, String sql) {
        return new SqlStatement(connection, sql);
    }

    public SqlStatement with(Object parameter) {
        parameters.add(parameter);
        return this;
    }

    public SqlStatement withNullableId(OptionalLong rowId) {
        parameters.add(rowId.isPresent() ? rowId.getAsLong() : null);
        return this;
    }

    public SqlStatement withNullableText(String text) {
        parameters.add(text == null || text.isEmpty() ? null : text);
        return this;
    }

    public <T> List<T> list(RowMapper<T> rowMapper) throws SQLException {
        List<T> rows = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement);
            readRows(statement, rowMapper, rows);
        }
        return rows;
    }

    public <T> Optional<T> first(RowMapper<T> rowMapper) throws SQLException {
        List<T> rows = list(rowMapper);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.getFirst());
    }

    public int update() throws SQLException {
        int affectedRows;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement);
            affectedRows = statement.executeUpdate();
        }
        return affectedRows;
    }

    public long insert() throws SQLException {
        update();
        return of(connection, SQL_SELECT_LAST_INSERT_ID).list(SqlStatement::readFirstColumn).getFirst();
    }

    private static long readFirstColumn(ResultSet resultSet) throws SQLException {
        return resultSet.getLong(FIRST_COLUMN);
    }

    private void bindParameters(PreparedStatement statement) throws SQLException {
        int parameterIndex = FIRST_PARAMETER;
        for (Object parameter : parameters) {
            statement.setObject(parameterIndex, parameter);
            parameterIndex++;
        }
    }

    private <T> void readRows(PreparedStatement statement, RowMapper<T> rowMapper, List<T> rows)
            throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                rows.add(rowMapper.map(resultSet));
            }
        }
    }
}
