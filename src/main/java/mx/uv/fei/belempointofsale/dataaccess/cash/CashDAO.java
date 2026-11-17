package mx.uv.fei.belempointofsale.dataaccess.cash;

import java.time.LocalDateTime;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementDTO;
import mx.uv.fei.belempointofsale.dto.CashWithdrawalDraft;


public interface CashDAO {

    List<CashCountDTO> findRecentCounts(int limit) throws DataAccessException;

    void insertCount(CashCountDTO count) throws DataAccessException;

    void insertWithdrawal(CashWithdrawalDraft draft) throws DataAccessException;

    List<CashMovementDTO> findMovementsAfter(LocalDateTime moment) throws DataAccessException;
}
