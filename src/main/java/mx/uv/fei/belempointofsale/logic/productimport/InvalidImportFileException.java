package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.List;


public final class InvalidImportFileException extends Exception {

    private static final long serialVersionUID = 1L;
    private static final String MESSAGE = "The import file was rejected: %s %s";

    private final ImportFileProblem problem;
    private final transient List<String> columnNames;

    public InvalidImportFileException(ImportFileProblem problem, List<String> columnNames) {
        super(String.format(MESSAGE, problem, columnNames));
        this.problem = problem;
        this.columnNames = List.copyOf(columnNames);
    }

    public InvalidImportFileException(ImportFileProblem problem, Throwable cause) {
        super(String.format(MESSAGE, problem, List.of()), cause);
        this.problem = problem;
        this.columnNames = List.of();
    }

    public ImportFileProblem problem() {
        return problem;
    }

    public List<String> columnNames() {
        return columnNames;
    }
}
