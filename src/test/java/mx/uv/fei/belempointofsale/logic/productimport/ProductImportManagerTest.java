package mx.uv.fei.belempointofsale.logic.productimport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.image.FileImageFolderReader;
import mx.uv.fei.belempointofsale.dataaccess.image.FileProductImageStore;
import mx.uv.fei.belempointofsale.dataaccess.image.ProductImageStore;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetWriter;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.dto.SpreadsheetPicture;
import mx.uv.fei.belempointofsale.dto.SpreadsheetSheet;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.testing.PastedPicturesReader;
import mx.uv.fei.belempointofsale.testing.StoreFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


class ProductImportManagerTest {

    private static final List<String> HEADERS = List.of(
            "Nombre *", "Código de barras", "Unidad", "Precio de venta *", "Costo", "Existencias",
            "Mínimo de existencias", "Categoría", "Proveedor");
    private static final String IMAGE_HEADER = "Imagen";
    private static final String NO_IMAGE = "";
    private static final String PICTURE_PART = "xl/media/image1.png";
    private static final int PHOTO_SIDE_PIXELS = 40;
    private static final int FIRST_PRODUCT_ROW = 2;
    private static final int SECOND_PRODUCT_ROW = 3;
    private static final int ROW_WITHOUT_PRODUCT = 9;
    private static final String COLA_BARCODE = "7501055300075";
    private static final String MILK_BARCODE = "7501000111206";
    private static final long COLA_PRICE_CENTS = 1800;
    private static final long COLA_COST_CENTS = 1300;

    @TempDir
    Path temporaryDirectory;
    private StoreFixture store;
    private PastedPicturesReader spreadsheetReader;
    private ProductImageStore imageStore;
    private ProductImportManager importManager;

    @BeforeEach
    void createImportManager() throws DataAccessException {
        store = StoreFixture.in(temporaryDirectory);
        spreadsheetReader = new PastedPicturesReader();
        imageStore = new FileProductImageStore(temporaryDirectory.resolve("imagenes"));
        importManager = new ProductImportManager(
                spreadsheetReader,
                store.productDAO(),
                new ImportImageLoader(spreadsheetReader, imageStore, new FileImageFolderReader()));
    }

