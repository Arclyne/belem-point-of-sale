package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetSheet;


public final class XlsxSpreadsheetWriter implements SpreadsheetWriter {

    private static final String CONTENT_TYPES_ENTRY = "[Content_Types].xml";
    private static final String ROOT_RELATIONS_ENTRY = "_rels/.rels";
    private static final String WORKBOOK_ENTRY = "xl/workbook.xml";
    private static final String WORKBOOK_RELATIONS_ENTRY = "xl/_rels/workbook.xml.rels";
    private static final String STYLES_ENTRY = "xl/styles.xml";
    private static final String SHEET_ENTRY = "xl/worksheets/sheet%d.xml";
    private static final String CONTENT_TYPES_XML = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">\
            <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>\
            <Default Extension="xml" ContentType="application/xml"/>\
            <Override PartName="/xl/workbook.xml" \
            ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>\
            <Override PartName="/xl/styles.xml" \
            ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>\
            %s</Types>""";
    private static final String SHEET_CONTENT_TYPE = """
            <Override PartName="/xl/worksheets/sheet%d.xml" \
            ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""";
    private static final String ROOT_RELATIONS_XML = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">\
            <Relationship Id="rId1" \
            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" \
            Target="xl/workbook.xml"/></Relationships>""";
    private static final String WORKBOOK_RELATIONS_XML = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">\
            %s<Relationship Id="rIdStyles" \
            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" \
            Target="styles.xml"/></Relationships>""";
    private static final String SHEET_RELATION = """
            <Relationship Id="rId%d" \
            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" \
            Target="worksheets/sheet%d.xml"/>""";
    private static final String STYLES_XML = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">\
            <fonts count="2"><font><sz val="11"/><name val="Calibri"/></font>\
            <font><b/><sz val="11"/><name val="Calibri"/></font></fonts>\
            <fills count="2"><fill><patternFill patternType="none"/></fill>\
            <fill><patternFill patternType="gray125"/></fill></fills>\
            <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>\
            <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>\
            <cellXfs count="3"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>\
            <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>\
            <xf numFmtId="49" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/></cellXfs>\
            <cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles>\
            </styleSheet>""";
    private static final String SPREADSHEET_NAMESPACE = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
    private static final String RELATIONSHIPS_NAMESPACE =
            "http://schemas.openxmlformats.org/officeDocument/2006/relationships";
    private static final String RELATIONSHIPS_PREFIX = "r";
    private static final String XML_ENCODING = "UTF-8";
    private static final String XML_VERSION = "1.0";
    private static final String RELATIONSHIP_ID = "rId%d";
    private static final String HEADER_STYLE = "1";
    private static final String TEXT_STYLE = "2";
    private static final String TRUE_FLAG = "1";
    private static final String INLINE_STRING_TYPE = "inlineStr";
    private static final String FROZEN_PANE_STATE = "frozen";
    private static final String BELOW_HEADER_CELL = "A2";
    private static final String BOTTOM_LEFT_PANE = "bottomLeft";
    private static final String HEADER_ROWS = "1";
    private static final String FIRST_VIEW = "0";
    private static final int FIRST_SHEET_NUMBER = 1;
    private static final int HEADER_ROW_INDEX = 0;
    private static final int MIN_COLUMN_WIDTH = 14;
    private static final int MAX_COLUMN_WIDTH = 90;
    private static final int COLUMN_WIDTH_PADDING = 4;
    private static final int LETTER_COUNT = 26;
    private static final char FIRST_LETTER = 'A';
    private static final String ACTIVE_PANE_XML_NAME = "activePane";
    private static final String C_XML_NAME = "c";
    private static final String COL_XML_NAME = "col";
    private static final String COLS_XML_NAME = "cols";
    private static final String CUSTOM_WIDTH_XML_NAME = "customWidth";
    private static final String ID_XML_NAME = "id";
    private static final String IS_XML_NAME = "is";
    private static final String MAX_XML_NAME = "max";
    private static final String MIN_XML_NAME = "min";
    private static final String NAME_XML_NAME = "name";
    private static final String PANE_XML_NAME = "pane";
    private static final String R_XML_NAME = "r";
    private static final String ROW_XML_NAME = "row";
    private static final String S_XML_NAME = "s";
    private static final String SHEET_XML_NAME = "sheet";
    private static final String SHEET_DATA_XML_NAME = "sheetData";
    private static final String SHEET_ID_XML_NAME = "sheetId";
    private static final String SHEET_VIEW_XML_NAME = "sheetView";
    private static final String SHEET_VIEWS_XML_NAME = "sheetViews";
    private static final String SHEETS_XML_NAME = "sheets";
    private static final String STATE_XML_NAME = "state";
    private static final String STYLE_XML_NAME = "style";
    private static final String T_XML_NAME = "t";
    private static final String TOP_LEFT_CELL_XML_NAME = "topLeftCell";
    private static final String WIDTH_XML_NAME = "width";
    private static final String WORKBOOK_XML_NAME = "workbook";
    private static final String WORKBOOK_VIEW_ID_XML_NAME = "workbookViewId";
    private static final String WORKSHEET_XML_NAME = "worksheet";
    private static final String Y_SPLIT_XML_NAME = "ySplit";
    private static final String WRITE_FAILED_MESSAGE = "Could not write the spreadsheet ";

