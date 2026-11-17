package mx.uv.fei.belempointofsale.logic.sale;


public record Payment(long cashReceivedCents, String creditCustomerName) {

    private static final String NO_CUSTOMER = "";

    public static Payment inCash(long cashReceivedCents) {
        return new Payment(cashReceivedCents, NO_CUSTOMER);
    }

    public boolean isOnCredit() {
        return !creditCustomerName.isBlank();
    }
}
