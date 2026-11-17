package mx.uv.fei.belempointofsale.logic.sale;

import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleLineDTO;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;


public final class SaleFigures {

    private SaleFigures() {
    }

    public static long netCents(SaleLineDTO line) {
        return Amounts.share(line.lineTotalCents(), line.remainingMilli(), line.quantityMilli());
    }

    public static long netCostCents(SaleLineDTO line) {
        return Amounts.forQuantity(line.unitCostCents(), line.remainingMilli());
    }

    public static long netCents(SaleDTO sale) {
        return sale.lines().stream().mapToLong(SaleFigures::netCents).sum();
    }

    public static long netCostCents(SaleDTO sale) {
        return sale.lines().stream().mapToLong(SaleFigures::netCostCents).sum();
    }

    public static long returnedCents(SaleDTO sale) {
        return sale.totalCents() - netCents(sale);
    }

    public static boolean hasSomethingToReturn(SaleDTO sale) {
        return sale.lines().stream().anyMatch(line -> !line.isFullyReturned());
    }
}
