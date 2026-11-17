package mx.uv.fei.belempointofsale.dto;


public record ProductDTO(
        long id,
        String name,
        String barcode,
        SaleUnit saleUnit,
        long salePriceCents,
        long costCents,
        long stockMilli,
        long minimumStockMilli,
        String categoryName,
        String supplierName,
        String imageFile,
        boolean isActive) {

    public boolean isLowOnStock() {
        return stockMilli <= minimumStockMilli;
    }

    public boolean isOutOfStock() {
        return stockMilli <= 0;
    }

    public boolean isSoldByWeight() {
        return saleUnit == SaleUnit.KILOGRAM;
    }
}
