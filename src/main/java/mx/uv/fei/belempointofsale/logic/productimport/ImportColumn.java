package mx.uv.fei.belempointofsale.logic.productimport;


public enum ImportColumn {
    NAME("Nombre", true, "Obligatorio. Nombre con marca y tamaño, por ejemplo: Leche Lala entera 1 L."),
    BARCODE("Código de barras", false, "Opcional. Solo números. Déjalo vacío en productos a granel o sin código."),
    SALE_UNIT("Unidad", false, "Opcional. pieza o kg. Si lo dejas vacío, se vende por pieza."),
    SALE_PRICE("Precio de venta", true, "Obligatorio. Precio final en pesos, por ejemplo: 26.50. En kg, el precio por kilo."),
    COST("Costo", false, "Opcional. Lo que te cuesta a ti, en pesos. Vacío cuenta como 0."),
    INITIAL_STOCK("Existencias", false, "Opcional. Cuántos hay ahora. Piezas sin decimales; kg con hasta 3 decimales."),
    MINIMUM_STOCK("Mínimo de existencias", false, "Opcional. La app avisa cuando quedan esos o menos."),
    CATEGORY("Categoría", false, "Opcional. Por ejemplo: Lácteos, Abarrotes, Cerveza."),
    SUPPLIER("Proveedor", false, "Opcional. A quién se le compra."),
    IMAGE("Imagen", false, "Opcional. Pega la foto en la celda de ese producto (en Excel: Insertar, Imágenes, "
            + "Colocar en celda) o escribe el nombre de su archivo, por ejemplo: coca600.jpg. "
            + "Si escribes nombres, al importar se pide la carpeta donde están las fotos.");

    private static final String REQUIRED_MARK = " *";

    private final String label;
    private final boolean isRequired;
    private final String instructions;

    ImportColumn(String label, boolean isRequired, String instructions) {
        this.label = label;
        this.isRequired = isRequired;
        this.instructions = instructions;
    }

    public String label() {
        return label;
    }

    public boolean isRequired() {
        return isRequired;
    }

    public boolean canBeAbsent() {
        return this == IMAGE;
    }

    public String instructions() {
        return instructions;
    }

    public String templateHeader() {
        return isRequired ? label + REQUIRED_MARK : label;
    }
}
