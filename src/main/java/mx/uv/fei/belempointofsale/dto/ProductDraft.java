package mx.uv.fei.belempointofsale.dto;


public record ProductDraft(
        String name,
        String barcode,
        SaleUnit saleUnit,
        String categoryName,
        String supplierName,
        long salePriceCents,
        long costCents,
        long initialStockMilli,
        long minimumStockMilli,
        String imageFile) {

    public ProductDraft withImageFile(String newImageFile) {
        return new ProductDraft(
                name,
                barcode,
                saleUnit,
                categoryName,
                supplierName,
                salePriceCents,
                costCents,
                initialStockMilli,
                minimumStockMilli,
                newImageFile);
    }
}
