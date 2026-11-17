package mx.uv.fei.belempointofsale.logic.product;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.ProductDTO;


public record ProductValidationContext(long editedProductId, List<ProductDTO> existingProducts, boolean isFinalCheck) {

    public ProductValidationContext {
        existingProducts = List.copyOf(existingProducts);
    }
}
