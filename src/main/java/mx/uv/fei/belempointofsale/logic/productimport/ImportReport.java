package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.List;


public record ImportReport(List<ImportedProduct> importedProducts, List<RejectedRow> rejectedRows) {

    public ImportReport {
        importedProducts = List.copyOf(importedProducts);
        rejectedRows = List.copyOf(rejectedRows);
    }
}
