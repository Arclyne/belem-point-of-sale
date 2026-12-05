package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.ProductDraft;


record ImportedRow(int rowNumber, ProductDraft draft, List<ImportIssue> imageIssues) {

    ImportedRow {
        imageIssues = List.copyOf(imageIssues);
    }
}
