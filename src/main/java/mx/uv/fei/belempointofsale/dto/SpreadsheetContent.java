package mx.uv.fei.belempointofsale.dto;

import java.util.List;


public record SpreadsheetContent(List<SpreadsheetRow> rows, List<SpreadsheetPicture> pictures) {

    public SpreadsheetContent {
        rows = List.copyOf(rows);
        pictures = List.copyOf(pictures);
    }
}
