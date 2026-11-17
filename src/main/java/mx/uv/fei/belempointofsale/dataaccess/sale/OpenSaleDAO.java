package mx.uv.fei.belempointofsale.dataaccess.sale;

import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.OpenSaleLineDTO;


public interface OpenSaleDAO {

    List<OpenSaleLineDTO> findLines() throws DataAccessException;

    void replaceLines(List<OpenSaleLineDTO> lines) throws DataAccessException;
}
