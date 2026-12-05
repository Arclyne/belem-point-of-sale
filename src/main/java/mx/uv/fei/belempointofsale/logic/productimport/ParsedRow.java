package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.ProductDraft;


record ParsedRow(int rowNumber, ProductDraft draft, String imageName, List<ImportIssue> issues) {

    ParsedRow {
        issues = List.copyOf(issues);
    }
}
