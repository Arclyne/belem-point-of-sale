package mx.uv.fei.belempointofsale.presentation.products;

import mx.uv.fei.belempointofsale.logic.productimport.ImportIssue;
import mx.uv.fei.belempointofsale.logic.productimport.InvalidImportFileException;


public final class ImportTexts {

    private static final String LIST_SEPARATOR = ", ";
    private static final String UNREADABLE_TITLE = "No se pudo leer el archivo";
    private static final String UNREADABLE_TEXT =
            "Revisa que sea un Excel (.xlsx), que no esté dañado y que no lo tengas abierto en Excel.";
    private static final String EMPTY_TITLE = "El archivo está vacío";
    private static final String NO_PRODUCTS_TITLE = "El archivo no tiene productos";
    private static final String NO_PRODUCTS_TEXT = "Llena al menos una fila debajo de los encabezados.";
    private static final String MISSING_COLUMNS_TITLE = "Al archivo le faltan columnas: %s";
    private static final String REPEATED_COLUMNS_TITLE = "El archivo tiene columnas repetidas: %s";
    private static final String UNKNOWN_COLUMNS_TITLE = "El archivo tiene columnas que la app no conoce: %s";
    private static final String USE_TEMPLATE_TEXT =
            "Guarda la plantilla y copia ahí tus productos, sin cambiar los encabezados de la primera fila.";
    private static final String NOTHING_SAVED = " No se subió ningún producto.";
    private static final String REQUIRED_MISSING = "Falta «%s».";
    private static final String NOT_A_NUMBER = "«%s» no es un número: %s";
    private static final String NOT_POSITIVE = "«%s» debe ser mayor que 0.";
    private static final String NEGATIVE = "«%s» no puede ser negativo: %s";
    private static final String TOO_LARGE = "«%s» es demasiado grande: %s";
    private static final String NOT_WHOLE = "«%s» va sin decimales cuando se vende por pieza: %s";
    private static final String UNKNOWN_UNIT = "La unidad «%s» no existe. Escribe pieza o kg.";
    private static final String BARCODE_NOT_DIGITS = "El código de barras solo lleva números: %s";
    private static final String BARCODE_BAD_CHECK_DIGIT = "El código de barras no es válido (el último dígito no cuadra).";
    private static final String BARCODE_TOO_SHORT = "El código de barras debe tener al menos 4 números.";
    private static final String NAME_EXISTS = "Ya existe en la app: «%s».";
    private static final String BARCODE_EXISTS = "Ese código ya es de «%s» en la app.";
    private static final String NAME_REPEATED = "El nombre se repite: ya viene en el renglón %s.";
    private static final String BARCODE_REPEATED = "El código se repite: ya viene en el renglón %s.";
    private static final String IMAGE_NOT_FOUND = "Quedó sin foto: no se encontró «%s» en la carpeta.";
    private static final String IMAGE_FILE_UNREADABLE = "Quedó sin foto: «%s» no se pudo leer. Usa una foto JPG o PNG.";
    private static final String PASTED_IMAGE_UNREADABLE =
            "Quedó sin foto: la que está pegada en el Excel no se pudo leer. Usa una foto JPG o PNG.";
    private static final String SEVERAL_IMAGES = "Quedó sin foto: hay %s fotos en su renglón y no se sabe cuál es la suya.";
    private static final String IMAGE_COVERS_OTHER_ROWS =
            "Su foto también tapa otros renglones del Excel. Revisa en la app que sea la correcta.";

    private ImportTexts() {
    }

    public static String fileProblemTitle(InvalidImportFileException exception) {
        String columnNames = String.join(LIST_SEPARATOR, exception.columnNames());
        String title;
        switch (exception.problem()) {
            case UNREADABLE -> title = UNREADABLE_TITLE;
            case EMPTY -> title = EMPTY_TITLE;
            case MISSING_COLUMNS -> title = String.format(MISSING_COLUMNS_TITLE, columnNames);
            case REPEATED_COLUMNS -> title = String.format(REPEATED_COLUMNS_TITLE, columnNames);
            case UNKNOWN_COLUMNS -> title = String.format(UNKNOWN_COLUMNS_TITLE, columnNames);
            default -> title = NO_PRODUCTS_TITLE;
        }
        return title;
    }

    public static String fileProblemText(InvalidImportFileException exception) {
        String text;
        switch (exception.problem()) {
            case UNREADABLE -> text = UNREADABLE_TEXT;
            case NO_PRODUCTS -> text = NO_PRODUCTS_TEXT;
            default -> text = USE_TEMPLATE_TEXT;
        }
        return text + NOTHING_SAVED;
    }

    public static String issueMessage(ImportIssue issue) {
        String column = issue.column().label();
        String detail = issue.detail();
        String message;
        switch (issue.kind()) {
            case REQUIRED_MISSING -> message = String.format(REQUIRED_MISSING, column);
            case NOT_A_NUMBER -> message = String.format(NOT_A_NUMBER, column, detail);
            case NOT_POSITIVE -> message = String.format(NOT_POSITIVE, column);
            case NEGATIVE -> message = String.format(NEGATIVE, column, detail);
            case TOO_LARGE -> message = String.format(TOO_LARGE, column, detail);
            case NOT_WHOLE -> message = String.format(NOT_WHOLE, column, detail);
            case UNKNOWN_UNIT -> message = String.format(UNKNOWN_UNIT, detail);
            case BARCODE_NOT_DIGITS -> message = String.format(BARCODE_NOT_DIGITS, detail);
            case BARCODE_BAD_CHECK_DIGIT -> message = BARCODE_BAD_CHECK_DIGIT;
            case BARCODE_TOO_SHORT -> message = BARCODE_TOO_SHORT;
            case NAME_EXISTS -> message = String.format(NAME_EXISTS, detail);
            case BARCODE_EXISTS -> message = String.format(BARCODE_EXISTS, detail);
            case NAME_REPEATED_IN_FILE -> message = String.format(NAME_REPEATED, detail);
            case BARCODE_REPEATED_IN_FILE -> message = String.format(BARCODE_REPEATED, detail);
            case IMAGE_NOT_FOUND -> message = String.format(IMAGE_NOT_FOUND, detail);
            case IMAGE_UNREADABLE -> message = detail.isEmpty()
                    ? PASTED_IMAGE_UNREADABLE : String.format(IMAGE_FILE_UNREADABLE, detail);
            case SEVERAL_IMAGES_IN_ROW -> message = String.format(SEVERAL_IMAGES, detail);
            default -> message = IMAGE_COVERS_OTHER_ROWS;
        }
        return message;
    }
}
