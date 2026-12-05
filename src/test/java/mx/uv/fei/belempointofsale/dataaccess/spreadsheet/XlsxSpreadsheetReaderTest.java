package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetContent;
import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;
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

    private static final String SHEET_RELATIONS_XML = """
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">\
            <Relationship Id="rId1" \
            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/drawing" \
            Target="../drawings/drawing1.xml"/></Relationships>""";
    private static final String DRAWING_XML = """
            <xdr:wsDr xmlns:xdr="http://schemas.openxmlformats.org/drawingml/2006/spreadsheetDrawing" \
            xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" \
            xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">\
            <xdr:twoCellAnchor><xdr:from><xdr:col>9</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>3</xdr:row>\
            <xdr:rowOff>9525</xdr:rowOff></xdr:from><xdr:to><xdr:col>10</xdr:col><xdr:colOff>0</xdr:colOff>\
            <xdr:row>4</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:to><xdr:pic><xdr:blipFill>\
            <a:blip r:embed="rId1"/></xdr:blipFill></xdr:pic><xdr:clientData/></xdr:twoCellAnchor>\
            <xdr:twoCellAnchor><xdr:from><xdr:col>9</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>5</xdr:row>\
            <xdr:rowOff>0</xdr:rowOff></xdr:from><xdr:to><xdr:col>10</xdr:col><xdr:colOff>0</xdr:colOff>\
            <xdr:row>7</xdr:row><xdr:rowOff>4000</xdr:rowOff></xdr:to><xdr:pic><xdr:blipFill>\
            <a:blip r:embed="rId2"/></xdr:blipFill></xdr:pic><xdr:clientData/></xdr:twoCellAnchor>\
            <xdr:oneCellAnchor><xdr:from><xdr:col>9</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>8</xdr:row>\
            <xdr:rowOff>0</xdr:rowOff></xdr:from><xdr:ext cx="100" cy="100"/><xdr:sp/><xdr:clientData/>\
            </xdr:oneCellAnchor></xdr:wsDr>""";
    private static final String DRAWING_RELATIONS_XML = """
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">\
            <Relationship Id="rId1" Type="image" Target="../media/image1.png"/>\
            <Relationship Id="rId2" Type="image" Target="/xl/media/image2.jpeg"/></Relationships>""";
    private static final String PICTURE_CELL_SHEET_XML = """
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>\
            <row r="1"><c r="A1" t="inlineStr"><is><t>Nombre</t></is></c></row>\
            <row r="2"><c r="A2" t="inlineStr"><is><t>Pan</t></is></c><c r="B2" t="e" vm="2"><v>#VALUE!</v></c></row>\
            </sheetData></worksheet>""";
    private static final String METADATA_XML = """
            <metadata xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" \
            xmlns:xlrd="http://schemas.microsoft.com/office/spreadsheetml/2017/richdata">\
            <metadataTypes count="1"><metadataType name="XLRICHVALUE"/></metadataTypes>\
            <futureMetadata name="XLRICHVALUE" count="2">\
            <bk><extLst><ext uri="{3e2802c4}"><xlrd:rvb i="0"/></ext></extLst></bk>\
            <bk><extLst><ext uri="{3e2802c4}"><xlrd:rvb i="1"/></ext></extLst></bk></futureMetadata>\
            <valueMetadata count="2"><bk><rc t="1" v="0"/></bk><bk><rc t="1" v="1"/></bk></valueMetadata>\
            </metadata>""";
    private static final String RICH_VALUES_XML = """
            <rvData xmlns="http://schemas.microsoft.com/office/spreadsheetml/2017/richdata" count="2">\
            <rv s="0"><v>0</v><v>5</v></rv><rv s="0"><v>1</v><v>5</v></rv></rvData>""";
    private static final String RICH_VALUE_STRUCTURES_XML = """
            <rvStructures xmlns="http://schemas.microsoft.com/office/spreadsheetml/2017/richdata" count="1">\
            <s t="_localImage"><k n="_rvRel:LocalImageIdentifier" t="i"/><k n="CalcOrigin" t="i"/></s>\
            </rvStructures>""";
    private static final String RICH_VALUE_RELATIONS_XML = """
            <richValueRels xmlns="http://schemas.microsoft.com/office/spreadsheetml/2022/richvaluerel" \
            xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">\
            <rel r:id="rId1"/><rel r:id="rId2"/></richValueRels>""";
    private static final String RICH_VALUE_RELATION_TARGETS_XML = """
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">\
            <Relationship Id="rId1" Type="image" Target="../media/image1.png"/>\
            <Relationship Id="rId2" Type="image" Target="../media/image2.png"/></Relationships>""";
    private static final String PICTURE_CONTENT = "second picture";

    @TempDir
    Path temporaryDirectory;

    @Test
    void readFirstSheet_TemplateWrittenByTheApp_ReturnsItsRows() throws DataAccessException {
        Path file = temporaryDirectory.resolve("plantilla.xlsx");
        new XlsxSpreadsheetWriter().write(file, List.of(
                new SpreadsheetSheet("Productos", List.of(List.of("Nombre", "Código"), List.of("Pan & café", "")),
                        Set.of(1)),
                new SpreadsheetSheet("Instrucciones", List.of(List.of("Otra hoja")), Set.of())));

        List<SpreadsheetRow> rows = new XlsxSpreadsheetReader().readFirstSheet(file).rows();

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

        List<SpreadsheetRow> rows = new XlsxSpreadsheetReader().readFirstSheet(file).rows();

        assertEquals(List.of(
                new SpreadsheetRow(1, List.of("Nombre", "", "Precio")),
                new SpreadsheetRow(4, List.of("Leche Lala", "7501055300075", "25.5"))), rows);
    }

    @Test
    void readFirstSheet_PicturesOverTheCells_ReturnsTheRowOfTheirTopCorner() throws IOException, DataAccessException {
        Path file = writeWorkbook(Map.of(
                "xl/workbook.xml", WORKBOOK_XML,
                "xl/_rels/workbook.xml.rels", RELATIONS_XML,
                "xl/sharedStrings.xml", SHARED_STRINGS_XML,
                "xl/worksheets/sheet1.xml", SHEET_XML,
                "xl/worksheets/_rels/sheet1.xml.rels", SHEET_RELATIONS_XML,
                "xl/drawings/drawing1.xml", DRAWING_XML,
                "xl/drawings/_rels/drawing1.xml.rels", DRAWING_RELATIONS_XML,
                "xl/media/image1.png", "first picture",
                "xl/media/image2.jpeg", PICTURE_CONTENT));

        List<SpreadsheetPicture> pictures = new XlsxSpreadsheetReader().readFirstSheet(file).pictures();

        assertEquals(List.of(
                new SpreadsheetPicture(4, false, "xl/media/image1.png"),
                new SpreadsheetPicture(6, true, "xl/media/image2.jpeg")), pictures);
    }

    @Test
    void readFirstSheet_PictureInsideACell_ReturnsItsRowAndLeavesTheCellEmpty()
            throws IOException, DataAccessException {
        Path file = writePictureCellWorkbook();

        SpreadsheetContent content = new XlsxSpreadsheetReader().readFirstSheet(file);

        assertEquals(List.of(new SpreadsheetPicture(2, false, "xl/media/image2.png")), content.pictures());
        assertEquals(List.of("Pan", ""), content.rows().getLast().cells());
    }

    @Test
    void readPicture_PictureFoundInTheSheet_ReturnsItsContent() throws IOException, DataAccessException {
        Path file = writePictureCellWorkbook();
        XlsxSpreadsheetReader reader = new XlsxSpreadsheetReader();
        SpreadsheetPicture picture = reader.readFirstSheet(file).pictures().getFirst();

        byte[] content = reader.readPicture(file, picture);

        assertEquals(PICTURE_CONTENT, new String(content, StandardCharsets.UTF_8));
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

    private Path writePictureCellWorkbook() throws IOException {
        Map<String, String> entries = new HashMap<>(Map.of(
                "xl/workbook.xml", WORKBOOK_XML,
                "xl/_rels/workbook.xml.rels", RELATIONS_XML,
                "xl/worksheets/sheet1.xml", PICTURE_CELL_SHEET_XML,
                "xl/metadata.xml", METADATA_XML,
                "xl/richData/rdrichvalue.xml", RICH_VALUES_XML,
                "xl/richData/rdrichvaluestructure.xml", RICH_VALUE_STRUCTURES_XML,
                "xl/richData/richValueRel.xml", RICH_VALUE_RELATIONS_XML,
                "xl/richData/_rels/richValueRel.xml.rels", RICH_VALUE_RELATION_TARGETS_XML,
                "xl/media/image1.png", "first picture"));
        entries.put("xl/media/image2.png", PICTURE_CONTENT);
        return writeWorkbook(entries);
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
