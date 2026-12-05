package mx.uv.fei.belempointofsale.presentation;

import java.io.File;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import javafx.scene.input.KeyEvent;
import javafx.stage.FileChooser;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.ProductPhotos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class Workspace {

    private static final Logger LOG = LoggerFactory.getLogger(Workspace.class);
    private static final String VIEW_LOAD_FAILED_MESSAGE = "Could not show the view ";
    private static final long NO_CUSTOMER = 0;
    private static final String FAILURE_TITLE = "No se pudo hacer. Inténtalo otra vez.";
    private static final String FAILURE_TEXT = "Si sigue pasando, cierra la aplicación y vuelve a abrirla.";
    private static final String IMAGE_CHOOSER_TITLE = "Elegir foto del producto";
    private static final String IMAGE_FILTER_NAME = "Fotos";
    private static final String[] IMAGE_FILE_PATTERNS = {"*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"};
    private static final String SPREADSHEET_CHOOSER_TITLE = "Elegir el Excel con los productos";
    private static final String TEMPLATE_CHOOSER_TITLE = "Guardar la plantilla de productos";
    private static final String SPREADSHEET_FILTER_NAME = "Excel (.xlsx)";
    private static final String[] SPREADSHEET_FILE_PATTERNS = {"*.xlsx", "*.XLSX"};
    private static final String TEMPLATE_FILE_NAME = "Plantilla de productos.xlsx";

    private final ViewLoader viewLoader;
    private final ProductPhotos photos;
    private final Clock clock;
    private WorkspaceShell shell;
    private long requestedCustomerId;

    public Workspace(ViewLoader viewLoader, ProductPhotos photos, Clock clock) {
        this.viewLoader = viewLoader;
        this.photos = photos;
        this.clock = clock;
    }

    void attach(WorkspaceShell workspaceShell) {
        this.shell = workspaceShell;
    }

    public <T extends OverlayDialog> Optional<T> openDialog(String viewName) {
        Optional<T> dialogController = Optional.empty();
        try {
            LoadedView<T> dialog = viewLoader.load(viewName);
            shell.pushDialog(dialog);
            dialogController = Optional.of(dialog.controller());
        } catch (ViewLoadException e) {
            reportFailure(VIEW_LOAD_FAILED_MESSAGE + viewName, e);
        }
        return dialogController;
    }

    LoadedView<SectionController> loadSection(Section section) throws ViewLoadException {
        return viewLoader.load(section.viewName());
    }

    public void openCustomerAccount(long customerId) {
        requestedCustomerId = customerId;
        shell.showSection(Section.CREDIT);
    }

    public long takeRequestedCustomerId() {
        long customerId = requestedCustomerId;
        requestedCustomerId = NO_CUSTOMER;
        return customerId;
    }

    public void closeDialog() {
        shell.popDialog();
    }

    public void showSection(Section section) {
        shell.showSection(section);
    }

    public void showNotice(BannerKind kind, String title, String text) {
        shell.showNotice(kind, title, text);
    }

    public void reportFailure(String logMessage, Exception cause) {
        LOG.error(logMessage, cause);
        shell.showNotice(BannerKind.DANGER, FAILURE_TITLE, FAILURE_TEXT);
    }

    public void dispatchKey(KeyEvent event) {
        shell.dispatchKey(event);
    }

    public void dispatchScan(String barcode) {
        shell.dispatchScan(barcode);
    }

    public Optional<Path> chooseImageFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(IMAGE_CHOOSER_TITLE);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(IMAGE_FILTER_NAME, IMAGE_FILE_PATTERNS));
        return Optional.ofNullable(fileChooser.showOpenDialog(shell.window())).map(File::toPath);
    }

    public Optional<Path> chooseSpreadsheetFile() {
        FileChooser fileChooser = spreadsheetChooser(SPREADSHEET_CHOOSER_TITLE);
        return Optional.ofNullable(fileChooser.showOpenDialog(shell.window())).map(File::toPath);
    }

    public Optional<Path> chooseTemplateDestination() {
        FileChooser fileChooser = spreadsheetChooser(TEMPLATE_CHOOSER_TITLE);
        fileChooser.setInitialFileName(TEMPLATE_FILE_NAME);
        return Optional.ofNullable(fileChooser.showSaveDialog(shell.window())).map(File::toPath);
    }

    private static FileChooser spreadsheetChooser(String title) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(SPREADSHEET_FILTER_NAME, SPREADSHEET_FILE_PATTERNS));
        return fileChooser;
    }

    public ProductPhotos photos() {
        return photos;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
