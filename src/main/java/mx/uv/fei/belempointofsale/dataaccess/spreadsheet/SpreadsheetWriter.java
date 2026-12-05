package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.nio.file.Path;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dto.SpreadsheetSheet;


public interface SpreadsheetWriter {

    void write(Path spreadsheetFile, List<SpreadsheetSheet> sheets) throws DataAccessException;
}
