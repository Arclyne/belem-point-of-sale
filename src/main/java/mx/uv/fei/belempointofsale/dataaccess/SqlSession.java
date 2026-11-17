package mx.uv.fei.belempointofsale.dataaccess;

import java.sql.Connection;
import java.sql.SQLException;


public final class SqlSession {

    private final ConnectionProvider connectionProvider;

    public SqlSession(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public <T> T read(String failureMessage, SqlWork<T> work) throws DataAccessException {
        T result;
        try (Connection connection = connectionProvider.openConnection()) {
            result = work.run(connection);
        } catch (SQLException e) {
            throw new DataAccessException(failureMessage, e);
        }
        return result;
    }

    public <T> T write(String failureMessage, SqlWork<T> work) throws DataAccessException {
        T result;
        try (Connection connection = connectionProvider.openConnection()) {
            result = runInTransaction(connection, work);
        } catch (SQLException e) {
            throw new DataAccessException(failureMessage, e);
        }
        return result;
    }

    private <T> T runInTransaction(Connection connection, SqlWork<T> work) throws SQLException {
        T result;
        connection.setAutoCommit(false);
        try {
            result = work.run(connection);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
        return result;
    }
}
