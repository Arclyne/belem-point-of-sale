package mx.uv.fei.belempointofsale.presentation.cash;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_DARK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CASH_LINE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.COUNT_LINE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_ROW_MOVEMENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE_OK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE_WARNING;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PANEL_NOTE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T13;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T14;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T21;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_INK;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.CashCountDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementDTO;
import mx.uv.fei.belempointofsale.dto.CashMovementKind;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.cash.CashStatus;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.SectionController;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.Keycaps;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class CashSectionController implements SectionController {

    private static final int SHOWN_COUNTS = 3;
    private static final long NO_CASH = 0;
    private static final double MOVEMENT_ICON_SIZE = 18;
    private static final String NOTHING = "";
    private static final String DETAIL_SEPARATOR = " · ";
    private static final String COUNTED_AT = "contado %s a las %s";
    private static final String BASE = "Había al contar";
    private static final String CASH_SALES = "Ventas en efectivo";
    private static final String CASH_SALES_NOTE = "%s · sin contar lo fiado";
    private static final String SALE_SINGULAR = "venta";
    private static final String SALE_PLURAL = "ventas";
    private static final String PAYMENTS = "Abonos de fiado";
    private static final String PAYMENT_SINGULAR = "abono";
    private static final String PAYMENT_PLURAL = "abonos";
    private static final String REFUNDS = "Devoluciones en efectivo";
    private static final String REFUND_SINGULAR = "devolución";
    private static final String REFUND_PLURAL = "devoluciones";
    private static final String NO_REFUNDS = "ninguna";
    private static final String WITHDRAWALS = "Dinero que sacaron";
    private static final String TIME_SINGULAR = "vez";
    private static final String TIME_PLURAL = "veces";
    private static final String NO_WITHDRAWALS = "nada";
    private static final String ADDS = "+ ";
    private static final String TAKES = "− ";
    private static final String PLUS = "+";
    private static final String MINUS = "−";
    private static final String NO_MOVEMENTS = "Nada desde el último conteo.";
    private static final String SALE = "Venta";
    private static final String SALE_ON_CREDIT = "Total %s · fiado a %s %s";
    private static final String PAYMENT_FROM = "Abono de %s";
    private static final String REFUND = "Devolución";
    private static final String REFUND_LOWERED_DEBT = "bajó la deuda de %s %s";
    private static final String WITHDRAWAL = "Sacaron dinero";
    private static final String FIRST_COUNT = "Primer conteo";
    private static final String FIRST_COUNT_NOTE = "Listo: en la caja hay %s";
    private static final String FIRST_COUNT_TEXT = "Desde ahora la app suma lo que entra y resta lo que sale.";
    private static final String EXACT_COUNT_NOTE = "Cuadra exacto: ahora la app sabe que hay %s";
    private static final String UNEVEN_COUNT_NOTE = "%s. Ahora la app sabe que hay %s";
    private static final String UNEVEN_COUNT_TEXT =
            "Si fue un cambio mal dado, no pasa nada: queda anotado en los conteos.";
    private static final String WITHDRAWN_NOTE = "Sacaron %s";
    private static final String WITHDRAWN_REASON = " · %s";
    private static final String WITHDRAWN_TEXT = "Ahora debe haber %s en la caja.";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the cash status";

    private final Managers managers;
    private final Workspace workspace;
    private Optional<CashStatus> status = Optional.empty();

    @FXML
    private VBox firstCountVBox;
    @FXML
    private HBox countedHBox;
    @FXML
    private BannerView noteBannerView;
    @FXML
    private VBox summaryLinesVBox;
    @FXML
    private Label expectedLabel;
    @FXML
    private VBox movementsVBox;
    @FXML
    private VBox countsVBox;

    @FXML
    private ActionButton withdrawActionButton;

    public CashSectionController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @Override
    public void activate() {
        withdrawActionButton.setShortcut(keycap(ShortcutAction.WITHDRAW_CASH));
        try {
            status = managers.cash().findStatus();
            Nodes.setShown(firstCountVBox, status.isEmpty());
            Nodes.setShown(countedHBox, status.isPresent());
            if (status.isPresent()) {
                showSummary(status.get());
                showMovements(status.get().movements());
                showCounts(managers.cash().listRecentCounts(SHOWN_COUNTS));
            }
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        boolean isHandled = true;
        switch (event.getCode()) {
            case ENTER, F12 -> onCountAction();
            case F7 -> onWithdrawAction();
            case ESCAPE -> noteBannerView.hide();
            default -> isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @FXML
    private void onCountAction() {
        noteBannerView.hide();
        Optional<CashCountDialogController> countDialog = workspace.openDialog(CashCountDialogController.VIEW);
        countDialog.ifPresent(dialog -> dialog.open(status, this::onCounted));
    }

    @FXML
    private void onWithdrawAction() {
        if (status.isPresent()) {
            noteBannerView.hide();
            Optional<CashWithdrawalDialogController> withdrawalDialog =
                    workspace.openDialog(CashWithdrawalDialogController.VIEW);
            withdrawalDialog.ifPresent(dialog -> dialog.open(status.get().expectedCents(), this::onWithdrawn));
        }
    }

    private void onCounted(CashCountDTO count) {
        String counted = Formats.money(count.countedCents());
        if (count.isFirst()) {
            workspace.showNotice(BannerKind.OK, String.format(FIRST_COUNT_NOTE, counted), FIRST_COUNT_TEXT);
        } else if (count.differenceCents() == 0) {
            workspace.showNotice(BannerKind.OK, String.format(EXACT_COUNT_NOTE, counted), NOTHING);
        } else {
            workspace.showNotice(
                    BannerKind.OK,
                    String.format(UNEVEN_COUNT_NOTE, CashTexts.difference(count.differenceCents()), counted),
                    UNEVEN_COUNT_TEXT);
        }
    }

    private void onWithdrawn(long amountCents, String note) {
        long expectedCents = status.map(CashStatus::expectedCents).orElse(NO_CASH);
        workspace.showNotice(
                BannerKind.OK,
                String.format(WITHDRAWN_NOTE, Formats.money(amountCents))
                        + (note.isEmpty() ? NOTHING : String.format(WITHDRAWN_REASON, note)),
                String.format(WITHDRAWN_TEXT, Formats.money(expectedCents)));
    }

    private void showSummary(CashStatus cashStatus) {
        CashCountDTO lastCount = cashStatus.lastCount();
        String countedAt = String.format(
                COUNTED_AT,
                DateLabels.day(lastCount.countedAt().toLocalDate(), workspace.today()).toLowerCase(Locale.ROOT),
                DateLabels.time(lastCount.countedAt()));
        int refundCount = cashStatus.countOf(CashMovementKind.RETURN);
        int withdrawalCount = cashStatus.countOf(CashMovementKind.WITHDRAWAL);
        summaryLinesVBox.getChildren().setAll(
                summaryLine(BASE, countedAt, Formats.money(lastCount.countedCents())),
                summaryLine(
                        CASH_SALES,
                        String.format(
                                CASH_SALES_NOTE,
                                Formats.count(cashStatus.countOf(CashMovementKind.SALE), SALE_SINGULAR, SALE_PLURAL)),
                        ADDS + Formats.money(cashStatus.cashOf(CashMovementKind.SALE))),
                summaryLine(
                        PAYMENTS,
                        Formats.count(cashStatus.countOf(CashMovementKind.PAYMENT), PAYMENT_SINGULAR, PAYMENT_PLURAL),
                        ADDS + Formats.money(cashStatus.cashOf(CashMovementKind.PAYMENT))),
                summaryLine(
                        REFUNDS,
                        refundCount == 0 ? NO_REFUNDS : Formats.count(refundCount, REFUND_SINGULAR, REFUND_PLURAL),
                        TAKES + Formats.money(cashStatus.cashOf(CashMovementKind.RETURN))),
                summaryLine(
                        WITHDRAWALS,
                        withdrawalCount == 0 ? NO_WITHDRAWALS : Formats.count(withdrawalCount, TIME_SINGULAR, TIME_PLURAL),
                        TAKES + Formats.money(cashStatus.cashOf(CashMovementKind.WITHDRAWAL))));
        expectedLabel.setText(Formats.money(cashStatus.expectedCents()));
    }

    private Node summaryLine(String title, String note, String value) {
        return Nodes.row(
                CASH_LINE,
                Nodes.growing(Nodes.column(
                        ROW_MAIN, Nodes.label(title, T18, SEMIBOLD), Nodes.label(note, T14, MEDIUM, INK2))),
                Nodes.label(value, T21, MONO, BOLD));
    }

    private void showMovements(List<CashMovementDTO> movements) {
        if (movements.isEmpty()) {
            movementsVBox.getChildren().setAll(Nodes.wrapping(NO_MOVEMENTS, T16, SEMIBOLD, INK2, PANEL_NOTE));
        } else {
            movementsVBox.getChildren().setAll(movements.stream().map(this::buildMovement).toList());
        }
    }

    private Node buildMovement(CashMovementDTO movement) {
        Icon icon;
        String title;
        String detail = NOTHING;
        String tileStyle;
        switch (movement.kind()) {
            case SALE -> {
                icon = Icon.CART;
                title = SALE;
                tileStyle = MOVEMENT_TILE;
                if (movement.relatedCents() > 0) {
                    detail = String.format(
                            SALE_ON_CREDIT,
                            Formats.money(movement.cashCents() + movement.relatedCents()),
                            movement.customerName(),
                            Formats.money(movement.relatedCents()));
                }
            }
            case PAYMENT -> {
                icon = Icon.CASH;
                title = String.format(PAYMENT_FROM, movement.customerName());
                tileStyle = MOVEMENT_TILE_OK;
            }
            case RETURN -> {
                icon = Icon.ARROW_LEFT;
                title = REFUND;
                tileStyle = MOVEMENT_TILE_WARNING;
                if (movement.relatedCents() > 0) {
                    detail = String.format(
                            REFUND_LOWERED_DEBT, movement.customerName(), Formats.money(movement.relatedCents()));
                }
            }
            default -> {
                icon = Icon.ARROW_LEFT;
                title = WITHDRAWAL;
                tileStyle = MOVEMENT_TILE_WARNING;
                detail = movement.note();
            }
        }
        String when = DateLabels.recent(movement.occurredAt(), workspace.today());
        VBox texts = Nodes.column(
                ROW_MAIN,
                Nodes.wrapping(title, T16, BOLD),
                Nodes.wrapping(detail.isEmpty() ? when : when + DETAIL_SEPARATOR + detail, T13, MEDIUM, INK2));
        return Nodes.row(
                MOVEMENT_ROW_MOVEMENT,
                Nodes.row(tileStyle, Nodes.icon(icon, MOVEMENT_ICON_SIZE)),
                Nodes.growing(texts),
                Nodes.label(
                        (movement.isCashOut() ? MINUS : PLUS) + Formats.money(movement.cashCents()),
                        T17, MONO, BOLD, movement.isCashOut() ? WARNING_INK : INK));
    }

    private void showCounts(List<CashCountDTO> counts) {
        countsVBox.getChildren().setAll(counts.stream().map(this::buildCount).toList());
    }

    private Node buildCount(CashCountDTO count) {
        boolean isEven = count.isFirst() || count.differenceCents() == 0;
        return Nodes.row(
                COUNT_LINE,
                Nodes.label(DateLabels.dayAndTime(count.countedAt(), workspace.today()), T14, MEDIUM),
                Nodes.spacer(),
                Nodes.label(
                        count.isFirst() ? FIRST_COUNT : CashTexts.difference(count.differenceCents()),
                        T14, BOLD, isEven ? ACCENT_DARK : WARNING_INK));
    }

    private String keycap(ShortcutAction action) {
        return Keycaps.of(managers.shortcuts().current().keyOf(action));
    }
}
