package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;


final class XlsxRichValuePictures {

    private static final String METADATA_PART = "xl/metadata.xml";
    private static final String RICH_VALUES_PART = "xl/richData/rdrichvalue.xml";
    private static final String STRUCTURES_PART = "xl/richData/rdrichvaluestructure.xml";
    private static final String PICTURE_RELATIONS_PART = "xl/richData/richValueRel.xml";
    private static final String RICH_VALUE_TYPE = "XLRICHVALUE";
    private static final String PICTURE_KEY = "_rvRel:LocalImageIdentifier";
    private static final String METADATA_TYPE_ELEMENT = "metadataType";
    private static final String FUTURE_METADATA_ELEMENT = "futureMetadata";
    private static final String VALUE_METADATA_ELEMENT = "valueMetadata";
    private static final String RICH_VALUE_BLOCK_ELEMENT = "rvb";
    private static final String RECORD_ELEMENT = "rc";
    private static final String STRUCTURE_ELEMENT = "s";
    private static final String KEY_ELEMENT = "k";
    private static final String RICH_VALUE_ELEMENT = "rv";
    private static final String VALUE_ELEMENT = "v";
    private static final String RELATION_ELEMENT = "rel";
    private static final String KEY_NAME_ATTRIBUTE = "n";
    private static final String NAME_ATTRIBUTE = "name";
    private static final String INDEX_ATTRIBUTE = "i";
    private static final String TYPE_ATTRIBUTE = "t";
    private static final String VALUE_ATTRIBUTE = "v";
    private static final String STRUCTURE_ATTRIBUTE = "s";
    private static final String ID_ATTRIBUTE = "id";
    private static final int FIRST_NUMBER = 1;
    private static final int NO_INDEX = -1;

    private final XlsxPackage xlsxPackage;
    private final Map<String, String> partNamesById = new HashMap<>();
    private List<Integer> richValueIndexes = List.of();
    private List<Integer> relationIndexes = List.of();
    private List<String> relationIds = List.of();

    private XlsxRichValuePictures(XlsxPackage xlsxPackage) {
        this.xlsxPackage = xlsxPackage;
    }

    static XlsxRichValuePictures read(XlsxPackage xlsxPackage) throws IOException, XMLStreamException {
        XlsxRichValuePictures pictures = new XlsxRichValuePictures(xlsxPackage);
        if (pictures.hasEveryPart()) {
            pictures.readParts();
        }
        return pictures;
    }

    Optional<String> partNameOf(int valueMetadataNumber) {
        return at(richValueIndexes, valueMetadataNumber - FIRST_NUMBER)
                .flatMap(richValueIndex -> at(relationIndexes, richValueIndex))
                .flatMap(relationIndex -> at(relationIds, relationIndex))
                .map(partNamesById::get);
    }

    private boolean hasEveryPart() {
        return xlsxPackage.hasPart(METADATA_PART)
                && xlsxPackage.hasPart(RICH_VALUES_PART)
                && xlsxPackage.hasPart(STRUCTURES_PART)
                && xlsxPackage.hasPart(PICTURE_RELATIONS_PART);
    }

    private void readParts() throws IOException, XMLStreamException {
        List<Integer> pictureKeyPositions =
                xlsxPackage.parsePart(STRUCTURES_PART, XlsxRichValuePictures::readPictureKeyPositions);
        richValueIndexes = xlsxPackage.parsePart(METADATA_PART, XlsxRichValuePictures::readRichValueIndexes);
        relationIndexes = xlsxPackage.parsePart(
                RICH_VALUES_PART, reader -> readRelationIndexes(reader, pictureKeyPositions));
        relationIds = xlsxPackage.parsePart(PICTURE_RELATIONS_PART, XlsxRichValuePictures::readRelationIds);
        for (XlsxRelationship relationship : xlsxPackage.relationshipsOf(PICTURE_RELATIONS_PART)) {
            partNamesById.put(relationship.id(), relationship.partName());
        }
    }

