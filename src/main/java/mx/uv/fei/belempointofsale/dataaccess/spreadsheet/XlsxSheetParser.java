package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipException;

import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;


final class XlsxSheetParser {

    private static final String ROW_ELEMENT = "row";
    private static final String CELL_ELEMENT = "c";
    private static final String VALUE_ELEMENT = "v";
    private static final String TEXT_ELEMENT = "t";
    private static final String REFERENCE_ATTRIBUTE = "r";
    private static final String TYPE_ATTRIBUTE = "t";
    private static final String VALUE_METADATA_ATTRIBUTE = "vm";
    private static final String SHARED_STRING_TYPE = "s";
    private static final String ERROR_TYPE = "e";
    private static final String NUMBER_TYPE = "n";
    private static final String EMPTY_CELL = "";
    private static final int EXCEL_SIGNIFICANT_DIGITS = 15;
    private static final int LETTER_COUNT = 26;
    private static final char FIRST_LETTER = 'A';
    private static final int FIRST_LETTER_VALUE = 1;
    private static final int NO_ROW = 0;
    private static final int NO_COLUMN = -1;
    private static final String BAD_SHARED_STRING_MESSAGE = "The sheet refers to a missing shared string ";

    private final XMLStreamReader reader;
    private final List<String> sharedStrings;
    private final List<SpreadsheetRow> rows = new ArrayList<>();
    private final List<XlsxPictureCell> pictureCells = new ArrayList<>();
    private final Map<Integer, String> rowCells = new TreeMap<>();
    private final StringBuilder cellText = new StringBuilder();
    private int rowNumber = NO_ROW;
    private int columnIndex = NO_COLUMN;
    private String cellType = NUMBER_TYPE;
    private String valueMetadataNumber;

    XlsxSheetParser(XMLStreamReader reader, List<String> sharedStrings) {
        this.reader = reader;
        this.sharedStrings = sharedStrings;
    }

    XlsxSheetContent parseSheet() throws XMLStreamException, ZipException {
        while (reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.START_ELEMENT) {
                onStart(reader.getLocalName());
            } else if (event == XMLStreamConstants.END_ELEMENT) {
                onEnd(reader.getLocalName());
            }
        }
        return new XlsxSheetContent(rows, pictureCells);
    }

    private void onStart(String elementName) throws XMLStreamException {
        switch (elementName) {
            case ROW_ELEMENT -> startRow();
            case CELL_ELEMENT -> startCell();
            case VALUE_ELEMENT, TEXT_ELEMENT -> cellText.append(reader.getElementText());
            default -> {
            }
        }
    }

    private void onEnd(String elementName) throws ZipException {
        switch (elementName) {
            case CELL_ELEMENT -> finishCell();
            case ROW_ELEMENT -> finishRow();
            default -> {
            }
        }
    }

    private void startRow() {
        String reference = reader.getAttributeValue(null, REFERENCE_ATTRIBUTE);
        rowNumber = reference == null ? rowNumber + 1 : Integer.parseInt(reference);
        columnIndex = NO_COLUMN;
        rowCells.clear();
    }

    private void startCell() {
        String reference = reader.getAttributeValue(null, REFERENCE_ATTRIBUTE);
        String type = reader.getAttributeValue(null, TYPE_ATTRIBUTE);
        columnIndex = reference == null ? columnIndex + 1 : columnIndexOf(reference);
        cellType = type == null ? NUMBER_TYPE : type;
        valueMetadataNumber = reader.getAttributeValue(null, VALUE_METADATA_ATTRIBUTE);
        cellText.setLength(0);
    }

    private void finishCell() throws ZipException {
        boolean isRichValue = valueMetadataNumber != null && cellType.equals(ERROR_TYPE);
        if (isRichValue) {
            pictureCells.add(new XlsxPictureCell(rowNumber, Integer.parseInt(valueMetadataNumber.trim())));
        }
        rowCells.put(columnIndex, isRichValue ? EMPTY_CELL : cellValue());
    }

    private void finishRow() {
        List<String> cells = new ArrayList<>();
        rowCells.forEach((index, value) -> fillUpTo(cells, index, value));
        SpreadsheetRow row = new SpreadsheetRow(rowNumber, cells);
        if (!row.isBlank()) {
            rows.add(row);
        }
    }

    private static void fillUpTo(List<String> cells, int index, String value) {
        while (cells.size() < index) {
            cells.add(EMPTY_CELL);
        }
        cells.add(value);
    }

    private String cellValue() throws ZipException {
        String rawText = cellText.toString();
        String value = rawText;
        if (cellType.equals(SHARED_STRING_TYPE)) {
            value = sharedString(rawText);
        } else if (cellType.equals(NUMBER_TYPE)) {
            value = plainNumber(rawText);
        }
        return value;
    }

    private String sharedString(String rawIndex) throws ZipException {
        int index = Integer.parseInt(rawIndex.trim());
        if (index < 0 || index >= sharedStrings.size()) {
            throw new ZipException(BAD_SHARED_STRING_MESSAGE + index);
        }
        return sharedStrings.get(index);
    }

    private static String plainNumber(String rawNumber) {
        String plainNumber = rawNumber;
        try {
            plainNumber = new BigDecimal(rawNumber.trim())
                    .round(new MathContext(EXCEL_SIGNIFICANT_DIGITS))
                    .stripTrailingZeros()
                    .toPlainString();
        } catch (NumberFormatException _) {
            plainNumber = rawNumber;
        }
        return plainNumber;
    }

    private static int columnIndexOf(String reference) {
        int column = 0;
        int position = 0;
        while (position < reference.length() && Character.isLetter(reference.charAt(position))) {
            column = column * LETTER_COUNT + (Character.toUpperCase(reference.charAt(position)) - FIRST_LETTER + FIRST_LETTER_VALUE);
            position++;
        }
        return column - FIRST_LETTER_VALUE;
    }
}
