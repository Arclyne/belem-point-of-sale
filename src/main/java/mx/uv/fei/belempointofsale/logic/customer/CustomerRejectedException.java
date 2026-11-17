package mx.uv.fei.belempointofsale.logic.customer;


public final class CustomerRejectedException extends Exception {

    private static final long serialVersionUID = 1L;
    private static final String MESSAGE = "The customer name was rejected: ";

    private final CustomerRejection rejection;
    private final String existingName;

    public CustomerRejectedException(CustomerRejection rejection, String existingName) {
        super(MESSAGE + rejection);
        this.rejection = rejection;
        this.existingName = existingName;
    }

    public CustomerRejection rejection() {
        return rejection;
    }

    public String existingName() {
        return existingName;
    }
}
