package mx.uv.fei.belempointofsale.dto;


public record SaleLineDTO(
        long id,
        long productId,
        String productName,
        SaleUnit saleUnit,
        String imageFile,
        long quantityMilli,
        long unitPriceCents,
        long unitCostCents,
        long lineTotalCents,
        long returnedMilli) {

    public long remainingMilli() {
        return quantityMilli - returnedMilli;
    }

    public boolean isFullyReturned() {
        return remainingMilli() <= 0;
    }
}
