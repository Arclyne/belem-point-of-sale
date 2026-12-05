package mx.uv.fei.belempointofsale.dataaccess.spreadsheet;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;


record XlsxSheetContent(List<SpreadsheetRow> rows, List<XlsxPictureCell> pictureCells) {

    XlsxSheetContent {
        rows = List.copyOf(rows);
        pictureCells = List.copyOf(pictureCells);
    }
}
