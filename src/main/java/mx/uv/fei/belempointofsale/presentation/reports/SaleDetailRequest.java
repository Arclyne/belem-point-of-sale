package mx.uv.fei.belempointofsale.presentation.reports;

import java.util.List;


public record SaleDetailRequest(long saleId, List<Long> creditSaleIds, boolean isCreditView) {

    public SaleDetailRequest {
        creditSaleIds = List.copyOf(creditSaleIds);
    }

    public static SaleDetailRequest forCreditSale(long saleId, List<Long> customerCreditSaleIds) {
        return new SaleDetailRequest(saleId, customerCreditSaleIds, true);
    }

    public static SaleDetailRequest forReport(long saleId) {
        return new SaleDetailRequest(saleId, List.of(), false);
    }
}
