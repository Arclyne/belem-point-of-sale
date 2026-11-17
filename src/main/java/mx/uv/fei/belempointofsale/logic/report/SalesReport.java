package mx.uv.fei.belempointofsale.logic.report;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mx.uv.fei.belempointofsale.dto.HouseUseSummaryDTO;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleLineDTO;
import mx.uv.fei.belempointofsale.logic.sale.SaleFigures;


public record SalesReport(ReportPeriod period, LocalDate today, List<SaleDTO> sales, HouseUseSummaryDTO houseUse) {

    private static final int EARLIEST_SHOWN_HOUR = 7;
    private static final int LATEST_SHOWN_HOUR = 21;
    private static final int ONE_STEP = 1;
    private static final long NO_AVERAGE = 0;

    public SalesReport {
        sales = List.copyOf(sales);
    }

    public long soldCents() {
        return sales.stream().mapToLong(SaleFigures::netCents).sum();
    }

    public long profitCents() {
        return soldCents() - sales.stream().mapToLong(SaleFigures::netCostCents).sum();
    }

    public long creditCents() {
        return sales.stream().mapToLong(SaleDTO::creditCents).sum();
    }

    public long averageSaleCents() {
        return sales.isEmpty() ? NO_AVERAGE : Math.round((double) soldCents() / sales.size());
    }

    public List<SalesBucket> buckets() {
        return period.isSingleDay() ? hourlyBuckets() : dailyBuckets();
    }

    public List<TopProduct> topProducts() {
        Map<Long, TopProduct> totalsByProductId = new LinkedHashMap<>();
        for (SaleDTO sale : sales) {
            for (SaleLineDTO line : sale.lines()) {
                totalsByProductId.merge(line.productId(), toTopProduct(line), TopProduct::plus);
            }
        }
        return totalsByProductId.values().stream()
                .sorted(Comparator.comparingLong(TopProduct::amountCents).reversed())
                .toList();
    }

    private List<SalesBucket> hourlyBuckets() {
        LocalDate day = period.firstDay(today);
        int firstHour = sales.stream().mapToInt(sale -> sale.soldAt().getHour()).min().orElse(EARLIEST_SHOWN_HOUR);
        int lastHour = sales.stream().mapToInt(sale -> sale.soldAt().getHour()).max().orElse(LATEST_SHOWN_HOUR);
        List<SalesBucket> buckets = new ArrayList<>();
        for (int hour = Math.min(firstHour, EARLIEST_SHOWN_HOUR);
                hour <= Math.max(lastHour, LATEST_SHOWN_HOUR);
                hour++) {
            LocalDateTime start = day.atTime(hour, 0);
            buckets.add(new SalesBucket(start, soldBetween(start, start.plusHours(ONE_STEP))));
        }
        return buckets;
    }

    private List<SalesBucket> dailyBuckets() {
        List<SalesBucket> buckets = new ArrayList<>();
        for (LocalDate day = period.firstDay(today); !day.isAfter(period.lastDay(today)); day = day.plusDays(ONE_STEP)) {
            LocalDateTime start = day.atStartOfDay();
            buckets.add(new SalesBucket(start, soldBetween(start, start.plusDays(ONE_STEP))));
        }
        return buckets;
    }

    private long soldBetween(LocalDateTime fromInclusive, LocalDateTime toExclusive) {
        return sales.stream()
                .filter(sale -> !sale.soldAt().isBefore(fromInclusive) && sale.soldAt().isBefore(toExclusive))
                .mapToLong(SaleFigures::netCents)
                .sum();
    }

    private TopProduct toTopProduct(SaleLineDTO line) {
        return new TopProduct(
                line.productId(),
                line.productName(),
                line.imageFile(),
                line.saleUnit(),
                line.remainingMilli(),
                SaleFigures.netCents(line),
                SaleFigures.netCostCents(line));
    }
}
