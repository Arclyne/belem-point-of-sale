package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;


final class XlsxPackage implements AutoCloseable {

    private static final String RELATIONS_FOLDER = "_rels/";
    private static final String RELATIONS_EXTENSION = ".rels";
    private static final String PATH_SEPARATOR = "/";
    private static final String PARENT_SEGMENT = "..";
    private static final String CURRENT_SEGMENT = ".";
    private static final String RELATIONSHIP_ELEMENT = "Relationship";
    private static final String ID_ATTRIBUTE = "Id";
    private static final String TYPE_ATTRIBUTE = "Type";
    private static final String TARGET_ATTRIBUTE = "Target";
    private static final String TARGET_MODE_ATTRIBUTE = "TargetMode";
    private static final String EXTERNAL_MODE = "External";
    private static final String NOTHING = "";
    private static final int FOLDER_END_OFFSET = 1;
    private static final String MISSING_PART_MESSAGE = "The spreadsheet has no part ";

    private final ZipFile zipFile;
    private final XMLInputFactory xmlInputFactory;

    XlsxPackage(ZipFile zipFile, XMLInputFactory xmlInputFactory) {
        this.zipFile = zipFile;
        this.xmlInputFactory = xmlInputFactory;
    }

    static String relationshipAttribute(XMLStreamReader reader, String localName) {
        String value = null;
        for (int index = 0; index < reader.getAttributeCount(); index++) {
            String namespace = reader.getAttributeNamespace(index);
            if (reader.getAttributeLocalName(index).equals(localName) && namespace != null && !namespace.isEmpty()) {
                value = reader.getAttributeValue(index);
            }
        }
        return value;
    }

    boolean hasPart(String partName) {
        return zipFile.getEntry(partName) != null;
    }

    byte[] readPart(String partName) throws IOException {
        byte[] content;
        try (InputStream partStream = openPart(partName)) {
            content = partStream.readAllBytes();
        }
        return content;
    }

    <T> T parsePart(String partName, XlsxPartParser<T> parser) throws IOException, XMLStreamException {
        T parsed;
        try (InputStream partStream = openPart(partName)) {
            XMLStreamReader reader = xmlInputFactory.createXMLStreamReader(partStream);
            parsed = parser.parse(reader);
            reader.close();
        }
        return parsed;
    }

    List<XlsxRelationship> relationshipsOf(String partName) throws IOException, XMLStreamException {
        String relationsPart = folderOf(partName) + RELATIONS_FOLDER + fileNameOf(partName) + RELATIONS_EXTENSION;
        List<XlsxRelationship> relationships = List.of();
        if (hasPart(relationsPart)) {
            relationships = parsePart(relationsPart, reader -> collectRelationships(reader, folderOf(partName)));
        }
        return relationships;
    }

    @Override
    public void close() throws IOException {
        zipFile.close();
    }

    private InputStream openPart(String partName) throws IOException {
        ZipEntry entry = zipFile.getEntry(partName);
        if (entry == null) {
            throw new ZipException(MISSING_PART_MESSAGE + partName);
        }
        return zipFile.getInputStream(entry);
    }

    private static List<XlsxRelationship> collectRelationships(XMLStreamReader reader, String sourceFolder)
            throws XMLStreamException {
        List<XlsxRelationship> relationships = new ArrayList<>();
        while (reader.hasNext()) {
            if (reader.next() == XMLStreamConstants.START_ELEMENT && isInternalRelationship(reader)) {
                relationships.add(new XlsxRelationship(
                        attribute(reader, ID_ATTRIBUTE),
                        attribute(reader, TYPE_ATTRIBUTE),
                        resolve(sourceFolder, attribute(reader, TARGET_ATTRIBUTE))));
            }
        }
        return relationships;
    }

    private static boolean isInternalRelationship(XMLStreamReader reader) {
        return reader.getLocalName().equals(RELATIONSHIP_ELEMENT)
                && !EXTERNAL_MODE.equals(reader.getAttributeValue(null, TARGET_MODE_ATTRIBUTE));
    }

    private static String attribute(XMLStreamReader reader, String name) {
        String value = reader.getAttributeValue(null, name);
        return value == null ? NOTHING : value;
    }

    private static String resolve(String sourceFolder, String target) {
        String path = target.startsWith(PATH_SEPARATOR) ? target : sourceFolder + target;
        Deque<String> segments = new ArrayDeque<>();
        for (String segment : path.split(PATH_SEPARATOR)) {
            if (segment.equals(PARENT_SEGMENT)) {
                segments.pollLast();
            } else if (!segment.isEmpty() && !segment.equals(CURRENT_SEGMENT)) {
                segments.addLast(segment);
            }
        }
        return String.join(PATH_SEPARATOR, segments);
    }

    private static String folderOf(String partName) {
        return partName.substring(0, partName.lastIndexOf(PATH_SEPARATOR) + FOLDER_END_OFFSET);
    }

    private static String fileNameOf(String partName) {
        return partName.substring(partName.lastIndexOf(PATH_SEPARATOR) + FOLDER_END_OFFSET);
    }
}
