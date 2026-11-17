package mx.uv.fei.belempointofsale.logic.product;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.image.ProductImageStore;
import mx.uv.fei.belempointofsale.dataaccess.product.ProductDAO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class ProductManager {

    public static final long NEW_PRODUCT_ID = 0;
    private static final String LIST_FAILED_MESSAGE = "Could not list the products";
    private static final String SAVE_FAILED_MESSAGE = "Could not save the product";
    private static final String ACTIVATION_FAILED_MESSAGE = "Could not change whether the product is active";
    private static final String STOCK_COUNT_FAILED_MESSAGE = "Could not record the stock count";
    private static final String IMAGE_IMPORT_FAILED_MESSAGE = "Could not import the product image";

    private final ProductDAO productDAO;
    private final ProductImageStore imageStore;
    private final Clock clock;

    public ProductManager(ProductDAO productDAO, ProductImageStore imageStore, Clock clock) {
        this.productDAO = productDAO;
        this.imageStore = imageStore;
        this.clock = clock;
    }

    public List<ProductDTO> listProducts() throws OperationFailedException {
        List<ProductDTO> products;
        try {
            products = productDAO.findAll();
        } catch (DataAccessException e) {
            throw new OperationFailedException(LIST_FAILED_MESSAGE, e);
        }
        return products;
    }

    public List<ProductIssue> check(ProductDraft draft, long editedProductId) throws OperationFailedException {
        return ProductValidator.validate(
                draft,
                new ProductValidationContext(editedProductId, listProducts(), false));
    }

    public long create(ProductDraft draft) throws InvalidProductException, OperationFailedException {
        rejectInvalid(draft, NEW_PRODUCT_ID);
        long productId;
        try {
            productId = productDAO.insert(draft);
        } catch (DataAccessException e) {
            throw new OperationFailedException(SAVE_FAILED_MESSAGE, e);
        }
        return productId;
    }

    public void update(long productId, ProductDraft draft) throws InvalidProductException, OperationFailedException {
        rejectInvalid(draft, productId);
        try {
            productDAO.update(productId, draft);
        } catch (DataAccessException e) {
            throw new OperationFailedException(SAVE_FAILED_MESSAGE, e);
        }
    }

    public void setActive(long productId, boolean isActive) throws OperationFailedException {
        try {
            productDAO.setActive(productId, isActive);
        } catch (DataAccessException e) {
            throw new OperationFailedException(ACTIVATION_FAILED_MESSAGE, e);
        }
    }

    public void recordStockCount(long productId, long countedMilli) throws OperationFailedException {
        try {
            productDAO.recordStockCount(productId, countedMilli, LocalDateTime.now(clock));
        } catch (DataAccessException e) {
            throw new OperationFailedException(STOCK_COUNT_FAILED_MESSAGE, e);
        }
    }

    public String importImage(Path sourceFile) throws OperationFailedException {
        String imageFile;
        try {
            imageFile = imageStore.importImage(sourceFile);
        } catch (DataAccessException e) {
            throw new OperationFailedException(IMAGE_IMPORT_FAILED_MESSAGE, e);
        }
        return imageFile;
    }

    public Path imagePath(String imageFile) {
        return imageStore.resolve(imageFile);
    }

    private void rejectInvalid(ProductDraft draft, long editedProductId)
            throws InvalidProductException, OperationFailedException {
        List<ProductIssue> issues = ProductValidator.validate(
                draft,
                new ProductValidationContext(editedProductId, listProducts(), true));
        if (!issues.isEmpty()) {
            throw new InvalidProductException(issues);
        }
    }
}
