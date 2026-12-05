package mx.uv.fei.belempointofsale.dataaccess.product;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;


public interface ProductDAO {

    List<ProductDTO> findAll() throws DataAccessException;

    Optional<ProductDTO> findById(long productId) throws DataAccessException;

    long insert(ProductDraft draft) throws DataAccessException;

    List<Long> insertAll(List<ProductDraft> drafts) throws DataAccessException;

    void update(long productId, ProductDraft draft) throws DataAccessException;

    void setActive(long productId, boolean isActive) throws DataAccessException;

    void recordStockCount(long productId, long countedMilli, LocalDateTime countedAt) throws DataAccessException;
}
