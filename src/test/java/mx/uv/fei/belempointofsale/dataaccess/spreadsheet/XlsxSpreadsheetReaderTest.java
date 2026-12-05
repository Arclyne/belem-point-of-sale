package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;
import mx.uv.fei.belempointofsale.dto.SpreadsheetSheet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class XlsxSpreadsheetReaderTest {

    private static final String WORKBOOK_XML = """
            <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" \
            xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">\
            <sheets><sheet name="Hoja1" sheetId="1" r:id="rId7"/></sheets></workbook>""";
    private static final String RELATIONS_XML = """
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">\
            <Relationship Id="rId7" Type="worksheet" Target="worksheets/sheet1.xml"/></Relationships>""";
    private static final String SHARED_STRINGS_XML = """
            <sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">\
            <si><t>Nombre</t></si><si><r><t>Leche </t></r><r><t>Lala</t></r><rPh><t>x</t></rPh></si></sst>""";
    private static final String SHEET_XML = """
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>\
            <row r="1"><c r="A1" t="s"><v>0</v></c><c r="C1" t="inlineStr"><is><t>Precio</t></is></c></row>\
            <row r="2"><c r="A2" s="1"/></row>\
            <row r="4"><c r="A4" t="s"><v>1</v></c><c r="B4"><v>7.501055300075E12</v></c>\
            <c r="C4"><v>25.499999999999996</v></c></row>\
            </sheetData></worksheet>""";

    @TempDir
    Path temporaryDirectory;

    @Test
    void readFirstSheet_TemplateWrittenByTheApp_ReturnsItsRows() throws DataAccessException {
        Path file = temporaryDirectory.resolve("plantilla.xlsx");
        new XlsxSpreadsheetWriter().write(file, List.of(
                new SpreadsheetSheet("Productos", List.of(List.of("Nombre", "Código"), List.of("Pan & café", "")),
                        Set.of(1)),
                new SpreadsheetSheet("Instrucciones", List.of(List.of("Otra hoja")), Set.of())));

        List<SpreadsheetRow> rows = new XlsxSpreadsheetReader().readFirstSheet(file);

        assertEquals(List.of(List.of("Nombre", "Código"), List.of("Pan & café", "")),
                rows.stream().map(SpreadsheetRow::cells).toList());
    }

    @Test
    void readFirstSheet_SharedStringsAndNumbers_ReturnsPlainTexts() throws IOException, DataAccessException {
        Path file = writeWorkbook(Map.of(
                "xl/workbook.xml", WORKBOOK_XML,
                "xl/_rels/workbook.xml.rels", RELATIONS_XML,
                "xl/sharedStrings.xml", SHARED_STRINGS_XML,
                "xl/worksheets/sheet1.xml", SHEET_XML));

        List<SpreadsheetRow> rows = new XlsxSpreadsheetReader().readFirstSheet(file);

        assertEquals(List.of(
                new SpreadsheetRow(1, List.of("Nombre", "", "Precio")),
                new SpreadsheetRow(4, List.of("Leche Lala", "7501055300075", "25.5"))), rows);
    }

    @Test
    void readFirstSheet_NotAWorkbook_ThrowsDataAccessException() throws IOException {
        Path file = temporaryDirectory.resolve("productos.xlsx");
        Files.writeString(file, "Nombre,Precio\nPan,5\n");

        assertThrows(DataAccessException.class, () -> new XlsxSpreadsheetReader().readFirstSheet(file));
    }

    @Test
    void readFirstSheet_ZipWithoutWorkbook_ThrowsDataAccessException() throws IOException {
        Path file = writeWorkbook(Map.of("word/document.xml", "<document/>"));

        assertThrows(DataAccessException.class, () -> new XlsxSpreadsheetReader().readFirstSheet(file));
    }

    private Path writeWorkbook(Map<String, String> entries) throws IOException {
        Path file = temporaryDirectory.resolve("libro.xlsx");
        try (OutputStream fileStream = Files.newOutputStream(file);
             ZipOutputStream zip = new ZipOutputStream(fileStream)) {
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return file;
    }
}
