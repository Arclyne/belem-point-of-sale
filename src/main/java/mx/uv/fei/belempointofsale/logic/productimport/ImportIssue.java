package mx.uv.fei.belempointofsale.logic.productimport;


public record ImportIssue(ImportColumn column, ImportIssueKind kind, String detail) {
}