    private static List<Integer> readRichValueIndexes(XMLStreamReader reader) throws XMLStreamException {
        List<String> typeNames = new ArrayList<>();
        List<Integer> blockIndexes = new ArrayList<>();
        List<Integer> richValueIndexes = new ArrayList<>();
        String section = METADATA_TYPE_ELEMENT;
        while (reader.hasNext()) {
            boolean isStart = reader.next() == XMLStreamConstants.START_ELEMENT;
            if (isStart && isElement(reader, METADATA_TYPE_ELEMENT)) {
                typeNames.add(reader.getAttributeValue(null, NAME_ATTRIBUTE));
            } else if (isStart && (isElement(reader, FUTURE_METADATA_ELEMENT) || isElement(reader, VALUE_METADATA_ELEMENT))) {
                section = sectionOf(reader);
            } else if (isStart && isElement(reader, RICH_VALUE_BLOCK_ELEMENT) && section.equals(RICH_VALUE_TYPE)) {
                blockIndexes.add(intAttribute(reader, INDEX_ATTRIBUTE));
            } else if (isStart && isElement(reader, RECORD_ELEMENT) && section.equals(VALUE_METADATA_ELEMENT)) {
                boolean isRichValue = at(typeNames, intAttribute(reader, TYPE_ATTRIBUTE) - FIRST_NUMBER)
                        .filter(RICH_VALUE_TYPE::equals).isPresent();
                int blockIndex = isRichValue ? intAttribute(reader, VALUE_ATTRIBUTE) : NO_INDEX;
                richValueIndexes.add(at(blockIndexes, blockIndex).orElse(NO_INDEX));
            }
        }
        return richValueIndexes;
    }

    private static String sectionOf(XMLStreamReader reader) {
        String typeName = reader.getAttributeValue(null, NAME_ATTRIBUTE);
        return typeName == null ? reader.getLocalName() : typeName;
    }

    private static List<Integer> readPictureKeyPositions(XMLStreamReader reader) throws XMLStreamException {
        List<Integer> pictureKeyPositions = new ArrayList<>();
        int keyPosition = 0;
        while (reader.hasNext()) {
            boolean isStart = reader.next() == XMLStreamConstants.START_ELEMENT;
            if (isStart && isElement(reader, STRUCTURE_ELEMENT)) {
                keyPosition = 0;
                pictureKeyPositions.add(NO_INDEX);
            } else if (isStart && isElement(reader, KEY_ELEMENT) && !pictureKeyPositions.isEmpty()) {
                if (PICTURE_KEY.equals(reader.getAttributeValue(null, KEY_NAME_ATTRIBUTE))) {
                    pictureKeyPositions.set(pictureKeyPositions.size() - FIRST_NUMBER, keyPosition);
                }
                keyPosition++;
            }
        }
        return pictureKeyPositions;
    }

    private static List<Integer> readRelationIndexes(XMLStreamReader reader, List<Integer> pictureKeyPositions)
            throws XMLStreamException {
        List<Integer> relationIndexes = new ArrayList<>();
        List<String> values = new ArrayList<>();
        int keyPosition = NO_INDEX;
        while (reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.START_ELEMENT && isElement(reader, RICH_VALUE_ELEMENT)) {
                keyPosition = at(pictureKeyPositions, intAttribute(reader, STRUCTURE_ATTRIBUTE)).orElse(NO_INDEX);
                values.clear();
            } else if (event == XMLStreamConstants.START_ELEMENT && isElement(reader, VALUE_ELEMENT)) {
                values.add(reader.getElementText().trim());
            } else if (event == XMLStreamConstants.END_ELEMENT && isElement(reader, RICH_VALUE_ELEMENT)) {
                relationIndexes.add(at(values, keyPosition).map(Integer::parseInt).orElse(NO_INDEX));
            }
        }
        return relationIndexes;
    }

    private static List<String> readRelationIds(XMLStreamReader reader) throws XMLStreamException {
        List<String> relationIds = new ArrayList<>();
        while (reader.hasNext()) {
            if (reader.next() == XMLStreamConstants.START_ELEMENT && isElement(reader, RELATION_ELEMENT)) {
                relationIds.add(XlsxPackage.relationshipAttribute(reader, ID_ATTRIBUTE));
            }
        }
        return relationIds;
    }

    private static boolean isElement(XMLStreamReader reader, String localName) {
        return reader.getLocalName().equals(localName);
    }

    private static int intAttribute(XMLStreamReader reader, String name) {
        String value = reader.getAttributeValue(null, name);
        return value == null ? NO_INDEX : Integer.parseInt(value.trim());
    }

    private static <T> Optional<T> at(List<T> items, int index) {
        return index >= 0 && index < items.size() ? Optional.ofNullable(items.get(index)) : Optional.empty();
    }
}
