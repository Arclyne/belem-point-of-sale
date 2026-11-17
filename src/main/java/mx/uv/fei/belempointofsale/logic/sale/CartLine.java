package mx.uv.fei.belempointofsale.logic.sale;

import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;


public record CartLine(ProductDTO product, long quantityMilli, long fixedTotalCents) {

    public static final long NO_FIXED_TOTAL = 0;
    private static final long MILLI_PER_PIECE = 1000;

    public static CartLine ofPieces(ProductDTO product, long pieces) {
        return new CartLine(product, pieces * MILLI_PER_PIECE, NO_FIXED_TOTAL);
    }

    public static CartLine ofWeight(ProductDTO product, long weightMilli) {
        return new CartLine(product, weightMilli, NO_FIXED_TOTAL);
    }

    public static CartLine ofMoney(ProductDTO product, long amountCents) {
        return new CartLine(product, Amounts.quantityFor(amountCents, product.salePriceCents()), amountCents);
    }

    public boolean hasFixedTotal() {
        return fixedTotalCents != NO_FIXED_TOTAL;
    }

    public long totalCents() {
        return hasFixedTotal() ? fixedTotalCents : Amounts.forQuantity(product.salePriceCents(), quantityMilli);
    }

    public long costCents() {
        return Amounts.forQuantity(product.costCents(), quantityMilli);
    }

    public long pieces() {
        return quantityMilli / MILLI_PER_PIECE;
    }
}