    private final XMLOutputFactory xmlOutputFactory = XMLOutputFactory.newFactory();

    @Override
    public void write(Path spreadsheetFile, List<SpreadsheetSheet> sheets) throws DataAccessException {
        try (OutputStream fileStream = Files.newOutputStream(spreadsheetFile);
             ZipOutputStream zip = new ZipOutputStream(fileStream)) {
            writeText(zip, CONTENT_TYPES_ENTRY, String.format(CONTENT_TYPES_XML, sheetParts(sheets, SHEET_CONTENT_TYPE)));
            writeText(zip, ROOT_RELATIONS_ENTRY, ROOT_RELATIONS_XML);
            writeText(zip, WORKBOOK_RELATIONS_ENTRY, String.format(WORKBOOK_RELATIONS_XML, sheetParts(sheets, SHEET_RELATION)));
            writeText(zip, STYLES_ENTRY, STYLES_XML);
            zip.putNextEntry(new ZipEntry(WORKBOOK_ENTRY));
            writeWorkbook(zip, sheets);
            zip.closeEntry();
            for (int index = 0; index < sheets.size(); index++) {
                zip.putNextEntry(new ZipEntry(String.format(SHEET_ENTRY, index + FIRST_SHEET_NUMBER)));
                writeSheet(zip, sheets.get(index));
                zip.closeEntry();
            }
        } catch (IOException | XMLStreamException e) {
            throw new DataAccessException(WRITE_FAILED_MESSAGE + spreadsheetFile, e);
        }
    }

    private static String sheetParts(List<SpreadsheetSheet> sheets, String partTemplate) {
        StringBuilder parts = new StringBuilder();
        for (int number = FIRST_SHEET_NUMBER; number <= sheets.size(); number++) {
            parts.append(String.format(partTemplate, number, number));
        }
        return parts.toString();
    }

    private static void writeText(ZipOutputStream zip, String entryName, String text) throws IOException {
        zip.putNextEntry(new ZipEntry(entryName));
        zip.write(text.getBytes(XML_ENCODING));
        zip.closeEntry();
    }

    private void writeWorkbook(OutputStream stream, List<SpreadsheetSheet> sheets) throws XMLStreamException {
        XMLStreamWriter writer = xmlOutputFactory.createXMLStreamWriter(stream, XML_ENCODING);
        writer.writeStartDocument(XML_ENCODING, XML_VERSION);
        writer.writeStartElement(WORKBOOK_XML_NAME);
        writer.writeDefaultNamespace(SPREADSHEET_NAMESPACE);
        writer.writeNamespace(RELATIONSHIPS_PREFIX, RELATIONSHIPS_NAMESPACE);
        writer.writeStartElement(SHEETS_XML_NAME);
        for (int index = 0; index < sheets.size(); index++) {
            int number = index + FIRST_SHEET_NUMBER;
            writer.writeEmptyElement(SHEET_XML_NAME);
            writer.writeAttribute(NAME_XML_NAME, sheets.get(index).name());
            writer.writeAttribute(SHEET_ID_XML_NAME, String.valueOf(number));
            writer.writeAttribute(RELATIONSHIPS_PREFIX, RELATIONSHIPS_NAMESPACE, ID_XML_NAME, String.format(RELATIONSHIP_ID, number));
        }
        writer.writeEndElement();
        writer.writeEndElement();
        writer.writeEndDocument();
        writer.flush();
    }

