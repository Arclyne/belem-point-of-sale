package mx.uv.fei.belempointofsale.logic.productimport;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.product.ProductDAO;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.SpreadsheetReader;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.SpreadsheetWriter;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;
import mx.uv.fei.belempointofsale.dto.SpreadsheetSheet;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class ProductImportManager {

    private static final String PRODUCTS_SHEET_NAME = "Productos";
    private static final String INSTRUCTIONS_SHEET_NAME = "Instrucciones";
    private static final String INSTRUCTIONS_COLUMN_HEADER = "Columna";
    private static final String INSTRUCTIONS_TEXT_HEADER = "Cómo llenarla";
    private static final String INSTRUCTIONS_INTRO =
            "Llena una fila por producto en la hoja Productos, sin cambiar los encabezados. Las columnas con * son obligatorias.";
    private static final String NOTHING = "";
    private static final int HEADER_ROW_COUNT = 1;
    private static final String TEMPLATE_FAILED_MESSAGE = "Could not write the product template";
    private static final String LIST_FAILED_MESSAGE = "Could not list the products before importing";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the imported products";

    private final SpreadsheetReader spreadsheetReader;
    private final SpreadsheetWriter spreadsheetWriter;
    private final ProductDAO productDAO;

    public ProductImportManager(
            SpreadsheetReader spreadsheetReader, SpreadsheetWriter spreadsheetWriter, ProductDAO productDAO) {
        this.spreadsheetReader = spreadsheetReader;
        this.spreadsheetWriter = spreadsheetWriter;
        this.productDAO = productDAO;
    }

    public void writeTemplate(Path templateFile) throws OperationFailedException {
        try {
            spreadsheetWriter.write(templateFile, List.of(productsSheet(), instructionsSheet()));
        } catch (DataAccessException e) {
            throw new OperationFailedException(TEMPLATE_FAILED_MESSAGE, e);
        }
    }

    public ImportReport importProducts(Path spreadsheetFile)
            throws InvalidImportFileException, OperationFailedException {
        List<SpreadsheetRow> rows = readRows(spreadsheetFile);
        if (rows.isEmpty()) {
            throw new InvalidImportFileException(ImportFileProblem.EMPTY, List.of());
        }
        ImportHeader header = ImportHeader.of(rows.getFirst());
        List<SpreadsheetRow> productRows = rows.subList(HEADER_ROW_COUNT, rows.size());
        if (productRows.isEmpty()) {
            throw new InvalidImportFileException(ImportFileProblem.NO_PRODUCTS, List.of());
        }
        ImportBatch batch = new ImportBatch(listExistingProducts());
        productRows.forEach(row -> batch.add(ImportRowParser.parse(header, row)));
        saveAccepted(batch);
        return batch.report();
    }

    private List<SpreadsheetRow> readRows(Path spreadsheetFile) throws InvalidImportFileException {
        List<SpreadsheetRow> rows;
        try {
            rows = spreadsheetReader.readFirstSheet(spreadsheetFile);
        } catch (DataAccessException e) {
            throw new InvalidImportFileException(ImportFileProblem.UNREADABLE, e);
        }
        return rows;
    }

    private List<ProductDTO> listExistingProducts() throws OperationFailedException {
        List<ProductDTO> products;
        try {
            products = productDAO.findAll();
        } catch (DataAccessException e) {
            throw new OperationFailedException(LIST_FAILED_MESSAGE, e);
        }
        return products;
    }

    private void saveAccepted(ImportBatch batch) throws OperationFailedException {
        if (!batch.acceptedDrafts().isEmpty()) {
            try {
                productDAO.insertAll(batch.acceptedDrafts());
            } catch (DataAccessException e) {
                throw new OperationFailedException(SAVE_FAILED_MESSAGE, e);
            }
        }
    }

    private static SpreadsheetSheet productsSheet() {
        List<String> headers = new ArrayList<>();
        for (ImportColumn column : ImportColumn.values()) {
            headers.add(column.templateHeader());
        }
        return new SpreadsheetSheet(
                PRODUCTS_SHEET_NAME, List.of(headers), Set.of(ImportColumn.BARCODE.ordinal()));
    }

    private static SpreadsheetSheet instructionsSheet() {
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of(INSTRUCTIONS_COLUMN_HEADER, INSTRUCTIONS_TEXT_HEADER));
        rows.add(List.of(NOTHING, INSTRUCTIONS_INTRO));
        for (ImportColumn column : ImportColumn.values()) {
            rows.add(List.of(column.templateHeader(), column.instructions()));
        }
        return new SpreadsheetSheet(INSTRUCTIONS_SHEET_NAME, rows, Set.of());
    }
}
