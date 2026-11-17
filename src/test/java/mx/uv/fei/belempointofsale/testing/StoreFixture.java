package mx.uv.fei.belempointofsale.testing;

import java.nio.file.Path;
import java.time.LocalDateTime;

import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqliteConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.cash.CashDAO;
import mx.uv.fei.belempointofsale.dataaccess.cash.SqliteCashDAO;
import mx.uv.fei.belempointofsale.dataaccess.customer.CustomerDAO;
import mx.uv.fei.belempointofsale.dataaccess.customer.SqliteCustomerDAO;
import mx.uv.fei.belempointofsale.dataaccess.image.FileProductImageStore;
import mx.uv.fei.belempointofsale.dataaccess.product.ProductDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.PurchaseDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SqliteProductDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SqlitePurchaseDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SqliteSupplierDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SupplierDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.HouseUseDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.OpenSaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SqliteHouseUseDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SqliteOpenSaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SqliteSaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.schema.SchemaInitializer;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.ProductDraft;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import mx.uv.fei.belempointofsale.logic.cash.CashManager;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.product.ProductManager;
import mx.uv.fei.belempointofsale.logic.product.PurchaseManager;
import mx.uv.fei.belempointofsale.logic.report.ReportManager;
import mx.uv.fei.belempointofsale.logic.sale.HouseUseManager;
import mx.uv.fei.belempointofsale.logic.sale.ReturnManager;
import mx.uv.fei.belempointofsale.logic.sale.SaleManager;


public final class StoreFixture {

    public static final LocalDateTime START = LocalDateTime.of(2026, 11, 17, 9, 0);
    private static final String DATABASE_FILE_NAME = "test.db";
    private static final String IMAGES_DIRECTORY_NAME = "images";
    private static final String NOTHING = "";
    private static final long NO_STOCK = 0;

    private final MutableClock clock = new MutableClock(START);
    private final ProductDAO productDAO;
    private final SupplierDAO supplierDAO;
    private final PurchaseDAO purchaseDAO;
    private final CustomerDAO customerDAO;
    private final SaleDAO saleDAO;
    private final OpenSaleDAO openSaleDAO;
    private final HouseUseDAO houseUseDAO;
    private final CashDAO cashDAO;
    private final ProductManager productManager;

    private StoreFixture(ConnectionProvider connectionProvider, Path directory) {
        this.productDAO = new SqliteProductDAO(connectionProvider);
        this.supplierDAO = new SqliteSupplierDAO(connectionProvider);
        this.purchaseDAO = new SqlitePurchaseDAO(connectionProvider);
        this.customerDAO = new SqliteCustomerDAO(connectionProvider);
        this.saleDAO = new SqliteSaleDAO(connectionProvider);
        this.openSaleDAO = new SqliteOpenSaleDAO(connectionProvider);
        this.houseUseDAO = new SqliteHouseUseDAO(connectionProvider);
        this.cashDAO = new SqliteCashDAO(connectionProvider);
        this.productManager = new ProductManager(
                productDAO,
                new FileProductImageStore(directory.resolve(IMAGES_DIRECTORY_NAME)),
                clock);
    }

    public static StoreFixture in(Path directory) throws DataAccessException {
        ConnectionProvider connectionProvider = new SqliteConnectionProvider(directory.resolve(DATABASE_FILE_NAME));
        new SchemaInitializer(connectionProvider).initialize();
        return new StoreFixture(connectionProvider, directory);
    }

    public static ProductDraft pieceDraft(String name, long priceCents, long costCents) {
        return new ProductDraft(
                name, NOTHING, SaleUnit.PIECE, NOTHING, NOTHING, priceCents, costCents, NO_STOCK, NO_STOCK, NOTHING);
    }

    public static ProductDraft weighedDraft(String name, long priceCents, long costCents) {
        return new ProductDraft(
                name, NOTHING, SaleUnit.KILOGRAM, NOTHING, NOTHING, priceCents, costCents, NO_STOCK, NO_STOCK, NOTHING);
    }

    public ProductDTO addProduct(ProductDraft draft) throws DataAccessException {
        return productDAO.findById(productDAO.insert(draft)).orElseThrow();
    }

    public ProductDTO reload(ProductDTO product) throws DataAccessException {
        return productDAO.findById(product.id()).orElseThrow();
    }

    public MutableClock clock() {
        return clock;
    }

    public ProductDAO productDAO() {
        return productDAO;
    }

    public SupplierDAO supplierDAO() {
        return supplierDAO;
    }

    public PurchaseDAO purchaseDAO() {
        return purchaseDAO;
    }

    public CustomerDAO customerDAO() {
        return customerDAO;
    }

    public SaleDAO saleDAO() {
        return saleDAO;
    }

    public OpenSaleDAO openSaleDAO() {
        return openSaleDAO;
    }

    public HouseUseDAO houseUseDAO() {
        return houseUseDAO;
    }

    public CashDAO cashDAO() {
        return cashDAO;
    }

    public ProductManager productManager() {
        return productManager;
    }

    public PurchaseManager purchaseManager() {
        return new PurchaseManager(purchaseDAO, supplierDAO, clock);
    }

    public CustomerManager customerManager() {
        return new CustomerManager(customerDAO, clock);
    }

    public SaleManager saleManager() {
        return new SaleManager(saleDAO, openSaleDAO, clock);
    }

    public HouseUseManager houseUseManager() {
        return new HouseUseManager(houseUseDAO, clock);
    }

    public ReturnManager returnManager() {
        return new ReturnManager(saleDAO, clock);
    }

    public CashManager cashManager() {
        return new CashManager(cashDAO, clock);
    }

    public ReportManager reportManager() {
        return new ReportManager(saleDAO, houseUseDAO, clock);
    }
}
