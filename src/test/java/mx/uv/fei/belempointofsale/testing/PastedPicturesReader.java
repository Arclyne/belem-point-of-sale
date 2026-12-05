package mx.uv.fei.belempointofsale.testing;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.SpreadsheetReader;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetReader;
import mx.uv.fei.belempointofsale.dto.SpreadsheetContent;
import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;


public final class PastedPicturesReader implements SpreadsheetReader {

    private static final String MISSING_PICTURE_MESSAGE = "The spreadsheet has no picture ";

    private final SpreadsheetReader fileReader = new XlsxSpreadsheetReader();
    private final Map<SpreadsheetPicture, byte[]> pictureContents = new LinkedHashMap<>();

    public void paste(SpreadsheetPicture picture, byte[] content) {
        pictureContents.put(picture, content);
    }

    @Override
    public SpreadsheetContent readFirstSheet(Path spreadsheetFile) throws DataAccessException {
        SpreadsheetContent content = fileReader.readFirstSheet(spreadsheetFile);
        return new SpreadsheetContent(content.rows(), List.copyOf(pictureContents.keySet()));
    }

    @Override
    public byte[] readPicture(Path spreadsheetFile, SpreadsheetPicture picture) throws DataAccessException {
        byte[] content = pictureContents.get(picture);
        if (content == null) {
            throw new DataAccessException(MISSING_PICTURE_MESSAGE + picture.partName(), null);
        }
        return content;
    }
}
