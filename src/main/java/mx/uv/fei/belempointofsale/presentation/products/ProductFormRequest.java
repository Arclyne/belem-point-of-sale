package mx.uv.fei.belempointofsale.presentation.products;

import java.util.Optional;

import mx.uv.fei.belempointofsale.dto.ProductDTO;


public record ProductFormRequest(Optional<ProductDTO> editedProduct, String presetName, String presetBarcode) {

    private static final String NOTHING = "";

    public static ProductFormRequest forNew() {
        return new ProductFormRequest(Optional.empty(), NOTHING, NOTHING);
    }

    public static ProductFormRequest forNewWithBarcode(String barcode) {
        return new ProductFormRequest(Optional.empty(), NOTHING, barcode);
    }

    public static ProductFormRequest forNewWithName(String name) {
        return new ProductFormRequest(Optional.empty(), name, NOTHING);
    }

    public static ProductFormRequest forEditing(ProductDTO product) {
        return new ProductFormRequest(Optional.of(product), NOTHING, NOTHING);
    }
}
