package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.List;


public record RejectedRow(int rowNumber, String name, List<ImportIssue> issues) {

    public RejectedRow {
        issues = List.copyOf(issues);
    }
}