    private void writeSheet(OutputStream stream, SpreadsheetSheet sheet) throws XMLStreamException {
        XMLStreamWriter writer = xmlOutputFactory.createXMLStreamWriter(stream, XML_ENCODING);
        writer.writeStartDocument(XML_ENCODING, XML_VERSION);
        writer.writeStartElement(WORKSHEET_XML_NAME);
        writer.writeDefaultNamespace(SPREADSHEET_NAMESPACE);
        writeFrozenHeader(writer);
        writeColumns(writer, sheet);
        writer.writeStartElement(SHEET_DATA_XML_NAME);
        for (int rowIndex = 0; rowIndex < sheet.rows().size(); rowIndex++) {
            writeRow(writer, sheet.rows().get(rowIndex), rowIndex);
        }
        writer.writeEndElement();
        writer.writeEndElement();
        writer.writeEndDocument();
        writer.flush();
    }

    private static void writeFrozenHeader(XMLStreamWriter writer) throws XMLStreamException {
        writer.writeStartElement(SHEET_VIEWS_XML_NAME);
        writer.writeStartElement(SHEET_VIEW_XML_NAME);
        writer.writeAttribute(WORKBOOK_VIEW_ID_XML_NAME, FIRST_VIEW);
        writer.writeEmptyElement(PANE_XML_NAME);
        writer.writeAttribute(Y_SPLIT_XML_NAME, HEADER_ROWS);
        writer.writeAttribute(TOP_LEFT_CELL_XML_NAME, BELOW_HEADER_CELL);
        writer.writeAttribute(ACTIVE_PANE_XML_NAME, BOTTOM_LEFT_PANE);
        writer.writeAttribute(STATE_XML_NAME, FROZEN_PANE_STATE);
        writer.writeEndElement();
        writer.writeEndElement();
    }

    private static void writeColumns(XMLStreamWriter writer, SpreadsheetSheet sheet) throws XMLStreamException {
        int columnCount = sheet.rows().stream().mapToInt(List::size).max().orElse(0);
        if (columnCount > 0) {
            writer.writeStartElement(COLS_XML_NAME);
            for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {
                String columnNumber = String.valueOf(columnIndex + FIRST_SHEET_NUMBER);
                writer.writeEmptyElement(COL_XML_NAME);
                writer.writeAttribute(MIN_XML_NAME, columnNumber);
                writer.writeAttribute(MAX_XML_NAME, columnNumber);
                writer.writeAttribute(WIDTH_XML_NAME, String.valueOf(columnWidth(sheet, columnIndex)));
                writer.writeAttribute(CUSTOM_WIDTH_XML_NAME, TRUE_FLAG);
                if (sheet.textColumnIndexes().contains(columnIndex)) {
                    writer.writeAttribute(STYLE_XML_NAME, TEXT_STYLE);
                }
            }
            writer.writeEndElement();
        }
    }

    private static int columnWidth(SpreadsheetSheet sheet, int columnIndex) {
        int longestText = sheet.rows().stream()
                .filter(row -> columnIndex < row.size())
                .mapToInt(row -> row.get(columnIndex).length())
                .max()
                .orElse(0);
        return Math.clamp(longestText + COLUMN_WIDTH_PADDING, MIN_COLUMN_WIDTH, MAX_COLUMN_WIDTH);
    }

    private static void writeRow(XMLStreamWriter writer, List<String> cells, int rowIndex) throws XMLStreamException {
        String rowNumber = String.valueOf(rowIndex + FIRST_SHEET_NUMBER);
        writer.writeStartElement(ROW_XML_NAME);
        writer.writeAttribute(R_XML_NAME, rowNumber);
        for (int columnIndex = 0; columnIndex < cells.size(); columnIndex++) {
            writer.writeStartElement(C_XML_NAME);
            writer.writeAttribute(R_XML_NAME, columnLetters(columnIndex) + rowNumber);
            writer.writeAttribute(T_XML_NAME, INLINE_STRING_TYPE);
            if (rowIndex == HEADER_ROW_INDEX) {
                writer.writeAttribute(S_XML_NAME, HEADER_STYLE);
            }
            writer.writeStartElement(IS_XML_NAME);
            writer.writeStartElement(T_XML_NAME);
            writer.writeCharacters(cells.get(columnIndex));
            writer.writeEndElement();
            writer.writeEndElement();
            writer.writeEndElement();
        }
        writer.writeEndElement();
    }

    private static String columnLetters(int columnIndex) {
        StringBuilder letters = new StringBuilder();
        int remaining = columnIndex + FIRST_SHEET_NUMBER;
        while (remaining > 0) {
            int letterIndex = (remaining - FIRST_SHEET_NUMBER) % LETTER_COUNT;
            letters.insert(0, (char) (FIRST_LETTER + letterIndex));
            remaining = (remaining - FIRST_SHEET_NUMBER) / LETTER_COUNT;
        }
        return letters.toString();
    }
}
