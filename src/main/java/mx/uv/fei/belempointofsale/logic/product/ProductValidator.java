package mx.uv.fei.belempointofsale.logic.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.logic.barcode.Barcode;
import mx.uv.fei.belempointofsale.logic.barcode.BarcodeRejectionReason;
import mx.uv.fei.belempointofsale.logic.barcode.InvalidBarcodeException;


public final class ProductValidator {

    private static final int MIN_BARCODE_LENGTH = 4;
    private static final String NO_CONFLICT = "";

    private ProductValidator() {
    }

    public static List<ProductIssue> validate(ProductDraft draft, ProductValidationContext context) {
        List<ProductIssue> issues = new ArrayList<>();
        findNameIssue(draft, context).ifPresent(issues::add);
        findBarcodeIssue(draft, context).ifPresent(issues::add);
        if (context.isFinalCheck() && draft.salePriceCents() <= 0) {
            issues.add(new ProductIssue(ProductField.SALE_PRICE, ProductIssueKind.PRICE_MISSING, NO_CONFLICT));
        }
        return issues;
    }

    private static Optional<ProductIssue> findNameIssue(ProductDraft draft, ProductValidationContext context) {
        Optional<ProductIssue> issue = Optional.empty();
        String normalizedName = NameNormalizer.normalize(draft.name());
        Optional<ProductDTO> namesake = otherProducts(context).stream()
                .filter(product -> NameNormalizer.normalize(product.name()).equals(normalizedName))
                .findFirst();
        if (normalizedName.isEmpty() && context.isFinalCheck()) {
            issue = Optional.of(new ProductIssue(ProductField.NAME, ProductIssueKind.NAME_MISSING, NO_CONFLICT));
        } else if (namesake.isPresent()) {
            issue = Optional.of(
                    new ProductIssue(ProductField.NAME, ProductIssueKind.NAME_TAKEN, namesake.get().name()));
        }
        return issue;
    }

    private static Optional<ProductIssue> findBarcodeIssue(ProductDraft draft, ProductValidationContext context) {
        Optional<ProductIssue> issue = Optional.empty();
        String barcode = draft.barcode();
        Optional<ProductDTO> owner = otherProducts(context).stream()
                .filter(product -> !barcode.isEmpty() && product.barcode().equals(barcode))
                .findFirst();
        if (!barcode.isEmpty() && hasBadCheckDigit(barcode)) {
            issue = Optional.of(barcodeIssue(ProductIssueKind.BARCODE_BAD_CHECK_DIGIT, NO_CONFLICT));
        } else if (!barcode.isEmpty() && barcode.length() < MIN_BARCODE_LENGTH && context.isFinalCheck()) {
            issue = Optional.of(barcodeIssue(ProductIssueKind.BARCODE_TOO_SHORT, NO_CONFLICT));
        } else if (owner.isPresent()) {
            issue = Optional.of(barcodeIssue(ProductIssueKind.BARCODE_TAKEN, owner.get().name()));
        }
        return issue;
    }

    private static ProductIssue barcodeIssue(ProductIssueKind kind, String conflictingName) {
        return new ProductIssue(ProductField.BARCODE, kind, conflictingName);
    }

    private static List<ProductDTO> otherProducts(ProductValidationContext context) {
        return context.existingProducts().stream()
                .filter(product -> product.id() != context.editedProductId())
                .toList();
    }

    private static boolean hasBadCheckDigit(String barcode) {
        boolean hasBadCheckDigit = false;
        try {
            Barcode.of(barcode);
        } catch (InvalidBarcodeException e) {
            hasBadCheckDigit = e.reason() == BarcodeRejectionReason.BAD_CHECK_DIGIT;
        }
        return hasBadCheckDigit;
    }
}
