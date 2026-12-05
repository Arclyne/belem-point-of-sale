package mx.uv.fei.belempointofsale.presentation.reports;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.DETAIL_AMOUNT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.DETAIL_QUANTITY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEPARATED;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T14;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.TABLE_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_LARGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_QUIET;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_TEXT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_WARNING;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_INK;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleLineDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.sale.SaleFigures;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;
import mx.uv.fei.belempointofsale.presentation.format.Formats;


public final class SaleDetailDialogController implements OverlayDialog {

    public static final String VIEW = "reports/sale-detail-dialog.fxml";
    private static final double ROW_PHOTO_SIZE = 40;
    private static final int SINGLE_SALE = 1;
    private static final int OLDER = 1;
    private static final int NEWER = -1;
    private static final String CREDIT_TITLE = "Compra fiada de %s";
    private static final String REPORT_TITLE = "Venta · %s";
    private static final String RETURNED_QUANTITY = "Devolvió %s";
    private static final String TOTAL = "Total";
    private static final String PAID_IN_CASH = "Pagó en efectivo";
    private static final String LEFT_OWING = "Quedó a deber";
    private static final String ON_CREDIT_TO = "Fiado a %s";
    private static final String PAID = "Pagó";
    private static final String IN_CASH = "en efectivo";
    private static final String PROFIT = "Ganancia de esta venta";
    private static final String PROFIT_PARTIAL = "Ganancia (parcial, hay productos sin costo)";
    private static final String RETURNED = "Devuelto";
    private static final String MINUS = "−";
    private static final String POSITION = "%d de %d";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the sale detail";

    private final Managers managers;
    private final Workspace workspace;
    private SaleDetailRequest request;
    private Optional<SaleDTO> sale = Optional.empty();
    private long shownSaleId;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private Label dateLabel;
    @FXML
    private VBox lineRowsVBox;
    @FXML
    private VBox totalsVBox;
    @FXML
    private HBox navigationHBox;
    @FXML
    private ActionButton olderActionButton;
    @FXML
    private Label positionLabel;
    @FXML
    private ActionButton newerActionButton;
    @FXML
    private ActionButton returnActionButton;
    @FXML
    private Label nothingToReturnLabel;

    public SaleDetailDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    public void open(SaleDetailRequest detailRequest) {
        this.request = detailRequest;
        show(detailRequest.saleId());
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case ENTER, ESCAPE -> workspace.closeDialog();
            case LEFT -> onOlderAction();
            case RIGHT -> onNewerAction();
            case F7 -> onReturnAction();
            default -> restoreFocus();
        }
        event.consume();
    }

    @FXML
    private void onCloseAction() {
        workspace.closeDialog();
    }

    @FXML
    private void onOlderAction() {
        move(OLDER);
    }

    @FXML
    private void onNewerAction() {
        move(NEWER);
    }

    @FXML
    private void onReturnAction() {
        boolean canReturn = !request.isCreditView() && sale.filter(SaleFigures::hasSomethingToReturn).isPresent();
        Optional<ReturnDialogController> returnDialog =
                canReturn ? workspace.openDialog(ReturnDialogController.VIEW) : Optional.empty();
        returnDialog.ifPresent(dialog -> dialog.open(sale.orElseThrow(), workspace::closeDialog));
    }

    private void move(int step) {
        int targetIndex = request.creditSaleIds().indexOf(shownSaleId) + step;
        if (request.isCreditView() && targetIndex >= 0 && targetIndex < request.creditSaleIds().size()) {
            show(request.creditSaleIds().get(targetIndex));
        }
    }

    private void show(long saleId) {
        shownSaleId = saleId;
        try {
            sale = managers.sales().findSale(saleId);
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
        sale.ifPresent(this::showSale);
    }

    private void showSale(SaleDTO shownSale) {
        String when = DateLabels.dayAndTime(shownSale.soldAt(), workspace.today());
        boolean isCreditView = request.isCreditView();
        boolean canReturn = SaleFigures.hasSomethingToReturn(shownSale);
        int saleCount = request.creditSaleIds().size();
        int position = request.creditSaleIds().indexOf(shownSale.id());
        dialogFrame.setTitle(isCreditView
                ? String.format(CREDIT_TITLE, shownSale.customerName())
                : String.format(REPORT_TITLE, when));
        dateLabel.setText(when);
        Nodes.setShown(dateLabel, isCreditView);
        lineRowsVBox.getChildren().setAll(shownSale.lines().stream().map(this::buildLine).toList());
        totalsVBox.getChildren().setAll(isCreditView ? creditTotals(shownSale) : reportTotals(shownSale));
        Nodes.setShown(navigationHBox, isCreditView && saleCount > SINGLE_SALE);
        positionLabel.setText(String.format(POSITION, saleCount - position, saleCount));
        olderActionButton.setDisable(position >= saleCount - 1);
        newerActionButton.setDisable(position <= 0);
        Nodes.setShown(returnActionButton, !isCreditView && canReturn);
        Nodes.setShown(nothingToReturnLabel, !isCreditView && !canReturn);
    }

    private Node buildLine(SaleLineDTO line) {
        VBox names = Nodes.column(ROW_MAIN, Nodes.wrapping(line.productName(), T17, SEMIBOLD));
        if (line.returnedMilli() > 0 && !request.isCreditView()) {
            names.getChildren().add(Nodes.label(
                    String.format(RETURNED_QUANTITY, Formats.quantity(line.saleUnit(), line.returnedMilli())),
                    T14, BOLD, WARNING_INK));
        }
        return Nodes.row(
                TABLE_ROW,
                Nodes.label(
                        Formats.soldQuantity(line.saleUnit(), line.quantityMilli()),
                        T16, MONO, SEMIBOLD, INK2, DETAIL_QUANTITY),
                PhotoView.of(workspace.photos().find(line.imageFile()), ROW_PHOTO_SIZE),
                Nodes.growing(names),
                Nodes.label(Formats.money(line.lineTotalCents()), T17, MONO, BOLD, DETAIL_AMOUNT));
    }

    private List<Node> creditTotals(SaleDTO shownSale) {
        return List.of(
                ValueRow.of(TOTAL, Formats.money(shownSale.totalCents())),
                ValueRow.of(PAID_IN_CASH, Formats.money(shownSale.cashPaidCents())),
                ValueRow.of(LEFT_OWING, Formats.money(shownSale.creditCents()), VALUE_ROW_LARGE, SEPARATED));
    }

    private List<Node> reportTotals(SaleDTO shownSale) {
        List<Node> totals = new ArrayList<>();
        long returnedCents = SaleFigures.returnedCents(shownSale);
        totals.add(ValueRow.of(TOTAL, Formats.money(shownSale.totalCents()), VALUE_ROW_LARGE));
        if (shownSale.hasCredit()) {
            totals.add(ValueRow.of(PAID_IN_CASH, Formats.money(shownSale.cashPaidCents())));
            totals.add(ValueRow.of(
                    String.format(ON_CREDIT_TO, shownSale.customerName()), Formats.money(shownSale.creditCents())));
        } else {
            totals.add(ValueRow.of(PAID, IN_CASH, VALUE_ROW_TEXT));
        }
        totals.add(ValueRow.of(
                SaleFigures.uncostedCents(shownSale) > 0 ? PROFIT_PARTIAL : PROFIT,
                Formats.money(SaleFigures.profitCents(shownSale)),
                VALUE_ROW_QUIET));
        if (returnedCents > 0) {
            totals.add(ValueRow.of(RETURNED, MINUS + Formats.money(returnedCents), VALUE_ROW_WARNING));
        }
        return totals;
    }
}
