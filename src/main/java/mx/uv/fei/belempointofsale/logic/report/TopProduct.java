package mx.uv.fei.belempointofsale.logic.report;

import mx.uv.fei.belempointofsale.dto.SaleUnit;


public record TopProduct(
        long productId,
        String name,
        String imageFile,
        SaleUnit saleUnit,
        long quantityMilli,
        long amountCents,
        long costCents) {

    public long profitCents() {
        return amountCents - costCents;
    }

    TopProduct plus(TopProduct other) {
        return new TopProduct(
                productId,
                name,
                imageFile,
                saleUnit,
                quantityMilli + other.quantityMilli,
                amountCents + other.amountCents,
                costCents + other.costCents);
    }
}
