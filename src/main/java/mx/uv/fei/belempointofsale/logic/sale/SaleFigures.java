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

    public static boolean hasCost(SaleLineDTO line) {
        return line.unitCostCents() > 0;
    }

    public static long profitCents(SaleLineDTO line) {
        return hasCost(line) ? netCents(line) - netCostCents(line) : 0;
    }

    public static long uncostedCents(SaleLineDTO line) {
        return hasCost(line) ? 0 : netCents(line);
    }

    public static long profitCents(SaleDTO sale) {
        return sale.lines().stream().mapToLong(SaleFigures::profitCents).sum();
    }

    public static long uncostedCents(SaleDTO sale) {
        return sale.lines().stream().mapToLong(SaleFigures::uncostedCents).sum();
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
