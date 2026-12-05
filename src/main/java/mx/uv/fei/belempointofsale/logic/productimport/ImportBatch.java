package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.logic.product.ProductIssue;
import mx.uv.fei.belempointofsale.logic.product.ProductManager;
import mx.uv.fei.belempointofsale.logic.product.ProductValidationContext;
import mx.uv.fei.belempointofsale.logic.product.ProductValidator;


final class ImportBatch {

    private final ProductValidationContext validationContext;
    private final Map<String, Integer> acceptedNameRows = new HashMap<>();
    private final Map<String, Integer> acceptedBarcodeRows = new HashMap<>();
    private final List<ParsedRow> acceptedRows = new ArrayList<>();
    private final List<RejectedRow> rejectedRows = new ArrayList<>();

    ImportBatch(List<ProductDTO> existingProducts) {
        this.validationContext = new ProductValidationContext(ProductManager.NEW_PRODUCT_ID, existingProducts, true);
    }

    void add(ParsedRow parsedRow) {
        List<ImportIssue> issues = new ArrayList<>(parsedRow.issues());
        ProductValidator.validate(parsedRow.draft(), validationContext).stream()
                .map(ImportBatch::toImportIssue)
                .flatMap(Optional::stream)
                .filter(issue -> hasNoIssueIn(issues, issue.column()))
                .forEach(issues::add);
        findRepetitionIssues(parsedRow.draft(), issues);
        if (issues.isEmpty()) {
            accept(parsedRow);
        } else {
            rejectedRows.add(new RejectedRow(parsedRow.rowNumber(), parsedRow.draft().name(), issues));
        }
    }

    List<ProductDraft> acceptedDrafts() {
        return acceptedRows.stream().map(ParsedRow::draft).toList();
    }

    ImportReport report() {
        List<ImportedProduct> importedProducts = acceptedRows.stream()
                .map(row -> new ImportedProduct(row.rowNumber(), row.draft().name()))
                .toList();
        return new ImportReport(importedProducts, rejectedRows);
    }

    private void accept(ParsedRow parsedRow) {
        ProductDraft draft = parsedRow.draft();
        acceptedRows.add(parsedRow);
        acceptedNameRows.put(NameNormalizer.normalize(draft.name()), parsedRow.rowNumber());
        if (!draft.barcode().isEmpty()) {
            acceptedBarcodeRows.put(draft.barcode(), parsedRow.rowNumber());
        }
    }

    private void findRepetitionIssues(ProductDraft draft, List<ImportIssue> issues) {
        Integer nameRow = acceptedNameRows.get(NameNormalizer.normalize(draft.name()));
        Integer barcodeRow = acceptedBarcodeRows.get(draft.barcode());
        if (nameRow != null && hasNoIssueIn(issues, ImportColumn.NAME)) {
            issues.add(new ImportIssue(
                    ImportColumn.NAME, ImportIssueKind.NAME_REPEATED_IN_FILE, String.valueOf(nameRow)));
        }
        if (barcodeRow != null && hasNoIssueIn(issues, ImportColumn.BARCODE)) {
            issues.add(new ImportIssue(
                    ImportColumn.BARCODE, ImportIssueKind.BARCODE_REPEATED_IN_FILE, String.valueOf(barcodeRow)));
        }
    }

    private static boolean hasNoIssueIn(List<ImportIssue> issues, ImportColumn column) {
        return issues.stream().noneMatch(issue -> issue.column() == column);
    }

    private static Optional<ImportIssue> toImportIssue(ProductIssue productIssue) {
        Optional<ImportIssue> importIssue;
        switch (productIssue.kind()) {
            case NAME_TAKEN -> importIssue = Optional.of(new ImportIssue(
                    ImportColumn.NAME, ImportIssueKind.NAME_EXISTS, productIssue.conflictingName()));
            case BARCODE_TAKEN -> importIssue = Optional.of(new ImportIssue(
                    ImportColumn.BARCODE, ImportIssueKind.BARCODE_EXISTS, productIssue.conflictingName()));
            case BARCODE_BAD_CHECK_DIGIT -> importIssue = Optional.of(new ImportIssue(
                    ImportColumn.BARCODE, ImportIssueKind.BARCODE_BAD_CHECK_DIGIT, productIssue.conflictingName()));
            case BARCODE_TOO_SHORT -> importIssue = Optional.of(new ImportIssue(
                    ImportColumn.BARCODE, ImportIssueKind.BARCODE_TOO_SHORT, productIssue.conflictingName()));
            default -> importIssue = Optional.empty();
        }
        return importIssue;
    }
}
