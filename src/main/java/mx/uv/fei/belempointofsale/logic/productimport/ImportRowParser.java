package mx.uv.fei.belempointofsale.logic.productimport;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;
import mx.uv.fei.belempointofsale.logic.text.SearchText;


final class ImportRowParser {

    private static final Set<String> PIECE_WORDS = Set.of("", "pieza", "piezas", "pza", "pzas", "pz", "unidad");
    private static final Set<String> KILOGRAM_WORDS =
            Set.of("kg", "kgs", "kilo", "kilos", "kilogramo", "kilogramos", "granel");
    private static final Pattern DIGITS = Pattern.compile("\\d+");
    private static final Pattern TRAILING_PERIOD = Pattern.compile("\\.$");
    private static final BigDecimal MAX_AMOUNT_PESOS = BigDecimal.valueOf(1_000_000);
    private static final BigDecimal MAX_QUANTITY = BigDecimal.valueOf(1_000_000);
    private static final int CENT_DECIMALS = 2;
    private static final int MILLI_DECIMALS = 3;
    private static final int NO_DECIMALS = 0;
    private static final String NOTHING = "";

    private final ImportHeader header;
    private final SpreadsheetRow row;
    private final List<ImportIssue> issues = new ArrayList<>();

    private ImportRowParser(ImportHeader header, SpreadsheetRow row) {
        this.header = header;
        this.row = row;
    }

    static ParsedRow parse(ImportHeader header, SpreadsheetRow row) {
        return new ImportRowParser(header, row).parse();
    }

    private ParsedRow parse() {
        String name = NameNormalizer.clean(text(ImportColumn.NAME));
        if (name.isEmpty()) {
            addIssue(ImportColumn.NAME, ImportIssueKind.REQUIRED_MISSING, NOTHING);
        }
        String barcode = parseBarcode();
        Optional<SaleUnit> saleUnit = parseSaleUnit();
        ProductDraft draft = new ProductDraft(
                name,
                barcode,
                saleUnit.orElse(SaleUnit.PIECE),
                NameNormalizer.clean(text(ImportColumn.CATEGORY)),
                NameNormalizer.clean(text(ImportColumn.SUPPLIER)),
                parseSalePriceCents(),
                toScaled(readNumber(ImportColumn.COST, MAX_AMOUNT_PESOS), CENT_DECIMALS),
                parseQuantityMilli(ImportColumn.INITIAL_STOCK, saleUnit),
                parseQuantityMilli(ImportColumn.MINIMUM_STOCK, saleUnit),
                NOTHING);
        return new ParsedRow(row.rowNumber(), draft, text(ImportColumn.IMAGE), issues);
    }

    private String text(ImportColumn column) {
        return header.cell(row, column);
    }

    private void addIssue(ImportColumn column, ImportIssueKind kind, String detail) {
        issues.add(new ImportIssue(column, kind, detail));
    }

    private String parseBarcode() {
        String barcode = text(ImportColumn.BARCODE);
        if (!barcode.isEmpty() && !DIGITS.matcher(barcode).matches()) {
            addIssue(ImportColumn.BARCODE, ImportIssueKind.BARCODE_NOT_DIGITS, barcode);
        }
        return barcode;
    }

    private Optional<SaleUnit> parseSaleUnit() {
        String unitText = text(ImportColumn.SALE_UNIT);
        String foldedUnit = TRAILING_PERIOD.matcher(SearchText.fold(unitText)).replaceAll(NOTHING);
        Optional<SaleUnit> saleUnit = Optional.empty();
        if (PIECE_WORDS.contains(foldedUnit)) {
            saleUnit = Optional.of(SaleUnit.PIECE);
        } else if (KILOGRAM_WORDS.contains(foldedUnit)) {
            saleUnit = Optional.of(SaleUnit.KILOGRAM);
        } else {
            addIssue(ImportColumn.SALE_UNIT, ImportIssueKind.UNKNOWN_UNIT, unitText);
        }
        return saleUnit;
    }

    private long parseSalePriceCents() {
        int issueCount = issues.size();
        long priceCents = toScaled(readNumber(ImportColumn.SALE_PRICE, MAX_AMOUNT_PESOS), CENT_DECIMALS);
        if (issues.size() == issueCount && priceCents <= 0) {
            addIssue(ImportColumn.SALE_PRICE, ImportIssueKind.NOT_POSITIVE, text(ImportColumn.SALE_PRICE));
        }
        return priceCents;
    }

    private long parseQuantityMilli(ImportColumn column, Optional<SaleUnit> saleUnit) {
        BigDecimal quantity = readNumber(column, MAX_QUANTITY);
        boolean isSoldByPiece = saleUnit.filter(unit -> unit == SaleUnit.PIECE).isPresent();
        if (isSoldByPiece && quantity.stripTrailingZeros().scale() > NO_DECIMALS) {
            addIssue(column, ImportIssueKind.NOT_WHOLE, text(column));
        }
        return toScaled(quantity, MILLI_DECIMALS);
    }

    private BigDecimal readNumber(ImportColumn column, BigDecimal maximum) {
        String numberText = text(column);
        Optional<BigDecimal> number = ImportNumbers.parse(numberText);
        BigDecimal value = BigDecimal.ZERO;
        if (numberText.isEmpty() && column.isRequired()) {
            addIssue(column, ImportIssueKind.REQUIRED_MISSING, NOTHING);
        } else if (!numberText.isEmpty() && number.isEmpty()) {
            addIssue(column, ImportIssueKind.NOT_A_NUMBER, numberText);
        } else if (number.isPresent() && number.get().signum() < 0) {
            addIssue(column, ImportIssueKind.NEGATIVE, numberText);
        } else if (number.isPresent() && number.get().compareTo(maximum) > 0) {
            addIssue(column, ImportIssueKind.TOO_LARGE, numberText);
        } else {
            value = number.orElse(BigDecimal.ZERO);
        }
        return value;
    }

    private static long toScaled(BigDecimal value, int decimals) {
        return value.movePointRight(decimals).setScale(NO_DECIMALS, RoundingMode.HALF_UP).longValueExact();
    }
}
