package mx.uv.fei.belempointofsale.logic.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import org.junit.jupiter.api.Test;


class ProductValidatorTest {

    private static final String VALID_BARCODE = "7501055300075";
    private static final String BARCODE_WITH_BAD_CHECK_DIGIT = "7501055300076";
    private static final long PRICE_CENTS = 1800;
    private static final ProductDTO STORED_COLA = new ProductDTO(
            7, "Coca-Cola 600 ml", VALID_BARCODE, SaleUnit.PIECE, PRICE_CENTS, 1350, 0, 0, "", "", "", true);
    private static final ProductValidationContext FINAL_CHECK_FOR_NEW =
            new ProductValidationContext(ProductManager.NEW_PRODUCT_ID, List.of(STORED_COLA), true);
    private static final ProductValidationContext LIVE_CHECK_FOR_NEW =
            new ProductValidationContext(ProductManager.NEW_PRODUCT_ID, List.of(STORED_COLA), false);

    @Test
    void validate_CompleteNewDraft_ReturnsNoIssues() {
        List<ProductIssue> issues = ProductValidator.validate(draft("Pan blanco", "", PRICE_CENTS), FINAL_CHECK_FOR_NEW);

        assertTrue(issues.isEmpty());
    }

    @Test
    void validate_FinalCheckWithoutNameOrPrice_ReportsBothAsMissing() {
        List<ProductIssue> issues = ProductValidator.validate(draft(" ", "", 0), FINAL_CHECK_FOR_NEW);

        assertEquals(
                List.of(ProductIssueKind.NAME_MISSING, ProductIssueKind.PRICE_MISSING),
                issues.stream().map(ProductIssue::kind).toList());
    }

    @Test
    void validate_LiveCheckWithoutNameOrPrice_ReturnsNoIssues() {
        List<ProductIssue> issues = ProductValidator.validate(draft("", "", 0), LIVE_CHECK_FOR_NEW);

        assertTrue(issues.isEmpty());
    }

    @Test
    void validate_NameOfAnotherProductInOtherCapitals_ReportsNameTaken() {
        ProductIssue issue =
                ProductValidator.validate(draft("coca-cola  600 ML", "", PRICE_CENTS), LIVE_CHECK_FOR_NEW).getFirst();

        assertEquals(ProductIssueKind.NAME_TAKEN, issue.kind());
        assertEquals(STORED_COLA.name(), issue.conflictingName());
    }

    @Test
    void validate_SameNameWhileEditingThatProduct_ReturnsNoIssues() {
        ProductValidationContext editingCola = new ProductValidationContext(STORED_COLA.id(), List.of(STORED_COLA), true);

        List<ProductIssue> issues =
                ProductValidator.validate(draft(STORED_COLA.name(), VALID_BARCODE, PRICE_CENTS), editingCola);

        assertTrue(issues.isEmpty());
    }

    @Test
    void validate_BarcodeWithBadCheckDigit_ReportsBadCheckDigit() {
        ProductIssue issue = ProductValidator
                .validate(draft("Pan blanco", BARCODE_WITH_BAD_CHECK_DIGIT, PRICE_CENTS), LIVE_CHECK_FOR_NEW)
                .getFirst();

        assertEquals(ProductIssueKind.BARCODE_BAD_CHECK_DIGIT, issue.kind());
    }

    @Test
    void validate_FinalCheckWithThreeDigitBarcode_ReportsTooShort() {
        ProductIssue issue =
                ProductValidator.validate(draft("Pan blanco", "123", PRICE_CENTS), FINAL_CHECK_FOR_NEW).getFirst();

        assertEquals(ProductIssueKind.BARCODE_TOO_SHORT, issue.kind());
    }

    @Test
    void validate_BarcodeOfAnotherProduct_ReportsBarcodeTaken() {
        ProductIssue issue = ProductValidator
                .validate(draft("Pan blanco", VALID_BARCODE, PRICE_CENTS), LIVE_CHECK_FOR_NEW)
                .getFirst();

        assertEquals(ProductIssueKind.BARCODE_TAKEN, issue.kind());
        assertEquals(STORED_COLA.name(), issue.conflictingName());
    }

    private ProductDraft draft(String name, String barcode, long priceCents) {
        return new ProductDraft(name, barcode, SaleUnit.PIECE, "", "", priceCents, 0, 0, 0, "");
    }
}
