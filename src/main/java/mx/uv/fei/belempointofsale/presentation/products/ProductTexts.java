package mx.uv.fei.belempointofsale.presentation.products;

import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.product.ProductIssue;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class ProductTexts {

    private static final String NAME_MISSING = "Escribe el nombre del producto.";
    private static final String NAME_TAKEN = "Ya existe «%s». Agrégale algo para distinguirlo (marca o tamaño).";
    private static final String BARCODE_BAD_CHECK_DIGIT =
            "El código no es válido (el último dígito no cuadra). Vuelve a escanearlo.";
    private static final String BARCODE_TOO_SHORT = "Un código debe tener al menos 4 números.";
    private static final String BARCODE_TAKEN = "Ese código ya es de «%s».";
    private static final String PRICE_MISSING = "Escribe el precio de venta.";
    private static final String NO_CATEGORY = "Sin categoría";
    private static final String NO_BARCODE = "sin código";
    private static final String SEPARATOR = " · ";

    private ProductTexts() {
    }

    public static String issueMessage(ProductIssue issue) {
        String message;
        switch (issue.kind()) {
            case NAME_MISSING -> message = NAME_MISSING;
            case NAME_TAKEN -> message = String.format(NAME_TAKEN, issue.conflictingName());
            case BARCODE_BAD_CHECK_DIGIT -> message = BARCODE_BAD_CHECK_DIGIT;
            case BARCODE_TOO_SHORT -> message = BARCODE_TOO_SHORT;
            case BARCODE_TAKEN -> message = String.format(BARCODE_TAKEN, issue.conflictingName());
            default -> message = PRICE_MISSING;
        }
        return message;
    }

    public static String stock(ProductDTO product) {
        return Formats.quantity(product.saleUnit(), product.stockMilli());
    }

    public static String categoryOrNone(ProductDTO product) {
        return product.categoryName().isEmpty() ? NO_CATEGORY : product.categoryName();
    }

    public static String categoryAndBarcode(ProductDTO product) {
        return categoryOrNone(product) + SEPARATOR + (product.barcode().isEmpty() ? NO_BARCODE : product.barcode());
    }
}
