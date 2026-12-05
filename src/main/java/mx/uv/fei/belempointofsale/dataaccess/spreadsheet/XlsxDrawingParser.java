package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.util.ArrayList;
import java.util.List;

import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;


final class XlsxDrawingParser {

    private static final String TWO_CELL_ANCHOR_ELEMENT = "twoCellAnchor";
    private static final String ONE_CELL_ANCHOR_ELEMENT = "oneCellAnchor";
    private static final String FROM_ELEMENT = "from";
    private static final String TO_ELEMENT = "to";
    private static final String ROW_ELEMENT = "row";
    private static final String ROW_OFFSET_ELEMENT = "rowOff";
    private static final String BLIP_ELEMENT = "blip";
    private static final String EMBED_ATTRIBUTE = "embed";
    private static final int NO_ROW = -1;
    private static final int FIRST_ROW_NUMBER = 1;
    private static final long NO_OFFSET = 0;
    private static final int ONE_ROW = 1;

    private final XMLStreamReader reader;
    private final List<XlsxAnchoredPicture> pictures = new ArrayList<>();
    private String corner = FROM_ELEMENT;
    private int firstRowIndex = NO_ROW;
    private int lastRowIndex = NO_ROW;
    private long lastRowOffset = NO_OFFSET;
    private String relationshipId;

    XlsxDrawingParser(XMLStreamReader reader) {
        this.reader = reader;
    }

    List<XlsxAnchoredPicture> parsePictures() throws XMLStreamException {
        while (reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.START_ELEMENT) {
                onStart(reader.getLocalName());
            } else if (event == XMLStreamConstants.END_ELEMENT && isAnchor(reader.getLocalName())) {
                finishAnchor();
            }
        }
        return List.copyOf(pictures);
    }

    private void onStart(String elementName) throws XMLStreamException {
        switch (elementName) {
            case TWO_CELL_ANCHOR_ELEMENT, ONE_CELL_ANCHOR_ELEMENT -> startAnchor();
            case FROM_ELEMENT, TO_ELEMENT -> corner = elementName;
            case ROW_ELEMENT -> readRow();
            case ROW_OFFSET_ELEMENT -> readRowOffset();
            case BLIP_ELEMENT -> readBlip();
            default -> {
            }
        }
    }

    private void startAnchor() {
        corner = FROM_ELEMENT;
        firstRowIndex = NO_ROW;
        lastRowIndex = NO_ROW;
        lastRowOffset = NO_OFFSET;
        relationshipId = null;
    }

    private void readRow() throws XMLStreamException {
        int rowIndex = Integer.parseInt(reader.getElementText().trim());
        if (corner.equals(FROM_ELEMENT)) {
            firstRowIndex = rowIndex;
        } else {
            lastRowIndex = rowIndex;
        }
    }

    private void readRowOffset() throws XMLStreamException {
        long offset = Long.parseLong(reader.getElementText().trim());
        if (corner.equals(TO_ELEMENT)) {
            lastRowOffset = offset;
        }
    }

    private void readBlip() {
        if (relationshipId == null) {
            relationshipId = XlsxPackage.relationshipAttribute(reader, EMBED_ATTRIBUTE);
        }
    }

    private void finishAnchor() {
        if (relationshipId != null && firstRowIndex != NO_ROW) {
            int lastCoveredRowIndex = lastRowOffset == NO_OFFSET ? lastRowIndex - ONE_ROW : lastRowIndex;
            pictures.add(new XlsxAnchoredPicture(
                    firstRowIndex + FIRST_ROW_NUMBER, lastCoveredRowIndex > firstRowIndex, relationshipId));
        }
        relationshipId = null;
    }

    private static boolean isAnchor(String elementName) {
        return elementName.equals(TWO_CELL_ANCHOR_ELEMENT) || elementName.equals(ONE_CELL_ANCHOR_ELEMENT);
    }
}
