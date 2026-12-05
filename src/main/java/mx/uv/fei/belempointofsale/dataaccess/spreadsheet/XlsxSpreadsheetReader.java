package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;


public final class XlsxSpreadsheetReader implements SpreadsheetReader {

    private static final String WORKBOOK_ENTRY = "xl/workbook.xml";
    private static final String WORKBOOK_RELATIONS_ENTRY = "xl/_rels/workbook.xml.rels";
    private static final String SHARED_STRINGS_ENTRY = "xl/sharedStrings.xml";
    private static final String WORKBOOK_FOLDER = "xl/";
    private static final String ABSOLUTE_PREFIX = "/";
    private static final String SHEET_ELEMENT = "sheet";
    private static final String RELATIONSHIP_ELEMENT = "Relationship";
    private static final String SHARED_STRING_ELEMENT = "si";
    private static final String PHONETIC_ELEMENT = "rPh";
    private static final String TEXT_ELEMENT = "t";
    private static final String ID_ATTRIBUTE = "id";
    private static final String RELATIONSHIP_ID_ATTRIBUTE = "Id";
    private static final String TARGET_ATTRIBUTE = "Target";
    private static final String MISSING_PART_MESSAGE = "The spreadsheet has no part ";
    private static final String NO_SHEET_MESSAGE = "The workbook has no sheets";
    private static final String READ_FAILED_MESSAGE = "Could not read the spreadsheet ";

    private final XMLInputFactory xmlInputFactory;

    public XlsxSpreadsheetReader() {
        xmlInputFactory = XMLInputFactory.newFactory();
        xmlInputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        xmlInputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
    }

    @Override
    public List<SpreadsheetRow> readFirstSheet(Path spreadsheetFile) throws DataAccessException {
        List<SpreadsheetRow> rows;
        try (ZipFile workbook = new ZipFile(spreadsheetFile.toFile())) {
            String sheetEntry = findFirstSheetEntry(workbook);
            List<String> sharedStrings = readSharedStrings(workbook);
            try (InputStream sheetStream = openEntry(workbook, sheetEntry)) {
                XMLStreamReader sheetReader = xmlInputFactory.createXMLStreamReader(sheetStream);
                rows = new XlsxSheetParser(sheetReader, sharedStrings).parseRows();
                sheetReader.close();
            }
        } catch (IOException | XMLStreamException | IllegalArgumentException e) {
            throw new DataAccessException(READ_FAILED_MESSAGE + spreadsheetFile, e);
        }
        return rows;
    }

    private String findFirstSheetEntry(ZipFile workbook) throws IOException, XMLStreamException {
        String relationshipId = findFirstSheetRelationshipId(workbook);
        String target = findRelationshipTarget(workbook, relationshipId);
        return target.startsWith(ABSOLUTE_PREFIX) ? target.substring(ABSOLUTE_PREFIX.length()) : WORKBOOK_FOLDER + target;
    }

    private String findFirstSheetRelationshipId(ZipFile workbook) throws IOException, XMLStreamException {
        String relationshipId = null;
        try (InputStream workbookStream = openEntry(workbook, WORKBOOK_ENTRY)) {
            XMLStreamReader reader = xmlInputFactory.createXMLStreamReader(workbookStream);
            while (relationshipId == null && reader.hasNext()) {
                if (reader.next() == XMLStreamConstants.START_ELEMENT && isElement(reader, SHEET_ELEMENT)) {
                    relationshipId = namespacedAttribute(reader, ID_ATTRIBUTE);
                }
            }
            reader.close();
        }
        if (relationshipId == null) {
            throw new ZipException(NO_SHEET_MESSAGE);
        }
        return relationshipId;
    }

    private String findRelationshipTarget(ZipFile workbook, String relationshipId)
            throws IOException, XMLStreamException {
        String target = null;
        try (InputStream relationsStream = openEntry(workbook, WORKBOOK_RELATIONS_ENTRY)) {
            XMLStreamReader reader = xmlInputFactory.createXMLStreamReader(relationsStream);
            while (target == null && reader.hasNext()) {
                if (reader.next() == XMLStreamConstants.START_ELEMENT && isRelationship(reader, relationshipId)) {
                    target = reader.getAttributeValue(null, TARGET_ATTRIBUTE);
                }
            }
            reader.close();
        }
        if (target == null) {
            throw new ZipException(NO_SHEET_MESSAGE);
        }
        return target;
    }

    private List<String> readSharedStrings(ZipFile workbook) throws IOException, XMLStreamException {
        List<String> sharedStrings = new ArrayList<>();
        if (workbook.getEntry(SHARED_STRINGS_ENTRY) != null) {
            try (InputStream stringsStream = openEntry(workbook, SHARED_STRINGS_ENTRY)) {
                XMLStreamReader reader = xmlInputFactory.createXMLStreamReader(stringsStream);
                collectSharedStrings(reader, sharedStrings);
                reader.close();
            }
        }
        return sharedStrings;
    }

    private void collectSharedStrings(XMLStreamReader reader, List<String> sharedStrings) throws XMLStreamException {
        StringBuilder text = new StringBuilder();
        boolean isInPhonetic = false;
        while (reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.START_ELEMENT && isElement(reader, PHONETIC_ELEMENT)) {
                isInPhonetic = true;
            } else if (event == XMLStreamConstants.END_ELEMENT && isElement(reader, PHONETIC_ELEMENT)) {
                isInPhonetic = false;
            } else if (event == XMLStreamConstants.START_ELEMENT && isElement(reader, TEXT_ELEMENT) && !isInPhonetic) {
                text.append(reader.getElementText());
            } else if (event == XMLStreamConstants.END_ELEMENT && isElement(reader, SHARED_STRING_ELEMENT)) {
                sharedStrings.add(text.toString());
                text.setLength(0);
            }
        }
    }

    private InputStream openEntry(ZipFile workbook, String entryName) throws IOException {
        ZipEntry entry = workbook.getEntry(entryName);
        if (entry == null) {
            throw new ZipException(MISSING_PART_MESSAGE + entryName);
        }
        return workbook.getInputStream(entry);
    }

    private boolean isRelationship(XMLStreamReader reader, String relationshipId) {
        return isElement(reader, RELATIONSHIP_ELEMENT)
                && relationshipId.equals(reader.getAttributeValue(null, RELATIONSHIP_ID_ATTRIBUTE));
    }

    private static boolean isElement(XMLStreamReader reader, String localName) {
        return reader.getLocalName().equals(localName);
    }

    private static String namespacedAttribute(XMLStreamReader reader, String localName) {
        String value = null;
        for (int index = 0; index < reader.getAttributeCount(); index++) {
            String namespace = reader.getAttributeNamespace(index);
            if (reader.getAttributeLocalName(index).equals(localName) && namespace != null && !namespace.isEmpty()) {
                value = reader.getAttributeValue(index);
            }
        }
        return value;
    }
}
