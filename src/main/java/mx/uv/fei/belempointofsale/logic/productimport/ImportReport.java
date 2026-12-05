package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.List;


public record ImportReport(
        List<ImportedProduct> importedProducts, List<RejectedRow> rejectedRows, int unplacedPictureCount) {

    public ImportReport {
        importedProducts = List.copyOf(importedProducts);
        rejectedRows = List.copyOf(rejectedRows);
    }

    public List<ImportedProduct> productsWithImageIssues() {
        return importedProducts.stream().filter(ImportedProduct::hasImageIssues).toList();
    }

    public List<ImportedProduct> productsWithoutIssues() {
        return importedProducts.stream().filter(product -> !product.hasImageIssues()).toList();
    }
}
