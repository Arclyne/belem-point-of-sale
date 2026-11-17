package mx.uv.fei.belempointofsale.dataaccess.product;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.PurchaseDraft;


public interface PurchaseDAO {

    long insert(PurchaseDraft draft) throws DataAccessException;
}
