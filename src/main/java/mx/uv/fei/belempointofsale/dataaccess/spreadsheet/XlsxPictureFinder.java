package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.xml.stream.XMLStreamException;

import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;


final class XlsxPictureFinder {

    private static final String DRAWING_TYPE = "/drawing";

    private final XlsxPackage xlsxPackage;

    XlsxPictureFinder(XlsxPackage xlsxPackage) {
        this.xlsxPackage = xlsxPackage;
    }

    List<SpreadsheetPicture> findPictures(String sheetPart, List<XlsxPictureCell> pictureCells)
            throws IOException, XMLStreamException {
        List<SpreadsheetPicture> pictures = new ArrayList<>();
        for (XlsxRelationship relationship : xlsxPackage.relationshipsOf(sheetPart)) {
            if (relationship.isOfType(DRAWING_TYPE) && xlsxPackage.hasPart(relationship.partName())) {
                pictures.addAll(findAnchoredPictures(relationship.partName()));
            }
        }
        if (!pictureCells.isEmpty()) {
            pictures.addAll(findCellPictures(pictureCells));
        }
        return pictures;
    }

    private List<SpreadsheetPicture> findAnchoredPictures(String drawingPart) throws IOException, XMLStreamException {
        List<XlsxAnchoredPicture> anchoredPictures =
                xlsxPackage.parsePart(drawingPart, reader -> new XlsxDrawingParser(reader).parsePictures());
        Map<String, String> partNamesById = new HashMap<>();
        for (XlsxRelationship relationship : xlsxPackage.relationshipsOf(drawingPart)) {
            partNamesById.put(relationship.id(), relationship.partName());
        }
        List<SpreadsheetPicture> pictures = new ArrayList<>();
        for (XlsxAnchoredPicture anchoredPicture : anchoredPictures) {
            String partName = partNamesById.get(anchoredPicture.relationshipId());
            if (partName != null && xlsxPackage.hasPart(partName)) {
                pictures.add(new SpreadsheetPicture(
                        anchoredPicture.rowNumber(), anchoredPicture.coversOtherRows(), partName));
            }
        }
        return pictures;
    }

    private List<SpreadsheetPicture> findCellPictures(List<XlsxPictureCell> pictureCells)
            throws IOException, XMLStreamException {
        XlsxRichValuePictures richValuePictures = XlsxRichValuePictures.read(xlsxPackage);
        List<SpreadsheetPicture> pictures = new ArrayList<>();
        for (XlsxPictureCell pictureCell : pictureCells) {
            Optional<String> partName =
                    richValuePictures.partNameOf(pictureCell.valueMetadataNumber()).filter(xlsxPackage::hasPart);
            if (partName.isPresent()) {
                pictures.add(new SpreadsheetPicture(pictureCell.rowNumber(), false, partName.get()));
            }
        }
        return pictures;
    }
}
