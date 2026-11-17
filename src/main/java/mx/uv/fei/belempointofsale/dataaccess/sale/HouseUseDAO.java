package mx.uv.fei.belempointofsale.dataaccess.sale;

import java.time.LocalDateTime;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.HouseUseDraft;
import mx.uv.fei.belempointofsale.dto.HouseUseSummaryDTO;


public interface HouseUseDAO {

    long insert(HouseUseDraft draft) throws DataAccessException;

    HouseUseSummaryDTO summarizeBetween(LocalDateTime fromInclusive, LocalDateTime toExclusive)
            throws DataAccessException;
}
