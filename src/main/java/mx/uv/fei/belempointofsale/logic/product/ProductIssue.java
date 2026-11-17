package mx.uv.fei.belempointofsale.logic.product;


public record ProductIssue(ProductField field, ProductIssueKind kind, String conflictingName) {
}
