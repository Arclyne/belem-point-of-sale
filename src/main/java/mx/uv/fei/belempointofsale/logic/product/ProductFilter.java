package mx.uv.fei.belempointofsale.logic.product;

import mx.uv.fei.belempointofsale.dto.ProductDTO;


public enum ProductFilter {
    ALL,
    LOW_STOCK,
    INACTIVE;

    public boolean isMatchedBy(ProductDTO product) {
        boolean isAccepted;
        switch (this) {
            case ALL -> isAccepted = product.isActive();
            case LOW_STOCK -> isAccepted = product.isActive() && product.isLowOnStock();
            default -> isAccepted = !product.isActive();
        }
        return isAccepted;
    }
}
