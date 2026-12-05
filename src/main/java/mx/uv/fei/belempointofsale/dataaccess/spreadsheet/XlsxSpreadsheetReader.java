package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetContent;
import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;


public final class XlsxSpreadsheetReader implements SpreadsheetReader {

    private static final String WORKBOOK_PART = "xl/workbook.xml";
    private static final String SHARED_STRINGS_PART = "xl/sharedStrings.xml";
    private static final String SHEET_ELEMENT = "sheet";
    private static final String SHARED_STRING_ELEMENT = "si";
    private static final String PHONETIC_ELEMENT = "rPh";
    private static final String TEXT_ELEMENT = "t";
    private static final String ID_ATTRIBUTE = "id";
    private static final String NO_SHEET_MESSAGE = "The workbook has no sheets";
    private static final String READ_FAILED_MESSAGE = "Could not read the spreadsheet ";

    private final XMLInputFactory xmlInputFactory;

    public XlsxSpreadsheetReader() {
        xmlInputFactory = XMLInputFactory.newFactory();
        xmlInputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        xmlInputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
    }

    @Override
    public SpreadsheetContent readFirstSheet(Path spreadsheetFile) throws DataAccessException {
        SpreadsheetContent content;
        try (XlsxPackage xlsxPackage = open(spreadsheetFile)) {
            String sheetPart = findFirstSheetPart(xlsxPackage);
            List<String> sharedStrings = readSharedStrings(xlsxPackage);
            XlsxSheetContent sheet = xlsxPackage.parsePart(
                    sheetPart, reader -> new XlsxSheetParser(reader, sharedStrings).parseSheet());
            content = new SpreadsheetContent(
                    sheet.rows(), new XlsxPictureFinder(xlsxPackage).findPictures(sheetPart, sheet.pictureCells()));
        } catch (IOException | XMLStreamException | IllegalArgumentException e) {
            throw new DataAccessException(READ_FAILED_MESSAGE + spreadsheetFile, e);
        }
        return content;
    }

    @Override
    public byte[] readPicture(Path spreadsheetFile, SpreadsheetPicture picture) throws DataAccessException {
        byte[] pictureContent;
        try (XlsxPackage xlsxPackage = open(spreadsheetFile)) {
            pictureContent = xlsxPackage.readPart(picture.partName());
        } catch (IOException e) {
            throw new DataAccessException(READ_FAILED_MESSAGE + spreadsheetFile, e);
        }
        return pictureContent;
    }

    private XlsxPackage open(Path spreadsheetFile) throws IOException {
        return new XlsxPackage(new ZipFile(spreadsheetFile.toFile()), xmlInputFactory);
    }

    private static String findFirstSheetPart(XlsxPackage xlsxPackage) throws IOException, XMLStreamException {
        String relationshipId = xlsxPackage.parsePart(WORKBOOK_PART, XlsxSpreadsheetReader::findFirstSheetRelationshipId);
        return xlsxPackage.relationshipsOf(WORKBOOK_PART).stream()
                .filter(relationship -> relationship.id().equals(relationshipId))
                .map(XlsxRelationship::partName)
                .findFirst()
                .orElseThrow(() -> new ZipException(NO_SHEET_MESSAGE));
    }

    private static String findFirstSheetRelationshipId(XMLStreamReader reader) throws XMLStreamException, ZipException {
        String relationshipId = null;
        while (relationshipId == null && reader.hasNext()) {
            if (reader.next() == XMLStreamConstants.START_ELEMENT && isElement(reader, SHEET_ELEMENT)) {
                relationshipId = XlsxPackage.relationshipAttribute(reader, ID_ATTRIBUTE);
            }
        }
        if (relationshipId == null) {
            throw new ZipException(NO_SHEET_MESSAGE);
        }
        return relationshipId;
    }

    private static List<String> readSharedStrings(XlsxPackage xlsxPackage) throws IOException, XMLStreamException {
        List<String> sharedStrings = List.of();
        if (xlsxPackage.hasPart(SHARED_STRINGS_PART)) {
            sharedStrings = xlsxPackage.parsePart(SHARED_STRINGS_PART, XlsxSpreadsheetReader::collectSharedStrings);
        }
        return sharedStrings;
    }

    private static List<String> collectSharedStrings(XMLStreamReader reader) throws XMLStreamException {
        List<String> sharedStrings = new ArrayList<>();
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
        return sharedStrings;
    }

    private static boolean isElement(XMLStreamReader reader, String localName) {
        return reader.getLocalName().equals(localName);
    }
}
