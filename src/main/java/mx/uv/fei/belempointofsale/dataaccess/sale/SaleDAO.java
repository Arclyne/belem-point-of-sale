package mx.uv.fei.belempointofsale.dataaccess.sale;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ReturnDraft;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleDraft;


public interface SaleDAO {

    long insert(SaleDraft draft) throws DataAccessException;

    Optional<SaleDTO> findById(long saleId) throws DataAccessException;

    List<SaleDTO> findBetween(LocalDateTime fromInclusive, LocalDateTime toExclusive) throws DataAccessException;

    void insertReturn(ReturnDraft draft) throws DataAccessException;

    long sumCreditReturnedBetween(LocalDateTime fromInclusive, LocalDateTime toExclusive) throws DataAccessException;
}
