package mx.uv.fei.belempointofsale.dto;


public record SaleLineDraft(
        long productId,
        long quantityMilli,
        long unitPriceCents,
        long unitCostCents,
        long lineTotalCents) {
}
