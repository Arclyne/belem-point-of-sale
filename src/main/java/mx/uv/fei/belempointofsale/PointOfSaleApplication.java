package mx.uv.fei.belempointofsale;

import java.io.IOException;
import java.nio.file.Files;
import java.time.Clock;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import mx.uv.fei.belempointofsale.config.ApplicationConfiguration;
import mx.uv.fei.belempointofsale.config.ApplicationConfigurationReader;
import mx.uv.fei.belempointofsale.config.ApplicationPaths;
import mx.uv.fei.belempointofsale.config.ConfigurationException;
import mx.uv.fei.belempointofsale.dataaccess.ConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.SqliteConnectionProvider;
import mx.uv.fei.belempointofsale.dataaccess.cash.SqliteCashDAO;
import mx.uv.fei.belempointofsale.dataaccess.customer.SqliteCustomerDAO;
import mx.uv.fei.belempointofsale.dataaccess.image.FileProductImageStore;
import mx.uv.fei.belempointofsale.dataaccess.product.ProductDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SqliteProductDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SqlitePurchaseDAO;
import mx.uv.fei.belempointofsale.dataaccess.product.SqliteSupplierDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.HouseUseDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SqliteHouseUseDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SqliteOpenSaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SqliteSaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.schema.SchemaInitializer;
import mx.uv.fei.belempointofsale.dataaccess.setting.SqliteSettingDAO;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetReader;
import mx.uv.fei.belempointofsale.dataaccess.spreadsheet.XlsxSpreadsheetWriter;
import mx.uv.fei.belempointofsale.logic.cash.CashManager;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.product.ProductManager;
import mx.uv.fei.belempointofsale.logic.product.PurchaseManager;
import mx.uv.fei.belempointofsale.logic.productimport.ProductImportManager;
import mx.uv.fei.belempointofsale.logic.report.ReportManager;
import mx.uv.fei.belempointofsale.logic.sale.HouseUseManager;
import mx.uv.fei.belempointofsale.logic.sale.ReturnManager;
import mx.uv.fei.belempointofsale.logic.sale.SaleManager;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySettingsManager;
import mx.uv.fei.belempointofsale.presentation.ControllerFactory;
import mx.uv.fei.belempointofsale.presentation.FontRegistry;
import mx.uv.fei.belempointofsale.presentation.LoadedView;
import mx.uv.fei.belempointofsale.presentation.MainWindowController;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.ViewLoadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class PointOfSaleApplication extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(PointOfSaleApplication.class);
    private static final String MAIN_WINDOW_VIEW = "main-window.fxml";
    private static final String STYLESHEET = "/mx/uv/fei/belempointofsale/presentation/theme.css";
    private static final String WINDOW_TITLE_SUFFIX = " · Punto de venta";
    private static final double INITIAL_WIDTH = 1366;
    private static final double INITIAL_HEIGHT = 689;
    private static final double MINIMUM_WIDTH = 1024;
    private static final double MINIMUM_HEIGHT = 600;
    private static final String STARTUP_FAILED_LOG_MESSAGE = "The application could not start";
    private static final String STARTUP_FAILED_TITLE = "Punto de venta";
    private static final String STARTUP_FAILED_HEADER = "No se pudo abrir el punto de venta";
    private static final String STARTUP_FAILED_CONTENT =
            "Cierra esta ventana y vuelve a abrir la aplicación. Si sigue pasando, avisa a quien la instaló.";

    @Override
    public void start(Stage stage) {
        try {
            ApplicationConfiguration configuration = new ApplicationConfigurationReader().read();
            ApplicationPaths paths = ApplicationPaths.inUserHome(configuration);
            Files.createDirectories(paths.imagesDirectory());
            ControllerFactory controllerFactory = assembleControllerFactory(paths);
            FontRegistry.registerFonts();
            showMainWindow(stage, controllerFactory, configuration.storeName());
        } catch (ConfigurationException | DataAccessException | ViewLoadException | IOException e) {
            LOG.error(STARTUP_FAILED_LOG_MESSAGE, e);
            showStartupFailure();
        }
    }

    private ControllerFactory assembleControllerFactory(ApplicationPaths paths) throws DataAccessException {
        ConnectionProvider connectionProvider = new SqliteConnectionProvider(paths.databaseFile());
        new SchemaInitializer(connectionProvider).initialize();
        Clock clock = Clock.systemDefaultZone();
        SaleDAO saleDAO = new SqliteSaleDAO(connectionProvider);
        HouseUseDAO houseUseDAO = new SqliteHouseUseDAO(connectionProvider);
        ProductDAO productDAO = new SqliteProductDAO(connectionProvider);
        Managers managers = new Managers(
                new DisplaySettingsManager(new SqliteSettingDAO(connectionProvider)),
                new ProductManager(
                        productDAO,
                        new FileProductImageStore(paths.imagesDirectory()),
                        clock),
                new ProductImportManager(new XlsxSpreadsheetReader(), new XlsxSpreadsheetWriter(), productDAO),
                new PurchaseManager(
                        new SqlitePurchaseDAO(connectionProvider), new SqliteSupplierDAO(connectionProvider), clock),
                new CustomerManager(new SqliteCustomerDAO(connectionProvider), clock),
                new SaleManager(saleDAO, new SqliteOpenSaleDAO(connectionProvider), clock),
                new HouseUseManager(houseUseDAO, clock),
                new ReturnManager(saleDAO, clock),
                new CashManager(new SqliteCashDAO(connectionProvider), clock),
                new ReportManager(saleDAO, houseUseDAO, clock));
        return new ControllerFactory(managers, clock);
    }

    private void showMainWindow(Stage stage, ControllerFactory controllerFactory, String storeName)
            throws ViewLoadException {
        LoadedView<MainWindowController> mainWindow = controllerFactory.viewLoader().load(MAIN_WINDOW_VIEW);
        Scene scene = new Scene(mainWindow.root(), INITIAL_WIDTH, INITIAL_HEIGHT);
        scene.getStylesheets().add(PointOfSaleApplication.class.getResource(STYLESHEET).toExternalForm());
        mainWindow.controller().attachTo(scene);
        stage.setTitle(storeName + WINDOW_TITLE_SUFFIX);
        stage.setMinWidth(MINIMUM_WIDTH);
        stage.setMinHeight(MINIMUM_HEIGHT);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private void showStartupFailure() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(STARTUP_FAILED_TITLE);
        alert.setHeaderText(STARTUP_FAILED_HEADER);
        alert.setContentText(STARTUP_FAILED_CONTENT);
        alert.showAndWait();
        Platform.exit();
    }
}
