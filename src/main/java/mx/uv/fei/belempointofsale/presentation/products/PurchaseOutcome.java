package mx.uv.fei.belempointofsale.presentation.products;


public record PurchaseOutcome(long purchaseId, String supplierName, int productCount, long totalCents) {
}
