package mx.uv.fei.belempointofsale.presentation.credit;


public record CustomerNameOutcome(long customerId, String name, String previousName) {

    public boolean isNewCustomer() {
        return previousName.isEmpty();
    }
}
