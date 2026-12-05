package mx.uv.fei.belempointofsale.logic.report;

import mx.uv.fei.belempointofsale.dto.SaleUnit;


public record TopProduct(
        long productId,
        String name,
        String imageFile,
        SaleUnit saleUnit,
        long quantityMilli,
        long amountCents,
        long profitCents,
        long uncostedCents) {

    public boolean hasKnownProfit() {
        return uncostedCents < amountCents || amountCents == 0;
    }

    TopProduct plus(TopProduct other) {
        return new TopProduct(
                productId,
                name,
                imageFile,
                saleUnit,
                quantityMilli + other.quantityMilli,
                amountCents + other.amountCents,
                profitCents + other.profitCents,
                uncostedCents + other.uncostedCents);
    }
}
