package mx.uv.fei.belempointofsale.logic.productimport;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;
import mx.uv.fei.belempointofsale.logic.text.SearchText;


public final class ImportHeader {

    private static final Pattern REQUIRED_MARKS = Pattern.compile("\\*");
    private static final String NOTHING = "";

    private final Map<ImportColumn, Integer> columnIndexes;

    private ImportHeader(Map<ImportColumn, Integer> columnIndexes) {
        this.columnIndexes = columnIndexes;
    }

    public static ImportHeader of(SpreadsheetRow headerRow) throws InvalidImportFileException {
        Map<ImportColumn, Integer> columnIndexes = new EnumMap<>(ImportColumn.class);
        List<String> repeatedNames = new ArrayList<>();
        List<String> unknownNames = new ArrayList<>();
        for (int index = 0; index < headerRow.cells().size(); index++) {
            String headerText = headerRow.cell(index).trim();
            Optional<ImportColumn> column = columnNamed(headerText);
            if (column.isPresent() && columnIndexes.containsKey(column.get())) {
                repeatedNames.add(headerText);
            } else if (column.isPresent()) {
                columnIndexes.put(column.get(), index);
            } else if (!headerText.isEmpty()) {
                unknownNames.add(headerText);
            }
        }
        rejectProblems(columnIndexes, repeatedNames, unknownNames);
        return new ImportHeader(columnIndexes);
    }

    public String cell(SpreadsheetRow row, ImportColumn column) {
        Integer columnIndex = columnIndexes.get(column);
        return columnIndex == null ? NOTHING : row.cell(columnIndex).trim();
    }

    private static Optional<ImportColumn> columnNamed(String headerText) {
        String foldedHeader = fold(headerText);
        Optional<ImportColumn> matchingColumn = Optional.empty();
        for (ImportColumn column : ImportColumn.values()) {
            if (fold(column.label()).equals(foldedHeader)) {
                matchingColumn = Optional.of(column);
            }
        }
        return matchingColumn;
    }

    private static String fold(String text) {
        return SearchText.fold(REQUIRED_MARKS.matcher(text).replaceAll(NOTHING));
    }

    private static void rejectProblems(
            Map<ImportColumn, Integer> columnIndexes, List<String> repeatedNames, List<String> unknownNames)
            throws InvalidImportFileException {
        List<String> missingNames = new ArrayList<>();
        for (ImportColumn column : ImportColumn.values()) {
            if (!columnIndexes.containsKey(column) && !column.canBeAbsent()) {
                missingNames.add(column.label());
            }
        }
        if (!missingNames.isEmpty()) {
            throw new InvalidImportFileException(ImportFileProblem.MISSING_COLUMNS, missingNames);
        }
        if (!repeatedNames.isEmpty()) {
            throw new InvalidImportFileException(ImportFileProblem.REPEATED_COLUMNS, repeatedNames);
        }
        if (!unknownNames.isEmpty()) {
            throw new InvalidImportFileException(ImportFileProblem.UNKNOWN_COLUMNS, unknownNames);
        }
    }
}
