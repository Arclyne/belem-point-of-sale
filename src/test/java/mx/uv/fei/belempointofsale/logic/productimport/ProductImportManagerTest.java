package mx.uv.fei.belempointofsale.logic.productimport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetReader;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetWriter;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;
import mx.uv.fei.belempointofsale.dto.SpreadsheetSheet;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class ProductImportManagerTest {

    private static final List<String> HEADERS = List.of(
            "Nombre *", "Código de barras", "Unidad", "Precio de venta *", "Costo", "Existencias",
            "Mínimo de existencias", "Categoría", "Proveedor");
    private static final String COLA_BARCODE = "7501055300075";
    private static final String MILK_BARCODE = "7501000111206";
    private static final long COLA_PRICE_CENTS = 1800;
    private static final long COLA_COST_CENTS = 1300;

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private ProductImportManager importManager;

    @BeforeEach
    void createImportManager() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        importManager = new ProductImportManager(
                new XlsxSpreadsheetReader(), new XlsxSpreadsheetWriter(), store.productDAO());
    }

    @Test
    void importProducts_ValidRows_SavesEveryField()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("Coca-Cola 600 ml", COLA_BARCODE, "pieza", "$18.50", "13.5", "24", "6", "Refrescos", "FEMSA"),
                List.of("Frijol Michigan", "", "Kilo", "37", "", "10.5", "", "Granos", "")));

        ImportReport report = importManager.importProducts(file);

        ProductDTO beans = store.productDAO().findAll().stream()
                .filter(product -> product.name().equals("Frijol Michigan")).findFirst().orElseThrow();
        assertEquals(List.of(2, 3), report.importedProducts().stream().map(ImportedProduct::rowNumber).toList());
        assertEquals(List.of(SaleUnit.KILOGRAM, 3700L, 10_500L, "Granos"),
                List.of(beans.saleUnit(), beans.salePriceCents(), beans.stockMilli(), beans.categoryName()));
    }

    @Test
    void importProducts_RowWithoutNameOrPrice_IsRejectedWithBothIssues()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("", "", "", "", "", "", "", "Abarrotes", ""),
                List.of("Sal La Fina", "", "", "21", "", "", "", "", "")));

        ImportReport report = importManager.importProducts(file);

        assertEquals(List.of(ImportIssueKind.REQUIRED_MISSING, ImportIssueKind.REQUIRED_MISSING),
                report.rejectedRows().getFirst().issues().stream().map(ImportIssue::kind).toList());
        assertEquals(1, store.productDAO().findAll().size());
    }

    @Test
    void importProducts_BadValues_ReportsEachProblem()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("Leche Lala", "75010A", "caja", "26 pesos", "-3", "", "", "", ""),
                List.of("Jabón", "7501055300076", "pieza", "0", "", "2.5", "", "", "")));

        ImportReport report = importManager.importProducts(file);

        assertEquals(List.of(
                        List.of(ImportIssueKind.BARCODE_NOT_DIGITS, ImportIssueKind.UNKNOWN_UNIT,
                                ImportIssueKind.NOT_A_NUMBER, ImportIssueKind.NEGATIVE),
                        List.of(ImportIssueKind.NOT_POSITIVE, ImportIssueKind.NOT_WHOLE,
                                ImportIssueKind.BARCODE_BAD_CHECK_DIGIT)),
                report.rejectedRows().stream().map(row -> row.issues().stream().map(ImportIssue::kind).toList())
                        .toList());
    }

    @Test
    void importProducts_ProductAlreadyInTheApp_IsRejected()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", COLA_PRICE_CENTS, COLA_COST_CENTS));
        Path file = writeProducts(List.of(List.of("coca-cola  600 ML", "", "", "18", "", "", "", "", "")));

        ImportReport report = importManager.importProducts(file);

        assertEquals(new ImportIssue(ImportColumn.NAME, ImportIssueKind.NAME_EXISTS, "Coca-Cola 600 ml"),
                report.rejectedRows().getFirst().issues().getFirst());
    }

    @Test
    void importProducts_RepeatedInTheFile_FirstRowWins()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("Leche Lala", MILK_BARCODE, "", "26", "", "", "", "", ""),
                List.of("Leche Lala entera", MILK_BARCODE, "", "27", "", "", "", "", "")));

        ImportReport report = importManager.importProducts(file);

        assertEquals(new ImportIssue(ImportColumn.BARCODE, ImportIssueKind.BARCODE_REPEATED_IN_FILE, "2"),
                report.rejectedRows().getFirst().issues().getFirst());
    }

    @Test
    void importProducts_MissingColumns_ThrowsWithTheirNames() throws DataAccessException {
        Path file = writeSheet(List.of(List.of("Producto", "Precio"), List.of("Pan", "5")));

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.importProducts(file));

        assertEquals(ImportFileProblem.MISSING_COLUMNS, exception.problem());
    }

    @Test
    void importProducts_UnknownColumn_Throws() throws DataAccessException {
        List<String> headers = new ArrayList<>(HEADERS);
        headers.add("Notas");
        Path file = writeSheet(List.of(headers));

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.importProducts(file));

        assertEquals(List.of("Notas"), exception.columnNames());
    }

    @Test
    void importProducts_OnlyHeaders_ThrowsNoProducts() throws DataAccessException {
        Path file = writeSheet(List.of(HEADERS));

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.importProducts(file));

        assertEquals(ImportFileProblem.NO_PRODUCTS, exception.problem());
    }

    @Test
    void importProducts_NotAnExcelFile_ThrowsUnreadable() throws IOException {
        Path file = temporaryDirectory.resolve("productos.xlsx");
        Files.writeString(file, "Nombre;Precio");

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.importProducts(file));

        assertEquals(ImportFileProblem.UNREADABLE, exception.problem());
    }

    @Test
    void writeTemplate_AnyDestination_HasEveryColumnHeader() throws OperationFailedException, DataAccessException {
        Path file = temporaryDirectory.resolve("plantilla.xlsx");

        importManager.writeTemplate(file);

        SpreadsheetRow headerRow = new XlsxSpreadsheetReader().readFirstSheet(file).getFirst();
        assertEquals(HEADERS, headerRow.cells());
    }

    private Path writeProducts(List<List<String>> productRows) throws DataAccessException {
        List<List<String>> rows = new ArrayList<>();
        rows.add(HEADERS);
        rows.addAll(productRows);
        return writeSheet(rows);
    }

    private Path writeSheet(List<List<String>> rows) throws DataAccessException {
        Path file = temporaryDirectory.resolve("productos.xlsx");
        new XlsxSpreadsheetWriter().write(file, List.of(new SpreadsheetSheet("Productos", rows, Set.of())));
        return file;
    }
}
