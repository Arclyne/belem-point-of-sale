package mx.uv.fei.belempointofsale.dataaccess.customer;

import java.time.LocalDateTime;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementDTO;


public interface CustomerDAO {

    List<CustomerDTO> findAll() throws DataAccessException;

    long insert(String name) throws DataAccessException;

    void rename(long customerId, String newName) throws DataAccessException;

    void insertPayment(long customerId, long amountCents, LocalDateTime paidAt) throws DataAccessException;

    List<CustomerMovementDTO> findMovements(long customerId) throws DataAccessException;
}
