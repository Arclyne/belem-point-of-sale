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
    private static final String STEP_NOTE =
            "No se suben los productos que ya existen en la app (mismo nombre o código) ni los que tengan datos mal.";
    private static final String TEMPLATE_SAVED_TITLE = "Plantilla guardada: %s";
    private static final String TEMPLATE_SAVED_TEXT = "Ábrela en Excel, llénala y luego elige el archivo aquí.";
    private static final String ALL_IMPORTED_TITLE = "Se subieron %s";
    private static final String SOME_IMPORTED_TITLE = "Se subieron %s de %d";
    private static final String NONE_IMPORTED_TITLE = "No se subió ningún producto";
    private static final String REJECTED_TEXT =
            "Corrige esos renglones en el Excel y vuelve a importarlo. Los que ya se subieron saldrán como «ya existe» y no se duplican.";
    private static final String REJECTED_HEADER = "No se subieron · %d";
    private static final String IMPORTED_HEADER = "Se subieron · %d";
    private static final String ROW_TITLE = "Renglón %d · %s";
    private static final String NO_NAME = "(sin nombre)";
    private static final String BULLET = "• ";
    private static final String NOTHING = "";
    private static final String PRODUCT_PLURAL = "productos";
    private static final String PRODUCT_WORD = "producto";
    private static final String IMPORT_LIST_STYLE = "import-list";
    private static final String REJECTED_ROW_STYLE = "import-rejected";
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
                managers.productImport().writeTemplate(destination.get());
                BannerView savedBanner = new BannerView();
                savedBanner.show(BannerKind.OK,
                        String.format(TEMPLATE_SAVED_TITLE, destination.get().getFileName()), TEMPLATE_SAVED_TEXT);
                showStart(savedBanner);
            } catch (OperationFailedException e) {
                workspace.reportFailure(TEMPLATE_FAILED_MESSAGE, e);
            }
        }
    }

    private void chooseAndImport() {
        Optional<Path> spreadsheetFile = workspace.chooseSpreadsheetFile();
        if (spreadsheetFile.isPresent()) {
            try {
                ImportReport report = managers.productImport().importProducts(spreadsheetFile.get());
                showReport(report);
                importedListener.accept(report.importedProducts().size());
            } catch (InvalidImportFileException e) {
                BannerView problemBanner = new BannerView();
                problemBanner.show(BannerKind.DANGER, ImportTexts.fileProblemTitle(e), ImportTexts.fileProblemText(e));
                showStart(problemBanner);
            } catch (OperationFailedException e) {
                workspace.reportFailure(IMPORT_FAILED_MESSAGE, e);
            }
        }
    }

    private void showReport(ImportReport report) {
        isShowingReport = true;
        dialogFrame.setTitle(REPORT_TITLE);
        List<Node> nodes = new ArrayList<>();
        nodes.add(summaryBanner(report));
        if (!report.rejectedRows().isEmpty()) {
            nodes.add(Nodes.label(String.format(REJECTED_HEADER, report.rejectedRows().size()), T17, BOLD));
            nodes.add(Nodes.column(IMPORT_LIST_STYLE, report.rejectedRows().stream()
                    .map(this::rejectedRowNode).toArray(Node[]::new)));
        }
        if (!report.importedProducts().isEmpty()) {
            nodes.add(Nodes.label(String.format(IMPORTED_HEADER, report.importedProducts().size()), T17, BOLD));
            nodes.add(Nodes.column(IMPORT_LIST_STYLE, report.importedProducts().stream()
                    .map(this::importedProductNode).toArray(Node[]::new)));
        }
        dialogFrame.getContent().setAll(nodes);
        showFooter();
    }

    private BannerView summaryBanner(ImportReport report) {
        int importedCount = report.importedProducts().size();
        int rejectedCount = report.rejectedRows().size();
        String importedText = Formats.count(importedCount, PRODUCT_WORD, PRODUCT_PLURAL);
        BannerView banner = new BannerView();
        if (rejectedCount == 0) {
            banner.show(BannerKind.OK, String.format(ALL_IMPORTED_TITLE, importedText), NOTHING);
        } else if (importedCount == 0) {
            banner.show(BannerKind.DANGER, NONE_IMPORTED_TITLE, REJECTED_TEXT);
        } else {
            banner.show(BannerKind.WARNING,
                    String.format(SOME_IMPORTED_TITLE, importedText, importedCount + rejectedCount), REJECTED_TEXT);
        }
        return banner;
    }

    private Node rejectedRowNode(RejectedRow rejectedRow) {
        VBox rowBox = Nodes.column(REJECTED_ROW_STYLE,
                Nodes.wrapping(rowTitle(rejectedRow.rowNumber(), rejectedRow.name()), T16, BOLD));
        for (ImportIssue issue : rejectedRow.issues()) {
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
