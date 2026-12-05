package mx.uv.fei.belempointofsale.logic.productimport;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.product.ProductDAO;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.SpreadsheetReader;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SpreadsheetContent;
import mx.uv.fei.belempointofsale.dto.SpreadsheetRow;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class ProductImportManager {

    private static final int HEADER_ROW_COUNT = 1;
    private static final String LIST_FAILED_MESSAGE = "Could not list the products before importing";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the imported products";

    private final SpreadsheetReader spreadsheetReader;
    private final ProductDAO productDAO;
    private final ImportImageLoader imageLoader;

    public ProductImportManager(
            SpreadsheetReader spreadsheetReader, ProductDAO productDAO, ImportImageLoader imageLoader) {
        this.spreadsheetReader = spreadsheetReader;
        this.productDAO = productDAO;
        this.imageLoader = imageLoader;
    }

    public ProductImportFile readFile(Path spreadsheetFile) throws InvalidImportFileException {
        SpreadsheetContent content = readContent(spreadsheetFile);
        List<SpreadsheetRow> rows = content.rows();
        if (rows.isEmpty()) {
            throw new InvalidImportFileException(ImportFileProblem.EMPTY, List.of());
        }
        ImportHeader header = ImportHeader.of(rows.getFirst());
        List<SpreadsheetRow> productRows = rows.subList(HEADER_ROW_COUNT, rows.size());
        if (productRows.isEmpty()) {
            throw new InvalidImportFileException(ImportFileProblem.NO_PRODUCTS, List.of());
        }
        return new ProductImportFile(spreadsheetFile, header, new SpreadsheetContent(productRows, content.pictures()));
    }

    public ImportReport importProducts(ProductImportFile importFile) throws OperationFailedException {
        return importWithImages(importFile, Optional.empty());
    }

    public ImportReport importProducts(ProductImportFile importFile, Path imagesFolder)
            throws OperationFailedException {
        return importWithImages(importFile, Optional.of(imagesFolder));
    }

    private ImportReport importWithImages(ProductImportFile importFile, Optional<Path> imagesFolder)
            throws OperationFailedException {
        ImportBatch batch = new ImportBatch(listExistingProducts());
        importFile.productRows().forEach(row -> batch.add(ImportRowParser.parse(importFile.header(), row)));
        List<ImportedRow> importedRows = imageLoader.loadImages(importFile, batch.acceptedRows(), imagesFolder);
        save(importedRows);
        List<ImportedProduct> importedProducts = importedRows.stream()
                .map(row -> new ImportedProduct(row.rowNumber(), row.draft().name(), row.imageIssues()))
                .toList();
        return new ImportReport(importedProducts, batch.rejectedRows(), importFile.unplacedPictureCount());
    }

    private SpreadsheetContent readContent(Path spreadsheetFile) throws InvalidImportFileException {
        SpreadsheetContent content;
        try {
            content = spreadsheetReader.readFirstSheet(spreadsheetFile);
        } catch (DataAccessException e) {
            throw new InvalidImportFileException(ImportFileProblem.UNREADABLE, e);
        }
        return content;
    }

    private List<ProductDTO> listExistingProducts() throws OperationFailedException {
        List<ProductDTO> products;
        try {
            products = productDAO.findAll();
        } catch (DataAccessException e) {
            throw new OperationFailedException(LIST_FAILED_MESSAGE, e);
        }
        return products;
    }

    private void save(List<ImportedRow> importedRows) throws OperationFailedException {
        if (!importedRows.isEmpty()) {
            try {
                productDAO.insertAll(importedRows.stream().map(ImportedRow::draft).toList());
            } catch (DataAccessException e) {
                throw new OperationFailedException(SAVE_FAILED_MESSAGE, e);
            }
        }
    }
}
