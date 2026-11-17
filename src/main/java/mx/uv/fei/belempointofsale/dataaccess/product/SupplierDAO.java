package mx.uv.fei.belempointofsale.dataaccess.product;

import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SupplierDTO;


public interface SupplierDAO {

    List<SupplierDTO> findAll() throws DataAccessException;
}