    @Test
    void importProducts_ValidRows_SavesEveryField()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("Coca-Cola 600 ml", COLA_BARCODE, "pieza", "$18.50", "13.5", "24", "6", "Refrescos", "FEMSA"),
                List.of("Frijol Michigan", "", "Kilo", "37", "", "10.5", "", "Granos", "")));

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        ProductDTO beans = store.productDAO().findAll().stream()
                .filter(product -> product.name().equals("Frijol Michigan")).findFirst().orElseThrow();
        assertEquals(List.of(2, 3), report.importedProducts().stream().map(ImportedProduct::rowNumber).toList());
        assertEquals(List.of(SaleUnit.KILOGRAM, 3700L, 10_500L, "Granos"),
                List.of(beans.saleUnit(), beans.salePriceCents(), beans.stockMilli(), beans.categoryName()));
    }

    @Test
    void importProducts_RowWithoutNameOrPrice_IsRejectedWithBothIssues()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("", "", "", "", "", "", "", "Abarrotes", ""),
                List.of("Sal La Fina", "", "", "21", "", "", "", "", "")));

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(List.of(ImportIssueKind.REQUIRED_MISSING, ImportIssueKind.REQUIRED_MISSING),
                report.rejectedRows().getFirst().issues().stream().map(ImportIssue::kind).toList());
        assertEquals(1, store.productDAO().findAll().size());
    }

    @Test
    void importProducts_BadValues_ReportsEachProblem()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("Leche Lala", "75010A", "caja", "26 pesos", "-3", "", "", "", ""),
                List.of("Jabón", "7501055300076", "pieza", "0", "", "2.5", "", "", "")));

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(List.of(
                        List.of(ImportIssueKind.BARCODE_NOT_DIGITS, ImportIssueKind.UNKNOWN_UNIT,
                                ImportIssueKind.NOT_A_NUMBER, ImportIssueKind.NEGATIVE),
                        List.of(ImportIssueKind.NOT_POSITIVE, ImportIssueKind.NOT_WHOLE,
                                ImportIssueKind.BARCODE_BAD_CHECK_DIGIT)),
                report.rejectedRows().stream().map(row -> row.issues().stream().map(ImportIssue::kind).toList())
                        .toList());
    }

    @Test
    void importProducts_ProductAlreadyInTheApp_IsRejected()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        store.addProduct(StoreFixture.pieceDraft("Coca-Cola 600 ml", COLA_PRICE_CENTS, COLA_COST_CENTS));
        Path file = writeProducts(List.of(List.of("coca-cola  600 ML", "", "", "18", "", "", "", "", "")));

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(new ImportIssue(ImportColumn.NAME, ImportIssueKind.NAME_EXISTS, "Coca-Cola 600 ml"),
                report.rejectedRows().getFirst().issues().getFirst());
    }

    @Test
    void importProducts_RepeatedInTheFile_FirstRowWins()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProducts(List.of(
                List.of("Leche Lala", MILK_BARCODE, "", "26", "", "", "", "", ""),
                List.of("Leche Lala entera", MILK_BARCODE, "", "27", "", "", "", "", "")));

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(new ImportIssue(ImportColumn.BARCODE, ImportIssueKind.BARCODE_REPEATED_IN_FILE, "2"),
                report.rejectedRows().getFirst().issues().getFirst());
    }

    @Test
    void importProducts_MissingColumns_ThrowsWithTheirNames() throws DataAccessException {
        Path file = writeSheet(List.of(List.of("Producto", "Precio"), List.of("Pan", "5")));

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.readFile(file));

        assertEquals(ImportFileProblem.MISSING_COLUMNS, exception.problem());
    }

    @Test
    void importProducts_UnknownColumn_Throws() throws DataAccessException {
        List<String> headers = new ArrayList<>(HEADERS);
        headers.add("Notas");
        Path file = writeSheet(List.of(headers));

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.readFile(file));

        assertEquals(List.of("Notas"), exception.columnNames());
    }

    @Test
    void importProducts_OnlyHeaders_ThrowsNoProducts() throws DataAccessException {
        Path file = writeSheet(List.of(HEADERS));

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.readFile(file));

        assertEquals(ImportFileProblem.NO_PRODUCTS, exception.problem());
    }

    @Test
    void importProducts_NotAnExcelFile_ThrowsUnreadable() throws IOException {
        Path file = temporaryDirectory.resolve("productos.xlsx");
        Files.writeString(file, "Nombre;Precio");

        InvalidImportFileException exception =
                assertThrows(InvalidImportFileException.class, () -> importManager.readFile(file));

        assertEquals(ImportFileProblem.UNREADABLE, exception.problem());
    }

    @Test
    void importProducts_PicturePastedInTheRow_SavesItAsTheProductImage()
            throws DataAccessException, InvalidImportFileException, OperationFailedException, IOException {
        Path file = writeProductsWithImages(List.of(NO_IMAGE, NO_IMAGE));
        spreadsheetReader.paste(new SpreadsheetPicture(SECOND_PRODUCT_ROW, false, PICTURE_PART), photoContent());

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(List.of(false, true), importedImageFlags());
        assertEquals(List.of(), report.productsWithImageIssues());
    }

    @Test
    void importProducts_ImageNamesAndTheirFolder_SavesTheFilesOfTheFolder()
            throws DataAccessException, InvalidImportFileException, OperationFailedException, IOException {
        Path file = writeProductsWithImages(List.of("COCA600.png", "fotos\\frijol"));
        Path imagesFolder = Files.createDirectory(temporaryDirectory.resolve("fotos"));
        Files.write(imagesFolder.resolve("coca600.PNG"), photoContent());
        Files.write(imagesFolder.resolve("Frijol.png"), photoContent());

        ImportReport report = importManager.importProducts(importManager.readFile(file), imagesFolder);

        assertEquals(List.of(true, true), importedImageFlags());
        assertEquals(List.of(), report.productsWithImageIssues());
    }

    @Test
    void importProducts_ImageMissingOrUnreadable_ImportsTheProductWithAnIssue()
            throws DataAccessException, InvalidImportFileException, OperationFailedException, IOException {
        Path file = writeProductsWithImages(List.of("coca600.jpg", "frijol.jpg"));
        Path imagesFolder = Files.createDirectory(temporaryDirectory.resolve("fotos"));
        Files.writeString(imagesFolder.resolve("frijol.jpg"), "not a photo");

        ImportReport report = importManager.importProducts(importManager.readFile(file), imagesFolder);

        assertEquals(List.of(
                        new ImportIssue(ImportColumn.IMAGE, ImportIssueKind.IMAGE_NOT_FOUND, "coca600.jpg"),
                        new ImportIssue(ImportColumn.IMAGE, ImportIssueKind.IMAGE_UNREADABLE, "frijol.jpg")),
                report.importedProducts().stream().flatMap(product -> product.imageIssues().stream()).toList());
        assertEquals(List.of(false, false), importedImageFlags());
    }

    @Test
    void importProducts_ImageNamesWithoutFolder_ImportsTheProductsWithoutImage()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProductsWithImages(List.of("coca600.jpg", NO_IMAGE));

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(List.of(FIRST_PRODUCT_ROW),
                report.productsWithImageIssues().stream().map(ImportedProduct::rowNumber).toList());
        assertEquals(List.of(false, false), importedImageFlags());
    }

    @Test
    void importProducts_SeveralPicturesInTheRow_LeavesTheProductWithoutImage()
            throws DataAccessException, InvalidImportFileException, OperationFailedException, IOException {
        Path file = writeProductsWithImages(List.of(NO_IMAGE, NO_IMAGE));
        spreadsheetReader.paste(new SpreadsheetPicture(FIRST_PRODUCT_ROW, false, PICTURE_PART), photoContent());
        spreadsheetReader.paste(new SpreadsheetPicture(FIRST_PRODUCT_ROW, false, "xl/media/image2.png"), photoContent());

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(List.of(new ImportIssue(ImportColumn.IMAGE, ImportIssueKind.SEVERAL_IMAGES_IN_ROW, "2")),
                report.importedProducts().getFirst().imageIssues());
        assertEquals(List.of(false, false), importedImageFlags());
    }

    @Test
    void importProducts_PictureThatCoversOtherRows_KeepsItAndWarns()
            throws DataAccessException, InvalidImportFileException, OperationFailedException, IOException {
        Path file = writeProductsWithImages(List.of(NO_IMAGE, NO_IMAGE));
        spreadsheetReader.paste(new SpreadsheetPicture(FIRST_PRODUCT_ROW, true, PICTURE_PART), photoContent());

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(List.of(new ImportIssue(ImportColumn.IMAGE, ImportIssueKind.IMAGE_COVERS_OTHER_ROWS, "")),
                report.importedProducts().getFirst().imageIssues());
        assertEquals(List.of(true, false), importedImageFlags());
    }

    @Test
    void importProducts_PastedPictureThatIsNotAPhoto_ImportsTheProductWithAnIssue()
            throws DataAccessException, InvalidImportFileException, OperationFailedException {
        Path file = writeProductsWithImages(List.of(NO_IMAGE, NO_IMAGE));
        spreadsheetReader.paste(new SpreadsheetPicture(FIRST_PRODUCT_ROW, false, PICTURE_PART), new byte[] {1, 2, 3});

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(List.of(new ImportIssue(ImportColumn.IMAGE, ImportIssueKind.IMAGE_UNREADABLE, "")),
                report.importedProducts().getFirst().imageIssues());
    }

    @Test
    void importProducts_PictureOutsideTheProductRows_CountsItAsUnplaced()
            throws DataAccessException, InvalidImportFileException, OperationFailedException, IOException {
        Path file = writeProductsWithImages(List.of(NO_IMAGE, NO_IMAGE));
        spreadsheetReader.paste(new SpreadsheetPicture(ROW_WITHOUT_PRODUCT, false, PICTURE_PART), photoContent());

        ImportReport report = importManager.importProducts(importManager.readFile(file));

        assertEquals(1, report.unplacedPictureCount());
    }

    @Test
    void namesImageFiles_NameInARowWithoutPicture_IsTrue()
            throws DataAccessException, InvalidImportFileException, IOException {
        Path file = writeProductsWithImages(List.of("coca600.jpg", "frijol.jpg"));
        spreadsheetReader.paste(new SpreadsheetPicture(FIRST_PRODUCT_ROW, false, PICTURE_PART), photoContent());

        ProductImportFile importFile = importManager.readFile(file);

        assertTrue(importFile.namesImageFiles());
    }

    @Test
    void namesImageFiles_EveryNamedRowHasAPicture_IsFalse()
            throws DataAccessException, InvalidImportFileException, IOException {
        Path file = writeProductsWithImages(List.of("coca600.jpg", NO_IMAGE));
        spreadsheetReader.paste(new SpreadsheetPicture(FIRST_PRODUCT_ROW, false, PICTURE_PART), photoContent());

        ProductImportFile importFile = importManager.readFile(file);

        assertFalse(importFile.namesImageFiles());
    }

    private Path writeProductsWithImages(List<String> imageNames) throws DataAccessException {
        List<String> headers = new ArrayList<>(HEADERS);
        headers.add(IMAGE_HEADER);
        return writeSheet(List.of(
                headers,
                List.of("Coca-Cola 600 ml", "", "", "18", "", "", "", "", "", imageNames.getFirst()),
                List.of("Frijol Michigan", "", "kg", "37", "", "", "", "", "", imageNames.getLast())));
    }

    private List<Boolean> importedImageFlags() throws DataAccessException {
        return store.productDAO().findAll().stream()
                .sorted(Comparator.comparing(ProductDTO::name))
                .map(product -> !product.imageFile().isEmpty() && Files.exists(imageStore.resolve(product.imageFile())))
                .toList();
    }

    private static byte[] photoContent() throws IOException {
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(PHOTO_SIDE_PIXELS, PHOTO_SIDE_PIXELS, BufferedImage.TYPE_INT_RGB), "png", content);
        return content.toByteArray();
    }

    private Path writeProducts(List<List<String>> productRows) throws DataAccessException {
        List<List<String>> rows = new ArrayList<>();
        rows.add(HEADERS);
        rows.addAll(productRows);
        return writeSheet(rows);
    }

    private Path writeSheet(List<List<String>> rows) throws DataAccessException {
        Path file = temporaryDirectory.resolve("productos.xlsx");
        new XlsxSpreadsheetWriter().write(file, List.of(new SpreadsheetSheet("Productos", rows, Set.of())));
        return file;
    }
}
