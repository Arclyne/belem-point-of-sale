package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.List;


public record ImportedProduct(int rowNumber, String name, List<ImportIssue> imageIssues) {

    public ImportedProduct {
        imageIssues = List.copyOf(imageIssues);
    }

    public boolean hasImageIssues() {
        return !imageIssues.isEmpty();
    }
}
