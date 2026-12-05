package mx.uv.fei.belempointofsale.logic.productimport;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import mx.uv.fei.belempointofsale.dto.SpreadsheetContent;
import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;


public final class ProductImportFile {

    private final Path spreadsheetFile;
    private final ImportHeader header;
    private final SpreadsheetContent products;

    ProductImportFile(Path spreadsheetFile, ImportHeader header, SpreadsheetContent products) {
        this.spreadsheetFile = spreadsheetFile;
        this.header = header;
        this.products = products;
    }

    public boolean namesImageFiles() {
        return products.rows().stream().anyMatch(this::namesImageFile);
    }

    Path spreadsheetFile() {
        return spreadsheetFile;
    }

    ImportHeader header() {
        return header;
    }

    List<SpreadsheetRow> productRows() {
        return products.rows();
    }

    List<SpreadsheetPicture> picturesIn(int rowNumber) {
        return products.pictures().stream().filter(picture -> picture.rowNumber() == rowNumber).toList();
    }

    int unplacedPictureCount() {
        Set<Integer> productRowNumbers =
                products.rows().stream().map(SpreadsheetRow::rowNumber).collect(Collectors.toSet());
        return (int) products.pictures().stream()
                .filter(picture -> !productRowNumbers.contains(picture.rowNumber()))
                .count();
    }

    private boolean namesImageFile(SpreadsheetRow row) {
        return !header.cell(row, ImportColumn.IMAGE).isEmpty() && picturesIn(row.rowNumber()).isEmpty();
    }
}
