package mx.uv.fei.belempointofsale.dto;

import java.util.List;
import java.util.Set;


public record SpreadsheetSheet(String name, List<List<String>> rows, Set<Integer> textColumnIndexes) {

    public SpreadsheetSheet {
        rows = rows.stream().map(List::copyOf).toList();
        textColumnIndexes = Set.copyOf(textColumnIndexes);
    }
}
