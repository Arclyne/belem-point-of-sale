package mx.uv.fei.belempointofsale.logic.productimport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetReader;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetWriter;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class ImportTemplateWriterTest {

    private static final List<String> HEADERS = List.of(
            "Nombre *", "Código de barras", "Unidad", "Precio de venta *", "Costo", "Existencias",
            "Mínimo de existencias", "Categoría", "Proveedor", "Imagen");

    @TempDir
    Path temporaryDirectory;

    @Test
    void writeTemplate_AnyDestination_HasEveryColumnHeader() throws OperationFailedException, DataAccessException {
        Path file = temporaryDirectory.resolve("plantilla.xlsx");

        new ImportTemplateWriter(new XlsxSpreadsheetWriter()).writeTemplate(file);

        SpreadsheetRow headerRow = new XlsxSpreadsheetReader().readFirstSheet(file).rows().getFirst();
        assertEquals(HEADERS, headerRow.cells());
    }
}
