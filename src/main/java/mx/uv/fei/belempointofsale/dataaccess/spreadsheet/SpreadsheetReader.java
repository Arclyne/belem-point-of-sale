package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;


public interface SpreadsheetReader {

    List<SpreadsheetRow> readFirstSheet(Path spreadsheetFile) throws DataAccessException;
}
