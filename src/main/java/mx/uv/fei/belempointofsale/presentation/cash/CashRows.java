package mx.uv.fei.belempointofsale.presentation.cash;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_ROW_MOVEMENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE_OK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE_WARNING;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T13;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_INK;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

import javafx.scene.Node;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.CashMovementDTO;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class CashRows {

    private static final double MOVEMENT_ICON_SIZE = 18;
    private static final String NOTHING = "";
    private static final String DETAIL_SEPARATOR = " · ";
    private static final String PLUS = "+";
    private static final String MINUS = "−";
    private static final String SALE = "Venta";
    private static final String SALE_ON_CREDIT = "Total %s · fiado a %s %s";
    private static final String PAYMENT_FROM = "Abono de %s";
    private static final String REFUND = "Devolución";
    private static final String REFUND_LOWERED_DEBT = "bajó la deuda de %s %s";
    private static final String WITHDRAWAL = "Sacaron dinero";

    private CashRows() {
    }

    public static List<Node> movements(
            List<CashMovementDTO> movements, Function<LocalDateTime, String> momentLabel) {
        return movements.stream().map(movement -> movement(movement, momentLabel)).toList();
    }

    private static Node movement(CashMovementDTO movement, Function<LocalDateTime, String> momentLabel) {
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
        String when = momentLabel.apply(movement.occurredAt());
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
}
