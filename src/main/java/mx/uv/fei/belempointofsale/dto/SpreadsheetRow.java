package mx.uv.fei.belempointofsale.dto;

import java.util.List;


public record SpreadsheetRow(int rowNumber, List<String> cells) {

    private static final String EMPTY_CELL = "";

    public SpreadsheetRow {
        cells = List.copyOf(cells);
    }

    public String cell(int columnIndex) {
        return columnIndex < cells.size() ? cells.get(columnIndex) : EMPTY_CELL;
    }

    public boolean isBlank() {
        return cells.stream().allMatch(String::isBlank);
    }
}
