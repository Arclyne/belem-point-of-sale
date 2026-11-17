package mx.uv.fei.belempointofsale.logic.product;

import java.util.List;


public final class InvalidProductException extends Exception {

    private static final long serialVersionUID = 1L;
    private static final String MESSAGE = "The product data was rejected: ";

    private final transient List<ProductIssue> issues;

    public InvalidProductException(List<ProductIssue> issues) {
        super(MESSAGE + issues);
        this.issues = List.copyOf(issues);
    }

    public List<ProductIssue> issues() {
        return issues;
    }
}
