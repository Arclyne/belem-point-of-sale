package mx.uv.fei.belempointofsale.logic.productimport;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.SpreadsheetWriter;
import mx.uv.fei.belempointofsale.dto.SpreadsheetSheet;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class ImportTemplateWriter {

    private static final String PRODUCTS_SHEET_NAME = "Productos";
    private static final String INSTRUCTIONS_SHEET_NAME = "Instrucciones";
    private static final String INSTRUCTIONS_COLUMN_HEADER = "Columna";
    private static final String INSTRUCTIONS_TEXT_HEADER = "Cómo llenarla";
    private static final String INSTRUCTIONS_INTRO =
            "Llena una fila por producto en la hoja Productos, sin cambiar los encabezados. Las columnas con * son obligatorias.";
    private static final String NOTHING = "";
    private static final String TEMPLATE_FAILED_MESSAGE = "Could not write the product template";

    private final SpreadsheetWriter spreadsheetWriter;

    public ImportTemplateWriter(SpreadsheetWriter spreadsheetWriter) {
        this.spreadsheetWriter = spreadsheetWriter;
    }

    public void writeTemplate(Path templateFile) throws OperationFailedException {
        try {
            spreadsheetWriter.write(templateFile, List.of(productsSheet(), instructionsSheet()));
        } catch (DataAccessException e) {
            throw new OperationFailedException(TEMPLATE_FAILED_MESSAGE, e);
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
