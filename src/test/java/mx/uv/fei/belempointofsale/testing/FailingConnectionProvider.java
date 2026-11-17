package mx.uv.fei.belempointofsale.testing;

import java.sql.Connection;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;


public final class FailingConnectionProvider implements ConnectionProvider {

    private static final String FAILURE_MESSAGE = "The database is not available in this test";

    @Override
    public Connection openConnection() throws DataAccessException {
        throw new DataAccessException(FAILURE_MESSAGE, null);
    }
}
