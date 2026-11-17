package mx.uv.fei.belempointofsale.dataaccess;

import java.sql.Connection;


public interface ConnectionProvider {

    Connection openConnection() throws DataAccessException;
}
