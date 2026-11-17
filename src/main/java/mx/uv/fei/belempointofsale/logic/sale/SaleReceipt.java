package mx.uv.fei.belempointofsale.logic.sale;


public record SaleReceipt(
        long saleId,
        long totalCents,
        long paidCents,
        long changeCents,
        long creditCents,
        String customerName) {

    public boolean hasCredit() {
        return creditCents > 0;
    }
}
