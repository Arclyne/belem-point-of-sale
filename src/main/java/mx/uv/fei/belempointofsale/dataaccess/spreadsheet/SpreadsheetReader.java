package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.nio.file.Path;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetContent;
import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;


public interface SpreadsheetReader {

    SpreadsheetContent readFirstSheet(Path spreadsheetFile) throws DataAccessException;

    byte[] readPicture(Path spreadsheetFile, SpreadsheetPicture picture) throws DataAccessException;
}
