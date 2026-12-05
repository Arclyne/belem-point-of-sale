package mx.uv.fei.belempointofsale.presentation.products;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.productimport.ImportIssue;
import mx.uv.fei.belempointofsale.logic.productimport.ImportReport;
import mx.uv.fei.belempointofsale.logic.productimport.ImportedProduct;
import mx.uv.fei.belempointofsale.logic.productimport.InvalidImportFileException;
import mx.uv.fei.belempointofsale.logic.productimport.ProductImportFile;
import mx.uv.fei.belempointofsale.logic.productimport.RejectedRow;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class ProductImportDialogController implements OverlayDialog {

    public static final String VIEW = "products/product-import-dialog.fxml";
    private static final String START_TITLE = "Importar productos";
    private static final String REPORT_TITLE = "Resultado de la importación";
    private static final String STEP_ONE = "1. Guarda la plantilla (F7) y ábrela en Excel.";
    private static final String STEP_TWO = "2. Llena una fila por producto. Nombre y precio de venta son obligatorios.";
    private static final String STEP_THREE = "3. Guarda el archivo y elígelo aquí (Enter). Al final ves qué se subió y qué no.";
    private static final String STEP_IMAGES =
            "La foto es opcional: pégala en la columna Imagen o escribe ahí el nombre de su archivo (coca600.jpg). "
                    + "Si escribes nombres, se te pide la carpeta donde están las fotos.";
    private static final String STEP_NOTE =
            "No se suben los productos que ya existen en la app (mismo nombre o código) ni los que tengan datos mal.";
    private static final String TEMPLATE_SAVED_TITLE = "Plantilla guardada: %s";
    private static final String TEMPLATE_SAVED_TEXT = "Ábrela en Excel, llénala y luego elige el archivo aquí.";
    private static final String ALL_IMPORTED_TITLE = "Se subieron %s";
    private static final String SOME_IMPORTED_TITLE = "Se subieron %s de %d";
    private static final String NONE_IMPORTED_TITLE = "No se subió ningún producto";
    private static final String REJECTED_TEXT =
            "Corrige esos renglones en el Excel y vuelve a importarlo. Los que ya se subieron saldrán como «ya existe» y no se duplican.";
    private static final String IMAGE_ISSUES_TEXT = "Todos se subieron. Revisa abajo los que tienen un aviso de su foto.";
    private static final String NO_FOLDER_TITLE = "No se importó nada";
    private static final String NO_FOLDER_TEXT =
            "El archivo trae nombres de fotos. Vuelve a elegirlo y elige también la carpeta donde están las fotos.";
    private static final String REJECTED_HEADER = "No se subieron · %d";
    private static final String IMAGE_ISSUES_HEADER = "Se subieron, pero revisa su foto · %d";
    private static final String UNPLACED_PICTURE = "1 foto del Excel no está en el renglón de ningún producto y no se usó.";
    private static final String UNPLACED_PICTURES =
            "%d fotos del Excel no están en el renglón de ningún producto y no se usaron.";
    private static final String IMPORTED_HEADER = "Se subieron · %d";
    private static final String ROW_TITLE = "Renglón %d · %s";
    private static final String NO_NAME = "(sin nombre)";
    private static final String BULLET = "• ";
    private static final String NOTHING = "";
    private static final String PRODUCT_PLURAL = "productos";
    private static final String PRODUCT_WORD = "producto";
    private static final String IMPORT_LIST_STYLE = "import-list";
    private static final String REJECTED_ROW_STYLE = "import-rejected";
    private static final String WARNED_ROW_STYLE = "import-warned";
    private static final int ONE_PICTURE = 1;
    private static final String TEMPLATE_FAILED_MESSAGE = "Could not save the product template";
    private static final String IMPORT_FAILED_MESSAGE = "Could not import the products";

    private final Managers managers;
    private final Workspace workspace;
    private IntConsumer importedListener;
    private boolean isShowingReport;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private ActionButton templateActionButton;
    @FXML
    private ActionButton chooseActionButton;
    @FXML
    private ActionButton againActionButton;
    @FXML
    private ActionButton doneActionButton;

    public ProductImportDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    public void open(IntConsumer productsImportedListener) {
        this.importedListener = productsImportedListener;
        showStart(new BannerView());
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        boolean isHandled = true;
        KeyCode keyCode = event.getCode();
        if (keyCode == KeyCode.ESCAPE || (keyCode == KeyCode.ENTER && isShowingReport)) {
            workspace.closeDialog();
        } else if (keyCode == KeyCode.ENTER || (keyCode == KeyCode.F7 && isShowingReport)) {
            chooseAndImport();
        } else if (keyCode == KeyCode.F7) {
            saveTemplate();
        } else {
            isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @FXML
    private void onCloseAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onTemplateAction() {
        saveTemplate();
    }

    @FXML
    private void onChooseAction() {
        chooseAndImport();
    }

    private void showStart(BannerView noteBanner) {
        isShowingReport = false;
        dialogFrame.setTitle(START_TITLE);
        dialogFrame.getContent().setAll(
                noteBanner,
                Nodes.wrapping(STEP_ONE, T17, BOLD),
                Nodes.wrapping(STEP_TWO, T17, BOLD),
                Nodes.wrapping(STEP_THREE, T17, BOLD),
                Nodes.wrapping(STEP_IMAGES, T15, MEDIUM, INK2),
                Nodes.wrapping(STEP_NOTE, T15, MEDIUM, INK2));
        showFooter();
    }

    private void showFooter() {
        Nodes.setShown(templateActionButton, !isShowingReport);
        Nodes.setShown(chooseActionButton, !isShowingReport);
        Nodes.setShown(againActionButton, isShowingReport);
        Nodes.setShown(doneActionButton, isShowingReport);
    }

    private void saveTemplate() {
        Optional<Path> destination = workspace.chooseTemplateDestination();
        if (destination.isPresent()) {
            try {
                managers.importTemplate().writeTemplate(destination.get());
                showStartWith(BannerKind.OK,
                        String.format(TEMPLATE_SAVED_TITLE, destination.get().getFileName()), TEMPLATE_SAVED_TEXT);
            } catch (OperationFailedException e) {
                workspace.reportFailure(TEMPLATE_FAILED_MESSAGE, e);
            }
        }
    }

    private void chooseAndImport() {
        Optional<Path> spreadsheetFile = workspace.chooseSpreadsheetFile();
        if (spreadsheetFile.isPresent()) {
            try {
                importFile(spreadsheetFile.get());
            } catch (InvalidImportFileException e) {
                showStartWith(BannerKind.DANGER, ImportTexts.fileProblemTitle(e), ImportTexts.fileProblemText(e));
            } catch (OperationFailedException e) {
                workspace.reportFailure(IMPORT_FAILED_MESSAGE, e);
            }
        }
    }

    private void importFile(Path spreadsheetFile) throws InvalidImportFileException, OperationFailedException {
        ProductImportFile importFile = managers.productImport().readFile(spreadsheetFile);
        if (importFile.namesImageFiles()) {
            Optional<Path> imagesFolder = workspace.chooseImagesFolder(spreadsheetFile.toAbsolutePath().getParent());
            if (imagesFolder.isPresent()) {
                finishImport(managers.productImport().importProducts(importFile, imagesFolder.get()));
            } else {
                showStartWith(BannerKind.WARNING, NO_FOLDER_TITLE, NO_FOLDER_TEXT);
            }
        } else {
            finishImport(managers.productImport().importProducts(importFile));
        }
    }

    private void finishImport(ImportReport report) {
        showReport(report);
        importedListener.accept(report.importedProducts().size());
    }

    private void showStartWith(BannerKind kind, String title, String text) {
        BannerView banner = new BannerView();
        banner.show(kind, title, text);
        showStart(banner);
    }

    private void showReport(ImportReport report) {
        isShowingReport = true;
        dialogFrame.setTitle(REPORT_TITLE);
        List<Node> nodes = new ArrayList<>();
        nodes.add(summaryBanner(report));
        if (report.unplacedPictureCount() > 0) {
            nodes.add(Nodes.wrapping(unplacedPicturesText(report.unplacedPictureCount()), T15, MEDIUM, INK2));
        }
        addSection(nodes, REJECTED_HEADER, report.rejectedRows().stream().map(this::rejectedRowNode).toList());
        addSection(nodes, IMAGE_ISSUES_HEADER,
                report.productsWithImageIssues().stream().map(this::warnedProductNode).toList());
        addSection(nodes, IMPORTED_HEADER,
                report.productsWithoutIssues().stream().map(this::importedProductNode).toList());
        dialogFrame.getContent().setAll(nodes);
        showFooter();
    }

    private static void addSection(List<Node> nodes, String header, List<Node> rowNodes) {
        if (!rowNodes.isEmpty()) {
            nodes.add(Nodes.label(String.format(header, rowNodes.size()), T17, BOLD));
            nodes.add(Nodes.column(IMPORT_LIST_STYLE, rowNodes.toArray(Node[]::new)));
        }
    }

    private static String unplacedPicturesText(int pictureCount) {
        return pictureCount == ONE_PICTURE ? UNPLACED_PICTURE : String.format(UNPLACED_PICTURES, pictureCount);
    }

    private BannerView summaryBanner(ImportReport report) {
        int importedCount = report.importedProducts().size();
        int rejectedCount = report.rejectedRows().size();
        String importedText = Formats.count(importedCount, PRODUCT_WORD, PRODUCT_PLURAL);
        BannerView banner = new BannerView();
        if (rejectedCount == 0 && report.productsWithImageIssues().isEmpty()) {
            banner.show(BannerKind.OK, String.format(ALL_IMPORTED_TITLE, importedText), NOTHING);
        } else if (rejectedCount == 0) {
            banner.show(BannerKind.WARNING, String.format(ALL_IMPORTED_TITLE, importedText), IMAGE_ISSUES_TEXT);
        } else if (importedCount == 0) {
            banner.show(BannerKind.DANGER, NONE_IMPORTED_TITLE, REJECTED_TEXT);
        } else {
            banner.show(BannerKind.WARNING,
                    String.format(SOME_IMPORTED_TITLE, importedText, importedCount + rejectedCount), REJECTED_TEXT);
        }
        return banner;
    }

    private Node rejectedRowNode(RejectedRow rejectedRow) {
        return issuesNode(REJECTED_ROW_STYLE, rowTitle(rejectedRow.rowNumber(), rejectedRow.name()), rejectedRow.issues());
    }

    private Node warnedProductNode(ImportedProduct importedProduct) {
        return issuesNode(WARNED_ROW_STYLE,
                rowTitle(importedProduct.rowNumber(), importedProduct.name()), importedProduct.imageIssues());
    }

    private static Node issuesNode(String styleClass, String title, List<ImportIssue> issues) {
        VBox rowBox = Nodes.column(styleClass, Nodes.wrapping(title, T16, BOLD));
        for (ImportIssue issue : issues) {
            rowBox.getChildren().add(Nodes.wrapping(BULLET + ImportTexts.issueMessage(issue), T15, MEDIUM));
        }
        return rowBox;
    }

    private Node importedProductNode(ImportedProduct importedProduct) {
        return Nodes.wrapping(rowTitle(importedProduct.rowNumber(), importedProduct.name()), T15, MEDIUM, INK2);
    }

    private static String rowTitle(int rowNumber, String name) {
        return String.format(ROW_TITLE, rowNumber, name.isEmpty() ? NO_NAME : name);
    }
}
